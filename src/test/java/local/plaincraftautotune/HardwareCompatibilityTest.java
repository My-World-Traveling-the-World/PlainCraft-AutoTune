package local.plaincraftautotune;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import local.plaincraftautotune.HardwareCompatibility.Graphics;
import local.plaincraftautotune.HardwareCompatibility.Plan;
import local.plaincraftautotune.PlainCraftAutoTune.GpuInfo;
import local.plaincraftautotune.PlainCraftAutoTune.Hardware;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class HardwareCompatibilityTest {
    private static final String RTX = "NVIDIA GeForce RTX 4060";
    private static final Graphics FULL = new Graphics(false, false, false);
    private static final Graphics REDUCED = new Graphics(true, true, true);

    private static GpuInfo card(String name, int vramMb) {
        return GpuInfo.fromDetected(name, vramMb, "", "");
    }

    private static Hardware machine(long available, GpuInfo... cards) {
        return new Hardware("test", "test", 8, 16, 3200, 8192, 32768, available,
                false, true, 500, List.of(cards));
    }

    private static Plan plan(String settings, Hardware hardware) {
        return HardwareCompatibility.decide(JsonParser.parseString(settings).getAsJsonObject(), hardware, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Intel(R) UHD Graphics 630", "Intel(R) Arc(TM) 140V GPU",
            "AMD Radeon(TM) Graphics", "AMD Radeon 780M Graphics", "GeForce GT 1030", "GeForce MX450",
            "GeForce GTX 1050 Ti", "Radeon RX 550", "AMD Radeon RX 6400"})
    void lowEndDevicesCanBeTriedExplicitlyWithoutEnablingVisualEffects(String name) {
        Hardware hardware = machine(8192, card(name, 4096));
        assertTrue(HardwareCompatibility.isLowEndGpu(name));
        assertEquals("cpu", plan("{}", hardware).c2mePolicy());
        var preferred = plan("{\"computePreference\":\"GPU\"}", hardware);
        assertEquals("gpu", preferred.c2mePolicy());
        assertEquals(REDUCED, preferred.display(name, true, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Microsoft Basic Display Adapter", "GameViewer Virtual Display Adapter",
            "llvmpipe (LLVM 17.0)", "SwiftShader", "Remote Display Adapter"})
    void softwareDevicesNeverCountAsPhysicalGpus(String name) {
        Plan decision = plan("{\"computePreference\":\"gpu\",\"graphicsCompatibility\":\"full\"}",
                machine(8192, card(name, 16384)));
        assertEquals("cpu", decision.policy());
        assertEquals(REDUCED, decision.display(name, true, true));
    }

    @Test
    void failedAdapterProbeCanRecoverRenderingWhenWindowReportsRealGpu() {
        Plan decision = plan("{}", machine(8192));
        assertEquals("cpu", decision.policy());
        assertEquals(REDUCED, decision.display(null, true, true));
        assertEquals(FULL, decision.display(RTX, true, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {RTX, "AMD Radeon RX 7900 XT", "Intel(R) Arc(TM) A770 Graphics"})
    void highEndDefaultsToFullEffectsAndAutoAcceleration(String name) {
        assertFalse(HardwareCompatibility.isLowEndGpu(name));
        Hardware hardware = machine(8192, card(name, 8192));
        assertEquals("auto", plan("{}", hardware).policy());
        assertEquals(FULL, plan("{}", hardware).display(name, true, true));
        var cpu = plan("{\"computePreference\":\"cpu\"}", hardware);
        assertEquals("cpu", cpu.c2mePolicy());
        assertEquals(FULL, cpu.display(name, true, true));
        assertEquals("auto", plan("{\"graphicsCompatibility\":\"reduced\"}", hardware).policy());
    }

    @ParameterizedTest
    @CsvSource({"3072,8192,cpu", "4095,8192,auto", "8192,1024,cpu", "8192,0,cpu", "8192,-1,auto"})
    void resourceThresholdsDistinguishMissingReadingsFromExhaustedMemory(int vram, int freeRam, String expected) {
        Plan decision = plan("{}", machine(freeRam, card(RTX, vram)));
        assertEquals(expected, decision.policy());
        assertEquals(expected.equals("cpu"), decision.display(RTX, true, true).reduced());
    }

    @Test
    void hybridLaptopSeparatesActualRendererFromComputeDevice() {
        Hardware hardware = machine(8192, card("GameViewer Virtual Display Adapter", 16384),
                card("Intel(R) Iris Xe Graphics", 512), card(RTX, 4095));
        Plan decision = plan("{}", hardware);
        assertEquals(RTX, hardware.bestGpuName());
        assertEquals("auto", decision.c2mePolicy());
        assertEquals(REDUCED, decision.display("Intel(R) Iris Xe Graphics", true, true));
        assertEquals(new Graphics(false, true, false), decision.display(RTX, true, false));
        assertEquals(FULL, decision.display(RTX, true, true));
        Plan full = plan("{\"graphicsCompatibility\":\"full\"}", hardware);
        assertEquals(new Graphics(false, true, true), full.display(RTX, false, false));
        assertEquals(FULL, full.display("Intel(R) Iris Xe Graphics", true, true));
    }

    @Test
    void jvmAndManualVetoesWinOverGpuPreference() {
        Hardware hardware = machine(8192, card(RTX, 8192));
        JsonObject settings = JsonParser.parseString("""
                {"computePreference":"gpu","advancedOverridesEnabled":true,"openclAllowGpuDevices":true,
                 "advancedOverrides":{"openclAllowGpuDevices":false}}
                """).getAsJsonObject();
        var manual = HardwareCompatibility.decide(settings, hardware, true);
        assertEquals("cpu", manual.c2mePolicy());
        assertEquals("gpu", manual.policy());
        settings.addProperty("advancedOverridesEnabled", false);
        assertEquals("gpu", HardwareCompatibility.decide(settings, hardware, true).c2mePolicy());
        assertEquals("cpu", HardwareCompatibility.decide(settings, hardware, false).policy());
    }
}
