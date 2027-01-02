package local.plaincraftautotune;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import local.plaincraftautotune.PlainCraftAutoTuneModMenu.Settings;
import local.plaincraftautotune.PlainCraftAutoTuneModMenu.Targets;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class AutoTuneConfigTest {
    private static final Targets TARGETS = new Targets(true, true, true, true, true, true, true, true);
    private static final String SELF = "plaincraft-autotune.json";
    private static final String CHUNKY = "plaincraft-chunky-autogen.properties";
    private static final String WORKERS = "chunky.maxWorkingCount";
    private static final String C2ME = """
            globalExecutorParallelism = 12
            [noTickViewDistance]
            maxConcurrentChunkLoads = 46
            [openclAccel]
            maxConcurrentTasksPerDevice = 16
            useSmallerBatches = false
            [ioSystem]
            chunkDataCacheSoftLimit = 1536
            chunkDataCacheLimit = 6144
            """;

    @TempDir Path temporary;
    private Path config;
    private Path edits;
    private FabricLoader loader;
    private final List<String> loaded = new java.util.ArrayList<>(List.of("chunky", "plaincraft-chunky-autogen", "ctov", "streamsreflowing"));
    private boolean legacyKernel;
    private final Map<String, String> priorProperties = new HashMap<>();

    @BeforeEach
    void setup() throws IOException {
        config = Files.createDirectory(temporary.resolve("config"));
        edits = Files.createDirectory(temporary.resolve("edits"));
        for (String key : List.of(WORKERS, HardwareCompatibility.OPENCL_ALLOWED,
                HardwareCompatibility.COMPUTE_PREFERENCE, HardwareCompatibility.REDUCED_EFFECTS)) {
            priorProperties.put(key, System.getProperty(key));
        }
        System.setProperty(WORKERS, "original");
        loader = (FabricLoader) Proxy.newProxyInstance(FabricLoader.class.getClassLoader(),
                new Class<?>[]{FabricLoader.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getConfigDir" -> config;
                    case "getGameDir" -> temporary;
                    case "isModLoaded" -> loaded.contains(args[0]);
                    case "getModContainer" -> {
                        assertEquals("streamsreflowing", args[0]);
                        yield Optional.of(Proxy.newProxyInstance(ModContainer.class.getClassLoader(),
                                new Class<?>[]{ModContainer.class}, (mod, op, path) -> {
                                    assertEquals("findPath", op.getName());
                                    assertEquals("streamsreflowing/opencl/StreamsExactHeightKernel.cl", path[0]);
                                    return legacyKernel ? Optional.of(temporary.resolve((String) path[0])) : Optional.empty();
                                }));
                    }
                    default -> throw new AssertionError(method.getName());
                });
    }

    @AfterEach
    void restoreProperties() {
        priorProperties.forEach((key, value) -> {
            if (value == null) System.clearProperty(key);
            else System.setProperty(key, value);
        });
    }

    private void runFirstStage() throws IOException {
        new PlainCraftAutoTune.Runner(loader).run(() -> new PlainCraftAutoTune.Hardware(
                "test", "test", 8, 16, 3200, 8192, 16384, 8192, false, true, 20, List.of()));
    }

    private void launch() throws IOException {
        runFirstStage();
        PlainCraftAutoTuneSafetyGuard.run(loader);
    }

    private JsonObject read(String name) throws IOException {
        return ConfigFiles.readJson(config.resolve(name));
    }

    private Properties chunky() throws IOException {
        Properties values = new Properties();
        try (var reader = Files.newBufferedReader(config.resolve(CHUNKY))) {
            values.load(reader);
        }
        return values;
    }

    private Settings edited(String json) throws IOException {
        Files.writeString(edits.resolve(SELF), json);
        return Settings.load(edits, TARGETS);
    }

    @ParameterizedTest
    @ValueSource(strings = {"dsurround", "worldalive", "eg_particle_interactions"})
    void unsafeParticleTicksRunOnClientThreadOnlyForAffectedCombinations(String provider) throws IOException {
        Path path = config.resolve("particle_core_config.toml");
        String original = "asynchronousTicking = true\r\ncullingBehavior = \"AGGRESSIVE\"\r\n";
        Files.writeString(path, original);
        loaded.add("particle_core");
        runFirstStage();
        assertEquals(original, Files.readString(path));
        loaded.add(provider);
        runFirstStage();
        assertEquals(original.replace("true", "false"), Files.readString(path));
        Files.delete(path);
        runFirstStage();
        assertEquals("asynchronousTicking = false\n", Files.readString(path));
    }

    @Test
    void disabledSkipsBothEntrypointsIncludingDefaultsAndZgc() throws IOException {
        String original = "{\"external\":{\"enabled\":true},\"enabled\":false}";
        Files.writeString(config.resolve(SELF), original);
        Files.writeString(config.resolve("c2me.toml"), C2ME);
        Files.writeString(config.resolve(CHUNKY), "enabled=true\n");
        new PlainCraftAutoTune.Runner(loader).run(() -> fail("hardware detection ran"));
        PlainCraftAutoTuneSafetyGuard.run(loader);
        assertEquals("original", System.getProperty(WORKERS));
        assertEquals(original, Files.readString(config.resolve(SELF)));
        assertEquals(C2ME, Files.readString(config.resolve("c2me.toml")));
        assertEquals("enabled=true\n", Files.readString(config.resolve(CHUNKY)));
        try (var paths = Files.list(config)) {
            assertEquals(3, paths.count());
        }
    }

    @Test
    void disabledDuringHardwareDetectionPreservesNewFile() throws IOException {
        String changed = "{\"enabled\":false,\"userField\":\"new\"}";
        Files.writeString(config.resolve(SELF), "{\"enabled\":true}");
        new PlainCraftAutoTune.Runner(loader).run(() -> {
            try {
                Files.writeString(config.resolve(SELF), changed);
            } catch (IOException failure) {
                fail(failure);
            }
            return new PlainCraftAutoTune.Hardware("test", "test", 8, 16, 3200, 8192, 16384, 8192, false, true, 20, List.of());
        });
        assertFalse(PlainCraftAutoTuneSafetyGuard.run(loader));
        assertEquals(changed, Files.readString(config.resolve(SELF)));
        assertFalse(Files.exists(config.resolve(CHUNKY)));
    }

    @Test
    void menuAndBothLaunchStagesRetainGpuSwitchesAndThreadOverrides() throws IOException {
        var opened = Settings.load(config, TARGETS);
        Files.writeString(config.resolve(SELF), """
                {"writeBackups":false,"external":7,"advancedOverrides":{"voxyServiceThreads":5}}
                """);
        edited("""
                {"computePreference":"cpu","graphicsCompatibility":"reduced","advancedOverridesEnabled":true}
                """).save(config, opened);
        String controls = """
                enabled = false
                allowGPUDevices = true
                allowCPUDevices = "default"
                """;
        Files.writeString(config.resolve("c2me.toml"), C2ME.replace("[openclAccel]\n", "[openclAccel]\n" + controls));
        Files.writeString(config.resolve("voxy-config.json"),
                "{\"enabled\":true,\"enable_rendering\":false,\"sub_division_size\":131.79999}");
        String iris = "enableShaders=true\nshaderPack=photon_v1.3b.zip\n";
        Files.writeString(config.resolve("iris.properties"), iris);
        Files.writeString(config.resolve(CHUNKY), "adaptiveOpenclEnabled=false\n");
        launch();
        var saved = read(SELF);
        assertEquals(7, saved.get("external").getAsInt());
        assertEquals("cpu", saved.get("computePreference").getAsString());
        assertEquals("reduced", saved.get("graphicsCompatibility").getAsString());
        assertEquals("cpu", saved.getAsJsonObject("lastCompatibility").get("c2meOpenclPolicy").getAsString());
        assertEquals("false", System.getProperty(HardwareCompatibility.OPENCL_ALLOWED));
        assertEquals("cpu", System.getProperty(HardwareCompatibility.COMPUTE_PREFERENCE));
        assertEquals("true", System.getProperty(HardwareCompatibility.REDUCED_EFFECTS));
        assertTrue(HardwareCompatibility.skipVoxy());
        assertTrue(HardwareCompatibility.skipShaders());
        String c2me = Files.readString(config.resolve("c2me.toml"));
        assertTrue(c2me.contains(controls));
        assertTrue(Integer.parseInt(c2me.lines().findFirst().orElseThrow().split("=")[1].trim()) > 1);
        assertEquals("false", chunky().getProperty("adaptiveOpenclEnabled"));
        assertEquals(5, read("voxy-config.json").get("service_threads").getAsInt());
        assertEquals(131.79999f, read("voxy-config.json").get("sub_division_size").getAsFloat());
        assertTrue(read("voxy-config.json").get("enabled").getAsBoolean());
        assertFalse(read("voxy-config.json").get("enable_rendering").getAsBoolean());
        assertEquals(iris, Files.readString(config.resolve("iris.properties")));

        var before = Settings.load(config, TARGETS);
        saved.addProperty("computePreference", "gpu");
        saved.addProperty("graphicsCompatibility", "full");
        Files.writeString(edits.resolve(SELF), saved.toString());
        Settings.load(edits, TARGETS).save(config, before);
        new PlainCraftAutoTune.Runner(loader).run(() -> new PlainCraftAutoTune.Hardware(
                "test", "test", 8, 16, 3200, 8192, 16384, 8192, false, true, 20,
                List.of(PlainCraftAutoTune.GpuInfo.fromDetected("NVIDIA GeForce RTX 4060", 8192, "", ""))));
        assertEquals("true", System.getProperty(HardwareCompatibility.OPENCL_ALLOWED));
        assertEquals("gpu", System.getProperty(HardwareCompatibility.COMPUTE_PREFERENCE));
        assertEquals("false", System.getProperty(HardwareCompatibility.REDUCED_EFFECTS));
        assertFalse(HardwareCompatibility.skipVoxy());
        assertFalse(HardwareCompatibility.skipShaders());
        assertTrue(Files.readString(config.resolve("c2me.toml")).contains(controls));
        assertEquals(iris, Files.readString(config.resolve("iris.properties")));
    }

    @Test
    void offKeepsGeneralC2meProfileAndExistingChunkyFile() throws IOException {
        Files.writeString(config.resolve(SELF), """
                {"chunkyPregenerationMode":"OFF","mode":"extreme","advancedOverridesEnabled":true,
                 "advancedOverrides":{"c2meParallelism":3,"openclTasksPerDevice":7,"noTickConcurrentLoads":11,
                   "chunkyC2meParallelism":21,"chunkyOpenclTasksPerDevice":27,"chunkyMaxWorkingCount":65}}
                """);
        String original = "# manual\nstartupDelaySeconds=139\nprofile=slow\n";
        Files.writeString(config.resolve(CHUNKY), original);
        Files.writeString(config.resolve("c2me.toml"), C2ME);
        launch();
        assertEquals("original", System.getProperty(WORKERS));
        assertEquals(original, Files.readString(config.resolve(CHUNKY)));
        assertEquals("off", read(SELF).get("lastChunkyPregenerationMode").getAsString());
        String c2me = Files.readString(config.resolve("c2me.toml"));
        assertTrue(c2me.contains("globalExecutorParallelism = 3\n"));
        assertTrue(c2me.contains("maxConcurrentTasksPerDevice = 7\n"));
        assertTrue(c2me.contains("maxConcurrentChunkLoads = 11\n"));
    }

    @Test
    void bothStartupStagesShareSodiumWithoutChangingVoxyDistance() throws IOException {
        Files.writeString(config.resolve("voxy-config.json"), """
                {"service_threads":2,"dont_use_sodium_builder_threads":true,"section_render_distance":64.0}
                """);
        runFirstStage();
        JsonObject first = read("voxy-config.json");
        assertEquals(8, first.get("service_threads").getAsInt());
        assertEquals(72.0f, first.get("sub_division_size").getAsFloat());
        assertFalse(first.get("dont_use_sodium_builder_threads").getAsBoolean());
        assertEquals(64, first.get("section_render_distance").getAsInt());

        Files.writeString(config.resolve("voxy-config.json"), """
                {"service_threads":1,"dont_use_sodium_builder_threads":true,"section_render_distance":64.0}
                """);
        PlainCraftAutoTuneSafetyGuard.run(loader);
        assertEquals(first, read("voxy-config.json"));
        assertEquals(16, read("sodium-options.json").getAsJsonObject("performance").get("chunk_builder_threads").getAsInt());
    }

    @Test
    void subdivisionDefaultIsOnlySeededUntilThePlayerChoosesAValue() throws IOException {
        launch();
        var voxy = read("voxy-config.json");
        assertEquals(72.0f, voxy.get("sub_division_size").getAsFloat());
        voxy.addProperty("sub_division_size", 64.0f);
        Files.writeString(config.resolve("voxy-config.json"), voxy.toString());
        launch();
        assertEquals(64.0f, read("voxy-config.json").get("sub_division_size").getAsFloat());
    }

    @Test
    void savedAdvancedValuesReachBothStartupStages() throws IOException {
        Files.writeString(config.resolve(SELF), """
                {"sodiumRenderAhead":5,"advancedOverrides":{"unknown":37,"chunkyC2meParallelism":12}}
                """);
        Files.writeString(config.resolve("c2me.toml"), C2ME);
        Files.writeString(config.resolve(CHUNKY), "performanceC2meParallelismMode=auto\n");
        Settings opened = Settings.load(config, TARGETS);
        Settings edited = edited("""
                {"advancedOverridesEnabled":true,"advancedOverrides":{
                 "c2meParallelism":3,"noTickConcurrentLoads":11,"openclTasksPerDevice":6,"chunkyMaxWorkingCount":19,
                 "chunkyC2meParallelism":5,"chunkyOpenclTasksPerDevice":7,
                 "voxyServiceThreads":3,"voxyMaxQueueSize":1400,"voxyMaxActiveTasks":4,
                 "sodiumChunkBuilderThreads":4,"sodiumRenderAhead":2,"stutterWorkerCount":7,"stutterThreadPriority":4,
                 "predictionLoadingSpeed":1.25,"predictionArea":9,"smartChunkLoadingSpeed":1.1}}
                """);
        edited.save(config, opened);
        assertEquals(edited.advanced(), Settings.load(config, TARGETS).advanced());
        assertEquals(37, read(SELF).getAsJsonObject("advancedOverrides").get("unknown").getAsInt());
        launch();
        assertEquals(3, read("voxy-config.json").get("service_threads").getAsInt());
        assertFalse(read("voxy-config.json").get("dont_use_sodium_builder_threads").getAsBoolean());
        assertFalse(Files.exists(config.resolve("voxyworldgenv2.json")));
        assertFalse(Files.exists(config.resolve("threadtweak.json")));
        assertFalse(Files.exists(config.resolve("smoothboot.json")));
        assertEquals(4, read("sodium-options.json").getAsJsonObject("performance").get("chunk_builder_threads").getAsInt());
        assertEquals(2, read("sodium-options.json").getAsJsonObject("advanced").get("cpu_render_ahead_limit").getAsInt());
        assertEquals(7, read("stutterfix-config.json").get("main_worker_executor_count").getAsInt());
        assertEquals(4, read("stutterfix-config.json").get("render_thread_priority").getAsInt());
        JsonObject better = read("betterchunkloading.json");
        assertEquals(1.25, better.getAsJsonObject("predictionLoadingSpeed").get("predictionLoadingSpeed").getAsDouble());
        assertEquals(9, better.getAsJsonObject("predictionarea").get("predictionarea").getAsInt());
        assertEquals(1.1, better.getAsJsonObject("smartChunkLoadingSpeed").get("smartChunkLoadingSpeed").getAsDouble());
        assertEquals("19", System.getProperty(WORKERS));
        assertEquals("5", chunky().getProperty("performanceC2meParallelism"));
        assertEquals("7", chunky().getProperty("performanceOpenclMaxTasks"));
        String c2me = Files.readString(config.resolve("c2me.toml"));
        assertTrue(c2me.contains("globalExecutorParallelism = 3\n"));
        assertTrue(c2me.contains("maxConcurrentChunkLoads = 11\n"));
        assertTrue(c2me.contains("maxConcurrentTasksPerDevice = 6\n"));
    }

    @Test
    void unrelatedMenuEditPreservesDisabledOverridesOtherFilesAndExternalEdits() throws IOException {
        String autoTune = """
                {"writeBackups":true,"advancedOverridesEnabled":false,
                 "advancedOverrides":{"chunkyAutoGenStartupWorkingCount":16,"chunkyAutoGenSteadyWorkingCount":16,
                  "chunkyAutoGenStartupDelaySeconds":60,"sodiumRenderAhead":2,"unknown":true}}
                """;
        String original = "# 手写配置\r\nstartupWorkingCount=4\r\nsteadyWorkingCount=46\r\nstartupDelaySeconds=90\r\nstartupRadiusChunks=28\r\n";
        Files.writeString(config.resolve(CHUNKY), original);
        Files.writeString(config.resolve(SELF), autoTune);
        Settings opened = Settings.load(config, TARGETS);
        String external = autoTune.replace("\"sodiumRenderAhead\":2", "\"sodiumRenderAhead\":3");
        Files.writeString(config.resolve(SELF), external);
        edited(autoTune.replace("\"writeBackups\":true", "\"writeBackups\":false")).save(config, opened);
        assertEquals(original, Files.readString(config.resolve(CHUNKY)));
        assertFalse(Files.exists(config.resolve("xaero")));
        assertFalse(Files.exists(config.resolve("codex-backups")));
        assertEquals(3, read(SELF).getAsJsonObject("advancedOverrides").get("sodiumRenderAhead").getAsInt());
        assertFalse(read(SELF).get("writeBackups").getAsBoolean());
        assertEquals(3, read(SELF).size());
    }

    @Test
    void explicitChunkyChangeOnlyUpdatesThatKey() throws IOException {
        String original = "# owner\nstartupWorkingCount=4\nsteadyWorkingCount=46\nstartupDelaySeconds=90\nforceLoadExistingChunks=false\n";
        Files.writeString(config.resolve(CHUNKY), original);
        Files.writeString(config.resolve(SELF), "{\"advancedOverridesEnabled\":true}");
        Settings opened = Settings.load(config, TARGETS);
        edited("{\"advancedOverridesEnabled\":true,\"advancedOverrides\":{\"chunkyAutoGenStartupDelaySeconds\":75}}")
                .save(config, opened);
        assertEquals(original.replace("=90", "=75"), Files.readString(config.resolve(CHUNKY)));
    }

    @Test
    void legacyAdvancedSettingsSurviveUntilExplicitlyEdited() throws IOException {
        String original = """
                {"sodiumRenderAhead":3,"advancedOverridesEnabled":true,
                 "advancedOverrides":{"predictionLoadingSpeed":0.7654,"voxyServiceThreads":40,"other":null}}
                """;
        Files.writeString(config.resolve(SELF), original);
        Settings opened = Settings.load(config, TARGETS);
        assertEquals(3, opened.advanced().sodiumRenderAhead());
        opened.save(config, opened);
        assertEquals(original, Files.readString(config.resolve(SELF)));
        edited(original.replace("\"sodiumRenderAhead\":3", "\"sodiumRenderAhead\":6")).save(config, opened);
        JsonObject saved = read(SELF).getAsJsonObject("advancedOverrides");
        assertEquals(6, saved.get("sodiumRenderAhead").getAsInt());
        assertEquals(0.7654, saved.get("predictionLoadingSpeed").getAsDouble());
        assertEquals(40, saved.get("voxyServiceThreads").getAsInt());
        assertTrue(saved.get("other").isJsonNull());
        assertFalse(Files.exists(config.resolve(CHUNKY)));
    }

    @Test
    void xaeroMenuPersistsOnlyTheEditedKeyThroughLaunch() throws IOException {
        Path client = config.resolve("xaero/world-map/client.cfg");
        Path editedClient = edits.resolve("xaero/world-map/client.cfg");
        Files.createDirectories(client.getParent());
        Files.createDirectories(editedClient.getParent());
        Files.writeString(client, "# custom\nmax_loaded_regions = 120\n");
        Files.writeString(editedClient, "max_loaded_regions = 212\n");
        Settings.load(edits, TARGETS).save(config, Settings.load(config, TARGETS));
        launch();
        assertEquals("# custom\nmax_loaded_regions = 212\n", Files.readString(client));
        assertFalse(Files.exists(client.resolveSibling("profiles/default.cfg")));
    }

    @Test
    void fourMenuSwitchesPersistIndependently() throws IOException {
        for (int flags = 0; flags < 16; flags++) {
            Settings opened = Settings.load(config, TARGETS);
            Settings edited = edited("""
                    {"enabled":%s,"writeBackups":%s,"keepCtovLargeVillages":%s,"advancedOverridesEnabled":%s}
                    """.formatted((flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, (flags & 8) != 0));
            edited.save(config, opened);
            assertEquals(edited, Settings.load(config, TARGETS));
        }
        assertFalse(Files.exists(config.resolve(CHUNKY)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void disabledAdvancedValuesSurviveLaunchAndChunkyOwnsExistingChunks(boolean existing) throws IOException {
        Files.writeString(config.resolve(SELF), """
                {"advancedOverridesEnabled":false,"advancedOverrides":{"sodiumRenderAhead":2},
                 "chunkyAutoGenForceLoadExistingChunks":%s}
                """.formatted(!existing));
        Files.writeString(config.resolve(CHUNKY), "enabled=false\nforceLoadExistingChunks=" + existing
                + "\nperformanceVoxyRebuildMode=" + !existing + "\n");
        launch();
        assertEquals(Boolean.toString(existing), chunky().getProperty("forceLoadExistingChunks"));
        assertEquals("false", chunky().getProperty("enabled"));
        assertEquals("false", chunky().getProperty("startupAggressive"));
        assertEquals(2, read(SELF).getAsJsonObject("advancedOverrides").get("sodiumRenderAhead").getAsInt());
        assertEquals(5, read("sodium-options.json").getAsJsonObject("advanced").get("cpu_render_ahead_limit").getAsInt());
    }

    @ParameterizedTest
    @CsvSource({"true,5,5", "true,0,1", "true,-1,1", "false,0,0"})
    void villageWeightKeepsPositiveValues(boolean keep, int weight, int expected) throws IOException {
        Files.writeString(config.resolve(SELF), "{\"keepCtovLargeVillages\":" + keep + "}");
        Files.writeString(config.resolve("ctov.json"), """
                {"structures":{"generatelargeVillage":false},"weights":{"largeVillageWeight":%d}}
                """.formatted(weight));
        launch();
        assertEquals(keep, read("ctov.json").getAsJsonObject("structures").get("generatelargeVillage").getAsBoolean());
        assertEquals(expected, read("ctov.json").getAsJsonObject("weights").get("largeVillageWeight").getAsInt());
    }

    @Test
    void cpuOnlyStreamsKeepsItsOwnPrewarmSettings() throws IOException {
        Path streams = config.resolve("plaincraft-streams-prewarm.properties");
        String original = "maxRiverPlanY=140\r\nstartupRadiusChunks=140\r\n";
        Files.writeString(streams, original);
        launch();
        assertEquals(original, Files.readString(streams));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void backupPolicyAppliesToGuardAndOriginalIsRecoverable(boolean backups) throws IOException {
        legacyKernel = true;
        Files.writeString(config.resolve(SELF), "{\"writeBackups\":" + backups + "}");
        Path streams = config.resolve("plaincraft-streams-prewarm.properties");
        String original = "# 采样\r\ngpuTerrainSampling=true\r\n";
        Files.writeString(streams, original);
        Files.writeString(config.resolve("c2me.toml"), C2ME);
        launch();
        assertEquals(original.replace("true", "false"), Files.readString(streams));
        Path backupsDir = config.resolve("codex-backups");
        assertEquals(backups, Files.exists(backupsDir));
        if (backups) {
            try (var paths = Files.list(backupsDir)) {
                List<String> contents = new java.util.ArrayList<>();
                for (Path path : paths.toList()) contents.add(Files.readString(path));
                assertTrue(contents.contains(original));
                assertTrue(contents.contains(C2ME));
            }
        }
    }

    @Test
    void malformedSettingsBlockStartupAndMenuReplacement() throws IOException {
        Settings opened = Settings.load(config, TARGETS);
        String damaged = "{\"enabled\":";
        Files.writeString(config.resolve(SELF), damaged);
        Settings edited = edited("{\"mode\":\"high\"}");
        assertThrows(IllegalStateException.class, () -> edited.save(config, opened));
        assertThrows(IOException.class, this::launch);
        assertThrows(IOException.class, () -> PlainCraftAutoTuneSafetyGuard.run(loader));
        assertEquals(damaged, Files.readString(config.resolve(SELF)));
    }
}
