package local.plaincraftautotune;

import static local.plaincraftautotune.PlainCraftAutoTune.getBoolean;
import static local.plaincraftautotune.PlainCraftAutoTune.getString;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.Locale;
import java.util.regex.Pattern;
import local.plaincraftautotune.PlainCraftAutoTune.GpuInfo;
import local.plaincraftautotune.PlainCraftAutoTune.Hardware;
import net.fabricmc.loader.api.FabricLoader;

/** C2ME 的 Mixin 插件早于 preLaunch 执行。此类必须能在没有游戏类和 OpenGL 上下文时使用。 */
public final class HardwareCompatibility {
    static final String OPENCL_ALLOWED = "plaincraft.autotune.openclAllowed";
    static final String COMPUTE_PREFERENCE = "plaincraft.autotune.computePreference";
    static final String REDUCED_EFFECTS = "plaincraft.autotune.reducedEffects";
    private static final boolean JVM_ALLOWS_OPENCL = Boolean.parseBoolean(System.getProperty(OPENCL_ALLOWED, "true"));
    private static final Pattern ENTRY_LEVEL = Pattern.compile(
            "\\b(?:geforce\\s+(?:mx\\s*\\d+|gt\\s*\\d+)|gtx\\s*(?:\\d{3}|10[35]0|1630)"
                    + "|rx\\s*(?:[45][56]0|[56][45]00)|radeon\\s+(?:r[2357]|hd\\s*\\d+))\\b");
    private static Hardware detected;
    private static volatile Plan startup;
    private static volatile Graphics graphics = new Graphics(false, false, false);

    private HardwareCompatibility() {}

    static synchronized Hardware detect(FabricLoader loader) {
        if (detected == null) detected = Hardware.detect(loader);
        return detected;
    }

    /** C2ME 可选入口。default 由 C2ME 自行决定，auto/gpu 仍须通过实际 OpenCL 设备和编译检查。 */
    public static String openclPolicy() {
        Plan plan = startup;
        if (plan != null) return plan.c2mePolicy();
        try {
            FabricLoader loader = FabricLoader.getInstance();
            JsonObject settings = ConfigFiles.readJson(loader.getConfigDir().resolve("plaincraft-autotune.json"));
            if (!getBoolean(settings, "enabled", true)) return "default";
            return decide(settings, detect(loader), JVM_ALLOWS_OPENCL).c2mePolicy();
        } catch (IOException | RuntimeException failure) {
            System.err.println("[PlainCraft AutoTune] OpenCL policy unavailable, using CPU: " + failure.getMessage());
            return "cpu";
        }
    }

    /** 也用于 C2ME 枚举到的每个真实设备，避免双显卡电脑把核显当成高性能独显。 */
    public static boolean isLowEndGpu(String name) {
        if (name == null || name.isBlank()) return true;
        String model = name.toLowerCase(Locale.ROOT);
        return GpuInfo.isIntegratedGpu(model) || isSoftwareAdapter(model) || ENTRY_LEVEL.matcher(model).find();
    }

    static boolean isSoftwareAdapter(String name) {
        String model = name.toLowerCase(Locale.ROOT);
        return model.isBlank() || model.equals("unknown") || model.contains("microsoft basic")
                || model.contains("remote display") || model.contains("virtual display")
                || model.contains("indirect display") || model.contains("dummy display")
                || model.contains("gameviewer") || model.contains("parsec") || model.contains("miracast")
                || model.contains("llvmpipe") || model.contains("softpipe") || model.contains("swiftshader")
                || model.contains("software adapter") || model.contains("gdi generic");
    }

    static Plan decide(JsonObject settings, Hardware hardware, boolean jvmAllowsOpencl) {
        String compute = getString(settings, "computePreference", "auto").trim().toLowerCase(Locale.ROOT);
        String display = getString(settings, "graphicsCompatibility", "auto").trim().toLowerCase(Locale.ROOT);
        String mode = getString(settings, "mode", "auto").trim().toLowerCase(Locale.ROOT);
        boolean lowProfile = mode.equals("legacy") || mode.equals("low");
        boolean limitedMemory = hardware.maxHeapMb > 0 && hardware.maxHeapMb < 6144
                || hardware.totalPhysicalMemoryMb > 0 && hardware.totalPhysicalMemoryMb < 8192
                || hardware.availableMemoryMb >= 0 && hardware.availableMemoryMb < 1536;
        boolean missingGpu = hardware.bestGpuTier() == 0;
        int vram = hardware.bestGpuVramMb();
        boolean limitedGpu = hardware.bestGpuTier() <= 1 || isLowEndGpu(hardware.bestGpuName())
                || vram > 0 && vram <= 3072;
        String policy;
        String reason;
        if (!jvmAllowsOpencl) {
            policy = "cpu";
            reason = "jvm-disabled";
        } else if (compute.equals("cpu") || missingGpu) {
            policy = "cpu";
            reason = compute.equals("cpu") ? "cpu-preferred" : "no-gpu";
        } else if (compute.equals("gpu")) {
            policy = "gpu";
            reason = "gpu-preferred";
        } else if (limitedMemory || limitedGpu) {
            policy = "cpu";
            reason = limitedMemory ? "limited-memory" : "limited-gpu";
        } else {
            policy = "auto";
            reason = "automatic";
        }
        boolean c2meDisabled = getBoolean(settings, "advancedOverridesEnabled", false)
                && !getBoolean(PlainCraftAutoTune.advancedOverrides(settings), "openclAllowGpuDevices", true);
        boolean limitedSystem = limitedMemory || hardware.logicalProcessors <= 4 || lowProfile;
        return new Plan(policy, reason, c2meDisabled, display, limitedSystem, limitedGpu, missingGpu);
    }

    static Plan publish(JsonObject settings, Hardware hardware) {
        Plan plan = decide(settings, hardware, JVM_ALLOWS_OPENCL);
        startup = plan;
        System.setProperty(OPENCL_ALLOWED, Boolean.toString(!plan.policy.equals("cpu")));
        System.setProperty(COMPUTE_PREFERENCE, plan.policy);
        setGraphics(plan.display(null, true, true));
        System.out.printf("[PlainCraft AutoTune] OpenCL policy=%s (%s), C2ME=%s, reduced effects=%s%n",
                plan.policy, plan.reason, plan.c2mePolicy(), graphics.reduced);
        return plan;
    }

    /** 窗口创建后以实际使用的渲染设备复核，计算设备可以与渲染设备不同。 */
    public static void rendererReady(String renderer, boolean shaderSupport, boolean voxySupport) {
        Plan plan = startup;
        if (plan == null) return;
        setGraphics(plan.display(renderer, shaderSupport, voxySupport));
        System.out.printf("[PlainCraft AutoTune] Renderer=%s, reduced effects=%s, skip Voxy=%s, skip shaders=%s%n",
                renderer, graphics.reduced, graphics.skipVoxy, graphics.skipShaders);
    }

    private static void setGraphics(Graphics result) {
        graphics = result;
        System.setProperty(REDUCED_EFFECTS, Boolean.toString(result.reduced));
    }

    public static boolean skipVoxy() {
        return graphics.skipVoxy;
    }

    public static boolean enabled() {
        return startup != null;
    }

    public static boolean skipShaders() {
        return graphics.skipShaders;
    }

    record Graphics(boolean reduced, boolean skipVoxy, boolean skipShaders) {}

    record Plan(String policy, String reason, boolean c2meDisabled, String graphicsMode,
                boolean limitedSystem, boolean limitedGpu, boolean missingGpu) {
        String c2mePolicy() {
            return c2meDisabled ? "cpu" : policy;
        }

        Graphics display(String renderer, boolean shaderSupport, boolean voxySupport) {
            boolean hasRenderer = renderer != null && !renderer.isBlank();
            boolean unavailable = hasRenderer ? isSoftwareAdapter(renderer) : missingGpu;
            // OS 探测失败时，窗口提供的真实设备仍可恢复完整效果。
            boolean weakGpu = limitedGpu && !missingGpu || hasRenderer && isLowEndGpu(renderer);
            boolean reduce = unavailable || graphicsMode.equals("reduced")
                    || !graphicsMode.equals("full") && (limitedSystem || weakGpu || !shaderSupport);
            return new Graphics(reduce, reduce || !voxySupport, reduce || !shaderSupport);
        }

        JsonObject diagnostics() {
            JsonObject result = new JsonObject();
            result.addProperty("openclPolicy", policy);
            result.addProperty("reason", reason);
            result.addProperty("c2meOpenclPolicy", c2mePolicy());
            result.addProperty("graphicsCompatibility", graphicsMode);
            result.addProperty("reducedEffectsAtStartup", display(null, true, true).reduced);
            return result;
        }
    }
}
