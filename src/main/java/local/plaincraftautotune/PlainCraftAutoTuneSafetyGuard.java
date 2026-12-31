/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
 */
package local.plaincraftautotune;

import static local.plaincraftautotune.PlainCraftAutoTune.asObject;
import static local.plaincraftautotune.PlainCraftAutoTune.getBoolean;
import static local.plaincraftautotune.PlainCraftAutoTune.getInt;
import static local.plaincraftautotune.PlainCraftAutoTune.getString;
import static local.plaincraftautotune.PlainCraftAutoTune.overrideInt;

import com.google.gson.JsonObject;
import net.shiroha233.roadweaver.api.incoming.ChunkyRuntimeApi;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class PlainCraftAutoTuneSafetyGuard
implements PreLaunchEntrypoint {
    public void onPreLaunch() {
        try {
            if (run(FabricLoader.getInstance())) reloadStreamingSettings();
        } catch (IOException | IllegalArgumentException failure) {
            System.err.println("[PlainCraft AutoTune] Adaptive generation guard failed: " + failure.getMessage());
        }
    }

    static boolean run(FabricLoader loader) throws IOException {
        Path configDir = loader.getConfigDir();
        Path chunkyPath = configDir.resolve("plaincraft-chunky-autogen.properties");
        Path settingsPath = configDir.resolve("plaincraft-autotune.json");
        JsonObject settings = ConfigFiles.readJson(settingsPath);
        if (!getBoolean(settings, "enabled", true)) return false;
        ConfigFiles files = new ConfigFiles(configDir, getBoolean(settings, "writeBackups", true));
        ZgcMemoryGovernor.initialize(configDir);
        Properties properties = loadProperties(chunkyPath);
        if (!readBoolean(properties, "performanceSafetyGuardEnabled", true)) {
            System.out.println("[PlainCraft AutoTune] Performance safety guard disabled by configuration.");
            return false;
        }
        Hardware hardware = Hardware.detect(settings.toString());
        String profile = getString(settings, "mode", "auto");
        String requestedMode = getString(settings, "chunkyPregenerationMode", "auto").trim();
        boolean chunkyLoaded = loader.isModLoaded("chunky");
        boolean tuneChunky = chunkyLoaded && !"off".equalsIgnoreCase(requestedMode);
        String autoGenMode = normalizeAutoGenerationMode(getString(settings, "chunkyAutoGenMode", "auto"));
        boolean useOverrides = getBoolean(settings, "advancedOverridesEnabled", false);
        JsonObject overrides = useOverrides ? PlainCraftAutoTune.advancedOverrides(settings) : new JsonObject();
        int worldHeight = PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceWorldHeight", 2176, 384, 8192);
        int defaultSoftLimit = PlainCraftAutoTuneSafetyGuard.heightScaledChunkDataCacheSoftLimit(worldHeight);
        int cacheSoftLimit = getInt(overrides, "c2meChunkDataCacheSoftLimit", defaultSoftLimit);
        if (cacheSoftLimit <= 0) {
            cacheSoftLimit = defaultSoftLimit;
        }
        int defaultCacheLimit = Math.min(32768, cacheSoftLimit * 4);
        int cacheLimit = getInt(overrides, "c2meChunkDataCacheLimit", defaultCacheLimit);
        if (cacheLimit < cacheSoftLimit) {
            cacheLimit = defaultCacheLimit;
        }
        boolean voxyRebuild = PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceVoxyRebuildMode", false);
        PerformancePlan performancePlan = PerformancePlan.select(profile, requestedMode, autoGenMode, hardware, worldHeight);
        boolean manualEnabled = PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceManualOverridesEnabled", false);
        boolean manualParallelism = "manual".equalsIgnoreCase(properties.getProperty("performanceC2meParallelismMode", "auto").trim());
        boolean manualPerformance = manualEnabled && manualParallelism;
        if (manualPerformance) {
            performancePlan = performancePlan.withOverrides(
                    readInt(properties, "performanceC2meParallelism", performancePlan.c2meParallelism, 1, 128),
                    readInt(properties, "performanceOpenclMaxTasks", performancePlan.openClMaximum, 1, 32),
                    readInt(properties, "performanceChunkyHardMaxWorkingCount", performancePlan.chunkyMaximum, 4, 64),
                    readInt(properties, "performanceVoxyServiceThreads", performancePlan.voxyThreads, 1, 8));
        }
        int parallelism = overrideInt(overrides, "c2meParallelism", performancePlan.c2meParallelism, 1, 64);
        int openClTasks = overrideInt(overrides, "openclTasksPerDevice", performancePlan.openClMaximum, 4, 256);
        int chunkyParallelism = overrideInt(overrides, "chunkyC2meParallelism", performancePlan.c2meParallelism, 1, 64);
        int chunkyOpenClTasks = overrideInt(overrides, "chunkyOpenclTasksPerDevice", performancePlan.openClMaximum, 4, 256);
        int chunkyMaximum = overrideInt(overrides, "chunkyMaxWorkingCount", performancePlan.chunkyMaximum, 1, 2048);
        int voxyThreads = overrideInt(overrides, "voxyServiceThreads", performancePlan.voxyThreads, 1, 32);
        int startupWorkingCount = overrideInt(overrides, "chunkyAutoGenStartupWorkingCount", Math.min(performancePlan.startupWorkingCount, chunkyMaximum), 0, 2048);
        int steadyWorkingCount = overrideInt(overrides, "chunkyAutoGenSteadyWorkingCount", Math.min(performancePlan.steadyWorkingCount, chunkyMaximum), 0, 2048);
        int startupDelay = overrideInt(overrides, "chunkyAutoGenStartupDelaySeconds", 90, 1, 600);
        int radius = getInt(settings, "chunkyAutoGenRadiusChunks", 64);
        int teleportWorkingCount = Math.min(performancePlan.teleportWorkingCount, chunkyMaximum);
        int sodiumRenderAhead = overrideInt(overrides, "sodiumRenderAhead", 5, 1, 8);
        if (tuneChunky) System.setProperty("chunky.maxWorkingCount", Integer.toString(chunkyMaximum));
        int defaultTreeMaximum = Math.min(24, chunkyMaximum);
        int treeMaximum = manualPerformance && !useOverrides ? PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceChunkyHugeTreeMaxWorkingCount", defaultTreeMaximum, 0, Math.max(0, chunkyMaximum)) : defaultTreeMaximum;
        int defaultWindowMaximum = Math.min(36, chunkyMaximum);
        int windowMaximum = manualPerformance && !useOverrides ? PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceChunkyHighWindowFallbackWorkingCount", defaultWindowMaximum, 0, Math.max(0, chunkyMaximum)) : defaultWindowMaximum;
        int highWindowPressure = manualPerformance ? PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceChunkyHighWindowVoxyPressurePercent", 35, 5, 100) : 35;
        boolean defaultSmallBatches = manualPerformance ? PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceOpenclUseSmallerBatches", false) : hardware.integratedGpu || hardware.usableVramMb < 6000;
        boolean smallBatches = getBoolean(overrides, "openclUseSmallerBatches", defaultSmallBatches);
        boolean chunkySmallBatches = getBoolean(overrides, "chunkyUseSmallerBatches", smallBatches);
        // PlainCraft：lowPriorityQueues 的默认值由 false 改为 true，与 C2ME 官方默认保持一致。
        //
        // C2ME 的 c2me.toml 里该项官方默认是 true，注释为：
        //   # (Default: true) Whether to attempt to lower the priority of the command queues
        //   # This may reduce the fps drop caused by the OpenCL acceleration
        // 即「让世界生成的 OpenCL 计算排低优先级队列，把 GPU 让给渲染」，专门用于减少
        // OpenCL 加速引起的掉帧。
        //
        // 而本类此前把默认值写成 false，导致每次 preLaunch 都把 C2ME 的 true 覆盖成
        // false，白丢这个防掉帧特性（真机日志实证：
        //   Config openclAccel.lowPriorityQueues changed from true to false）。
        //
        // 注意：该特性需要设备支持 cl_khr_priority_hints / cl_khr_throttle_hints。
        // 实测 NVIDIA RTX 4060 的 OpenCL 驱动【不支持】这两个扩展，因此在本机为
        // 空操作（C2ME 会打印 is not supported 并回落到普通队列），改与不改无差异；
        // 但对支持该扩展的设备（部分 Intel / AMD）可正常生效。
        boolean lowPriority = getBoolean(overrides, "openclLowPriorityQueues", readBoolean(properties, "performanceOpenclLowPriorityQueues", true));
        boolean explicitFlushes = manualPerformance && PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceOpenclExplicitFlushes", false);
        boolean nvidiaFastCompilation = true;
        boolean fastNoiseLoaded = loader.isModLoaded("zfastnoise");
        Path c2me = configDir.resolve("c2me.toml");
        if (Files.isRegularFile(c2me)) {
            Map<String, String> changes = new LinkedHashMap<>();
            if (tuneChunky) {
                int loads = overrideInt(overrides, "noTickConcurrentLoads", Math.max(8, chunkyMaximum), 4, 256);
                changes.put("globalExecutorParallelism", Integer.toString(parallelism));
                changes.put("maxConcurrentChunkLoads", Integer.toString(loads));
                changes.put("maxConcurrentTasksPerDevice", Integer.toString(openClTasks));
                changes.put("useSmallerBatches", Boolean.toString(smallBatches));
                changes.put("lowPriorityQueues", Boolean.toString(lowPriority));
                changes.put("doExplicitFlushes", Boolean.toString(explicitFlushes));
                changes.put("enableNvidiaFastCompilation", Boolean.toString(nvidiaFastCompilation));
            }
            changes.put("chunkDataCacheSoftLimit", Integer.toString(cacheSoftLimit));
            changes.put("chunkDataCacheLimit", Integer.toString(cacheLimit));
            files.updateAssignments(c2me, changes, true);
        }
        // 仅旧版河流内置独立内核，部分显卡驱动在该路径上会挂起。
        Path streams = configDir.resolve("plaincraft-streams-prewarm.properties");
        if (Files.isRegularFile(streams) && loader.isModLoaded("streamsreflowing")
                && loader.getModContainer("streamsreflowing")
                        .flatMap(mod -> mod.findPath("streamsreflowing/opencl/StreamsExactHeightKernel.cl"))
                        .isPresent()) {
            files.updateAssignments(streams, Map.of("gpuTerrainSampling", "false"), false);
        }
        Path fastNoise = configDir.resolve("zfastnoise.mixin.properties");
        if (fastNoiseLoaded && Files.isRegularFile(fastNoise)) {
            files.updateAssignments(fastNoise, Map.of("mixin.perf.biome", "false", "mixin.perf.noise", "false"), false);
        }
        if (tuneChunky && Files.isRegularFile(chunkyPath)) {
            Map<String, String> chunky = new LinkedHashMap<>();
            chunky.put("profile", performancePlan.autoGenerationMode);
            chunky.put("openclBaseBiomeMode", "hybrid-v1");
            // 与基准调优一致，沿用 0.1.27 起的保守开局策略。
            chunky.put("startupAggressive", "false");
            chunky.put("startupDelaySeconds", Integer.toString(startupDelay));
            chunky.put("startupReadinessEnabled", "true");
            chunky.put("startupReadinessCheckMillis", "1000");
            chunky.put("startupReadinessLogSeconds", "5");
            chunky.put("startupReadinessMaxExtraSeconds", "30");
            chunky.put("startupReadinessStableChecks", "3");
            chunky.put("startupReadinessMaxTickMillis", "30");
            chunky.put("startupReadinessMaxHeapPercent", "75");
            chunky.put("startupReadinessMaxVoxyPressurePercent", "5");
            chunky.put("radiusChunks", Integer.toString(radius));
            chunky.put("startupRadiusChunks", Integer.toString(radius));
            chunky.put("pattern", "region");
            // 已有区块是否补齐由 Chunky 管理。仅首建缺项时沿用原来的重建模式默认值。
            if (!properties.containsKey("forceLoadExistingChunks")) {
                chunky.put("forceLoadExistingChunks", Boolean.toString(voxyRebuild));
            }
            chunky.put("startupWorkingCount", Integer.toString(startupWorkingCount));
            chunky.put("steadyWorkingCount", Integer.toString(steadyWorkingCount));
            chunky.put("teleportWorkingCount", Integer.toString(teleportWorkingCount));
            chunky.put("chunkyHardMaxWorkingCount", Integer.toString(chunkyMaximum));
            chunky.put("chunkyHugeTreeMaxWorkingCount", Integer.toString(treeMaximum));
            chunky.put("chunkyHighWindowFallbackWorkingCount", Integer.toString(windowMaximum));
            chunky.put("chunkyHighWindowVoxyPressurePercent", Integer.toString(highWindowPressure));
            chunky.put("adaptiveChunkyEnabled", "true");
            chunky.put("adaptiveChunkyMinWorkingCount", Integer.toString(Math.min(performancePlan.chunkyMinimum, chunkyMaximum)));
            chunky.put("adaptiveChunkyStartupInitialWorkingCount", Integer.toString(Math.min(chunkyMaximum, Math.max(0, performancePlan.chunkyMinimum))));
            chunky.put("adaptiveChunkyStartupRampMillis", "750");
            chunky.put("adaptiveChunkyMinimumTargetFps", Integer.toString(performancePlan.targetFps));
            chunky.put("adaptiveChunkyPreserveFpsPercent", Integer.toString(performancePlan.preserveFpsPercent));
            chunky.put("adaptiveChunkyTargetTickMillis", Integer.toString(performancePlan.targetTickMillis));
            chunky.put("adaptiveChunkyCriticalTickMillis", Integer.toString(performancePlan.criticalTickMillis));
            chunky.put("adaptiveChunkyFullSpeedWhenUnfocused", "true");
            // Chunky 默认会根据可用设备调整队列，保留用户自己的 adaptiveOpenclEnabled。
            chunky.put("adaptiveOpenclInitialTasks", Integer.toString(Math.min(performancePlan.openClInitial, chunkyOpenClTasks)));
            chunky.put("adaptiveOpenclMaxTasks", Integer.toString(chunkyOpenClTasks));
            chunky.put("voxyBackpressureEnabled", "true");
            chunky.put("voxyBackpressureHighSections", Integer.toString(performancePlan.voxyBackpressureHigh));
            chunky.put("voxyBackpressureResumeSections", Integer.toString(performancePlan.voxyBackpressureResume));
            chunky.put("voxySaveBackpressureEnabled", "true");
            chunky.put("voxySaveBackpressureHighSections", Integer.toString(performancePlan.voxyBackpressureHigh));
            chunky.put("voxySaveBackpressureResumeSections", Integer.toString(performancePlan.voxyBackpressureResume));
            chunky.put("voxyFinalDrainEnabled", "true");
            chunky.put("voxyMinimumDedicatedThreads", Integer.toString(voxyThreads));
            chunky.put("voxyIngestParallelism", Integer.toString(performancePlan.voxyIngestParallelism));
            chunky.put("voxyIngestServiceWeight", Integer.toString(performancePlan.voxyIngestServiceWeight));
            chunky.put("voxySaveServiceWeight", Integer.toString(performancePlan.voxySaveServiceWeight));
            chunky.put("voxySectionCreditLimit", Integer.toString(performancePlan.voxyBackpressureHigh));
            chunky.put("voxyEstimatedSectionsPerChunk", Integer.toString(Math.max(16, (worldHeight + 15) / 16)));
            chunky.put("voxyBacklogTrendLookaheadMillis", "2000");
            chunky.put("voxySecondaryCacheSections", Integer.toString(performancePlan.voxyCacheSections));
            chunky.put("backgroundPauseVoxyRendering", "true");
            chunky.put("voxyDynamicThreadsEnabled", "true");
            chunky.put("voxyIdleThreads", Integer.toString(Math.max(0, voxyThreads - 1)));
            chunky.put("voxyActiveThreads", Integer.toString(voxyThreads));
            chunky.put("voxyBackgroundThreads", Integer.toString(Math.max(0, Math.min(8, voxyThreads + 1))));
            chunky.put("voxyMaximumDynamicThreads", Integer.toString(Math.max(0, Math.min(8, voxyThreads + 2))));
            chunky.put("voxyDynamicThreadUpdateMillis", "2000");
            chunky.put("voxyDynamicThreadMinimumDwellMillis", "10000");
            chunky.put("voxyDynamicThreadStableMillis", "4000");
            chunky.put("chunkyTurboModeEnabled", "true");
            chunky.put("chunkyTurboTargetFps", "15");
            chunky.put("chunkyTurboPauseHugeTreeLiving", "true");
            chunky.put("performanceManualOverridesEnabled", Boolean.toString(manualEnabled));
            chunky.put("performanceC2meParallelismMode", manualParallelism ? "manual" : "auto");
            chunky.put("performanceWorldHeight", Integer.toString(worldHeight));
            chunky.put("performanceVoxyRebuildMode", Boolean.toString(voxyRebuild));
            chunky.put("performanceC2meParallelism", Integer.toString(chunkyParallelism));
            chunky.put("performanceOpenclMaxTasks", Integer.toString(chunkyOpenClTasks));
            chunky.put("performanceChunkyHardMaxWorkingCount", Integer.toString(chunkyMaximum));
            chunky.put("performanceChunkyHugeTreeMaxWorkingCount", Integer.toString(treeMaximum));
            chunky.put("performanceChunkyHighWindowFallbackWorkingCount", Integer.toString(windowMaximum));
            chunky.put("performanceChunkyHighWindowVoxyPressurePercent", Integer.toString(highWindowPressure));
            chunky.put("performanceVoxyServiceThreads", Integer.toString(voxyThreads));
            chunky.put("performanceOpenclUseSmallerBatches", Boolean.toString(chunkySmallBatches));
            chunky.put("performanceOpenclExplicitFlushes", Boolean.toString(explicitFlushes));
            chunky.put("performanceOpenclNvidiaFastCompilation", Boolean.toString(nvidiaFastCompilation));
            chunky.put("detectedCpuScore", Integer.toString(hardware.cpuScore()));
            chunky.put("detectedGpuScore", Integer.toString(hardware.gpuScore()));
            chunky.put("detectedMemoryScore", Integer.toString(hardware.memoryScore()));
            chunky.put("detectedTotalScore", Integer.toString(hardware.adjustedTotalScore(worldHeight)));
            chunky.put("detectedHardwareTier", hardware.scoreTier(worldHeight));
            files.updateAssignments(chunkyPath, chunky, false);
        }
        Path voxy = configDir.resolve("voxy-config.json");
        if (Files.isRegularFile(voxy)) {
            JsonObject config = ConfigFiles.readJson(voxy);
            // Chunky 的动态调度预算单独计算，Voxy 菜单遵循两阶段一致的启动默认值。
            int serviceThreads = overrideInt(overrides, "voxyServiceThreads",
                    manualPerformance ? performancePlan.voxyThreads : PlainCraftAutoTune.DEFAULT_VOXY_SERVICE_THREADS, 1, 32);
            PlainCraftAutoTune.configureVoxyThreads(config, serviceThreads);
            files.writeJson(voxy, config);
        }
        Path sodium = configDir.resolve("sodium-options.json");
        if (Files.isRegularFile(sodium)) {
            JsonObject config = ConfigFiles.readJson(sodium);
            JsonObject advanced = asObject(config.get("advanced"));
            advanced.addProperty("cpu_render_ahead_limit", sodiumRenderAhead);
            config.add("advanced", advanced);
            files.writeJson(sodium, config);
        }
        Path voxyWorldgen = configDir.resolve("voxyworldgenv2.json");
        if (Files.isRegularFile(voxyWorldgen)) {
            JsonObject config = ConfigFiles.readJson(voxyWorldgen);
            config.addProperty("maxQueueSize", overrideInt(overrides, "voxyMaxQueueSize", performancePlan.voxyWorldGenQueue, 500, 50000));
            config.addProperty("maxActiveTasks", overrideInt(overrides, "voxyMaxActiveTasks", performancePlan.voxyWorldGenTasks, 1, 32));
            files.writeJson(voxyWorldgen, config);
        }
        if (Files.isRegularFile(settingsPath)) {
            JsonObject diagnostics = ConfigFiles.readJson(settingsPath);
            diagnostics.addProperty("lastChunkyPregenerationMode", chunkyLoaded ? performancePlan.effectivePregenerationMode : "not-loaded");
            if (tuneChunky) {
                diagnostics.addProperty("lastOpenCLBaseBiomeMode", "hybrid-v1");
                diagnostics.addProperty("lastChunkyMaxWorkingCount", chunkyMaximum);
                diagnostics.addProperty("lastChunkyC2meParallelism", chunkyParallelism);
                diagnostics.addProperty("lastChunkyOpenclTasksPerDevice", chunkyOpenClTasks);
                diagnostics.addProperty("lastChunkyUseSmallerBatches", chunkySmallBatches);
                diagnostics.addProperty("lastChunkyAutoGenMode", performancePlan.autoGenerationMode);
                diagnostics.addProperty("lastChunkyAutoGenStartupWorkingCount", startupWorkingCount);
                diagnostics.addProperty("lastChunkyAutoGenSteadyWorkingCount", steadyWorkingCount);
                diagnostics.addProperty("lastChunkyAutoGenStartupRadiusChunks", radius);
            }
            diagnostics.addProperty("lastFastBlockCopyLoaded", fastNoiseLoaded);
            new ConfigFiles(configDir, false).writeJson(settingsPath, diagnostics);
        }
        System.out.println("[PlainCraft AutoTune] Adaptive generation profile applied: requested=" + requestedMode + ", effective=" + performancePlan.effectivePregenerationMode + ", autoGen=" + performancePlan.autoGenerationMode + ", CPU=" + hardware.physicalCores + "C/" + hardware.logicalProcessors + "T, heap=" + hardware.maxHeapMb + "MiB, VRAM=" + hardware.usableVramMb + "MiB, height=" + worldHeight + ", score=" + hardware.cpuScore() + "+" + hardware.gpuScore() + "+" + hardware.memoryScore() + "=" + hardware.adjustedTotalScore(worldHeight) + "(" + hardware.scoreTier(worldHeight) + "), advancedOverrides=" + useOverrides + ", C2ME=" + parallelism + "/" + chunkyParallelism + ", C2MECache=" + cacheSoftLimit + "/" + cacheLimit + ", OpenCL=" + openClTasks + "/" + chunkyOpenClTasks + ", OpenCLBaseBiome=hybrid-v1, FastBlockCopy=" + fastNoiseLoaded + ", SodiumRenderAhead=" + sodiumRenderAhead + ", StartupRadius=" + radius + ", Chunky=" + chunkyMaximum + ", Voxy=" + voxyThreads + ", ZGC=" + ZgcMemoryGovernor.summary() + ".");
        return tuneChunky;
    }

    private static void reloadStreamingSettings() {
        if (FabricLoader.getInstance().isModLoaded("roadweaver_api")) {
            ChunkyRuntimeApi.reloadSettings();
        }
    }

    private static String normalizeAutoGenerationMode(String string) {
        return "auto";
    }

    private static Properties loadProperties(Path path) throws IOException {
        Properties properties = new Properties();
        if (Files.notExists(path)) return properties;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }

    private static String readJsonString(String string, String string2, String string3) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(string2) + "\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"").matcher(string);
        return matcher.find() ? matcher.group(1) : string3;
    }

    private static int readJsonInt(String string, String string2, int n) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(string2) + "\\\"\\s*:\\s*(-?\\d+)").matcher(string);
        if (!matcher.find()) {
            return n;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        }
        catch (NumberFormatException numberFormatException) {
            return n;
        }
    }

    private static boolean readJsonBoolean(String string, String string2, boolean bl) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(string2) + "\\\"\\s*:\\s*(true|false)", 2).matcher(string);
        return matcher.find() ? Boolean.parseBoolean(matcher.group(1)) : bl;
    }

    private static List<String> readJsonObjectArray(String string, String string2) {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (string == null || string.isEmpty()) {
            return arrayList;
        }
        int n = string.indexOf("\"" + string2 + "\"");
        if (n < 0) {
            return arrayList;
        }
        int n2 = string.indexOf(91, n);
        if (n2 < 0) {
            return arrayList;
        }
        boolean bl = false;
        boolean bl2 = false;
        int n3 = 0;
        int n4 = -1;
        for (int i = n2 + 1; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (bl) {
                if (bl2) {
                    bl2 = false;
                    continue;
                }
                if (c == '\\') {
                    bl2 = true;
                    continue;
                }
                if (c != '\"') continue;
                bl = false;
                continue;
            }
            if (c == '\"') {
                bl = true;
                continue;
            }
            if (c == '{') {
                if (n3++ != 0) continue;
                n4 = i;
                continue;
            }
            if (c == '}') {
                if (n3 <= 0 || --n3 != 0 || n4 < 0) continue;
                arrayList.add(string.substring(n4, i + 1));
                n4 = -1;
                continue;
            }
            if (c == ']' && n3 == 0) break;
        }
        return arrayList;
    }

    private static boolean readBoolean(Properties properties, String string, boolean bl) {
        String string2 = properties.getProperty(string);
        return string2 == null ? bl : Boolean.parseBoolean(string2.trim());
    }

    private static int readInt(Properties properties, String string, int n, int n2, int n3) {
        String string2 = properties.getProperty(string);
        if (string2 == null) {
            return n;
        }
        try {
            return PlainCraftAutoTuneSafetyGuard.clamp(Integer.parseInt(string2.trim()), n2, n3);
        }
        catch (NumberFormatException numberFormatException) {
            return n;
        }
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static int dynamicC2meParallelism(Hardware hardware) {
        int n = Math.max(1, hardware.logicalProcessors);
        int n2 = n <= 4 ? 1 : Math.max(2, n / 6);
        int n3 = Math.max(1, n - n2);
        int n4 = hardware.maxHeapMb < 4096 ? Math.max(2, n / 2) : (hardware.maxHeapMb < 8192 ? Math.max(3, n * 3 / 4) : n);
        return Math.max(1, Math.min(n3, n4));
    }

    private static int dynamicChunkyMaximum(Hardware hardware, int n, int n2) {
        int n3 = Math.max(1, n);
        int n4 = Math.max(1, n2);
        int n5 = Math.max(n3 * 2, n3 + n4 * 2);
        int n6 = Math.max(8, hardware.maxHeapMb / 256);
        int n7 = Math.max(8, hardware.totalMemoryMb / 512);
        return Math.max(8, Math.min(n5, Math.min(n6, n7)));
    }

    private static int scaled(int n, int n2, int n3) {
        return Math.max(1, n * n2 / n3);
    }

    private static int heightScaledChunkDataCacheSoftLimit(int n) {
        int n2 = Math.max(384, n);
        int n3 = (int)Math.round(3145728.0 / (double)n2);
        int n4 = (Math.max(1, n3) + 128) / 256 * 256;
        return PlainCraftAutoTuneSafetyGuard.clamp(n4, 512, 8192);
    }

    private static final class Hardware {
        final int physicalCores;
        final int logicalProcessors;
        final int maxHeapMb;
        final int totalMemoryMb;
        final int modCount;
        final int maxClockMhz;
        final int gpuTier;
        final String cpuName;
        final String gpuName;
        final int usableVramMb;
        final boolean integratedGpu;
        final boolean laptopLikely;
        final boolean openClLoaded;

        Hardware(int n, int n2, int n3, int n4, int n5, int n6, int n7, String string, String string2, int n8, boolean bl, boolean bl2, boolean bl3) {
            this.physicalCores = n;
            this.logicalProcessors = n2;
            this.maxHeapMb = n3;
            this.totalMemoryMb = n4;
            this.modCount = n5;
            this.maxClockMhz = n6;
            this.gpuTier = n7;
            this.cpuName = string;
            this.gpuName = string2;
            this.usableVramMb = n8;
            this.integratedGpu = bl;
            this.laptopLikely = bl2;
            this.openClLoaded = bl3;
        }

        static Hardware detect(String string) {
            int n = Math.max(1, PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "logicalProcessors", Runtime.getRuntime().availableProcessors()));
            int n2 = Math.max(1, PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "physicalCores", Math.max(1, n / 2)));
            int n3 = (int)Math.min(Integer.MAX_VALUE, Runtime.getRuntime().maxMemory() / 1024L / 1024L);
            int n4 = Math.max(n3, PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "maxHeapMb", n3));
            int n5 = PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "totalPhysicalMemoryMb", n4);
            int n6 = PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "modCount", 0);
            int n7 = PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "maxClockMhz", 0);
            String string2 = PlainCraftAutoTuneSafetyGuard.readJsonString(string, "cpuName", "unknown");
            boolean bl = PlainCraftAutoTuneSafetyGuard.readJsonBoolean(string, "laptopLikely", false);
            GpuSelection gpuSelection = Hardware.selectDiscreteGpu(string, bl);
            boolean bl2 = PlainCraftAutoTuneSafetyGuard.readJsonBoolean(string, "c2meOpenclLoaded", false)
                    && !"cpu".equals(PlainCraftAutoTuneSafetyGuard.readJsonString(string, "c2meOpenclPolicy", "auto"));
            System.out.println("[PlainCraft AutoTune] Discrete GPU selection: selected=" + gpuSelection.name + ", VRAM=" + gpuSelection.usableVramMb + "MiB, tier=" + gpuSelection.tier + ", adapters=" + gpuSelection.adapterCount + ", ignored=" + gpuSelection.ignoredCount + ".");
            return new Hardware(n2, n, n4, n5, n6, n7, gpuSelection.tier, string2, gpuSelection.name, gpuSelection.usableVramMb, gpuSelection.noDiscreteGpu, bl, bl2);
        }

        private static GpuSelection selectDiscreteGpu(String string, boolean bl) {
            List<String> list = PlainCraftAutoTuneSafetyGuard.readJsonObjectArray(string, "gpus");
            GpuAdapter gpuAdapter = null;
            int n = 0;
            for (String string2 : list) {
                GpuAdapter gpuAdapter2 = GpuAdapter.parse(string2, bl);
                if (!gpuAdapter2.discrete) {
                    ++n;
                    continue;
                }
                if (gpuAdapter != null && gpuAdapter2.selectionScore <= gpuAdapter.selectionScore) continue;
                gpuAdapter = gpuAdapter2;
            }
            if (gpuAdapter == null) {
                return new GpuSelection("no-discrete-gpu", -1, 0, true, list.size(), n);
            }
            return new GpuSelection(gpuAdapter.name, gpuAdapter.usableVramMb, gpuAdapter.tier, false, list.size(), n);
        }

        private static boolean isVirtualAdapter(String string, String string2, String string3) {
            String string4 = string3.replace("\\\\", "\\");
            String string5 = (string + " " + string2 + " " + string4).toLowerCase(Locale.ROOT);
            return string5.contains("gameviewer") || string5.contains("virtual display") || string5.contains("remote display") || string5.contains("remote desktop") || string5.contains("indirect display") || string5.contains("dummy display") || string5.contains("microsoft basic display") || string5.contains("parsec") || string5.contains("sunshine") || string5.contains("miracast") || string4.toUpperCase(Locale.ROOT).startsWith("ROOT\\DISPLAY");
        }

        int cpuScore() {
            int n = Math.min(70, this.physicalCores * 6 + Math.max(0, this.logicalProcessors - this.physicalCores) * 2);
            n += PlainCraftAutoTuneSafetyGuard.clamp((this.maxClockMhz - 2000) / 100, 0, 20);
            String string = this.cpuName.toLowerCase(Locale.ROOT);
            if (string.contains("ryzen") && (string.contains("5000") || string.contains("7000") || string.contains("9000"))) {
                n += 5;
            } else if (string.contains("core ultra") || string.matches(".*i[579]-1[2345].*")) {
                n += 5;
            }
            if (this.laptopLikely) {
                n = PlainCraftAutoTuneSafetyGuard.scaled(n, 9, 10);
            }
            return PlainCraftAutoTuneSafetyGuard.clamp(n, 0, 100);
        }

        int gpuScore() {
            int n = PlainCraftAutoTuneSafetyGuard.clamp(this.gpuTier, 0, 4) * 18;
            if (this.usableVramMb > 0) {
                n += Math.min(40, this.usableVramMb / 1024 * 4);
            }
            if (!this.openClLoaded) {
                n -= 20;
            }
            if (this.integratedGpu) {
                n -= 25;
            }
            if (this.laptopLikely) {
                n = PlainCraftAutoTuneSafetyGuard.scaled(n, 9, 10);
            }
            return PlainCraftAutoTuneSafetyGuard.clamp(n, 0, 100);
        }

        int memoryScore() {
            int n = this.totalMemoryMb > 0 ? Math.min(70, this.totalMemoryMb / 1024 * 2) : 0;
            int n2 = this.maxHeapMb > 0 ? Math.min(30, this.maxHeapMb / 1024 * 2) : 0;
            return PlainCraftAutoTuneSafetyGuard.clamp(n + n2, 0, 100);
        }

        int adjustedTotalScore(int n) {
            int n2 = this.cpuScore() + this.gpuScore() + this.memoryScore();
            if (this.laptopLikely) {
                n2 -= 15;
            }
            if (this.modCount >= 700) {
                n2 -= 12;
            } else if (this.modCount >= 500) {
                n2 -= 8;
            } else if (this.modCount >= 300) {
                n2 -= 4;
            }
            if (n > 2048) {
                n2 -= 12;
            } else if (n > 1024) {
                n2 -= 6;
            }
            return PlainCraftAutoTuneSafetyGuard.clamp(n2, 0, 300);
        }

        String scoreTier(int n) {
            int n2 = this.adjustedTotalScore(n);
            if (n2 < 110) {
                return "legacy";
            }
            if (n2 < 155) {
                return "low";
            }
            if (n2 < 200) {
                return "balanced";
            }
            if (n2 < 230) {
                return "fast";
            }
            if (n2 < 260) {
                return "high";
            }
            return "extreme";
        }

        private static int inferVramMinimum(String string, boolean bl) {
            String string2 = string.toLowerCase(Locale.ROOT);
            if (string2.contains("5090")) {
                return bl ? 24576 : 32768;
            }
            if (string2.contains("5080")) {
                return 16384;
            }
            if (string2.contains("5070 ti")) {
                return bl ? 12288 : 16384;
            }
            if (string2.contains("5070")) {
                return bl ? 8192 : 12288;
            }
            if (string2.contains("5060") || string2.contains("5050")) {
                return 8192;
            }
            if (string2.contains("4090")) {
                return bl ? 16384 : 24576;
            }
            if (string2.contains("3090")) {
                return 24576;
            }
            if (string2.contains("4080")) {
                return bl ? 12288 : 16384;
            }
            if (string2.contains("4070 ti super")) {
                return 16384;
            }
            if (string2.contains("4070")) {
                return bl ? 8192 : 12288;
            }
            if (string2.contains("3080 ti") || string2.contains("3060 12")) {
                return 12288;
            }
            if (string2.contains("4060") || string2.contains("3070") || string2.contains("3060") || string2.contains("2080")) {
                return 8192;
            }
            return -1;
        }

        private record GpuSelection(String name, int usableVramMb, int tier, boolean noDiscreteGpu, int adapterCount, int ignoredCount) {
        }

        private record GpuAdapter(String name, int usableVramMb, int tier, boolean discrete, long selectionScore) {
            static GpuAdapter parse(String string, boolean bl) {
                String string2 = PlainCraftAutoTuneSafetyGuard.readJsonString(string, "name", "unknown");
                String string3 = PlainCraftAutoTuneSafetyGuard.readJsonString(string, "videoProcessor", "");
                String string4 = PlainCraftAutoTuneSafetyGuard.readJsonString(string, "pnpDeviceId", "");
                int n = PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "tier", 0);
                int n2 = PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "vramMb", -1);
                int n3 = Math.max(n2, Hardware.inferVramMinimum(string2, bl));
                boolean bl2 = PlainCraftAutoTuneSafetyGuard.readJsonBoolean(string, "integrated", false);
                String string5 = string2.toLowerCase(Locale.ROOT);
                String string6 = string4.replace("\\\\", "\\").toUpperCase(Locale.ROOT);
                boolean bl3 = string5.contains("nvidia") || string5.contains("geforce") || string5.contains("quadro") || string5.contains("radeon rx") || string5.contains("radeon pro") || string5.contains("intel arc");
                boolean bl4 = string6.startsWith("PCI\\");
                boolean bl5 = Hardware.isVirtualAdapter(string2, string3, string4);
                boolean bl6 = !bl2 && !bl5 && (n > 0 || n3 >= 1024 && (bl4 || bl3));
                long l = (long)PlainCraftAutoTuneSafetyGuard.clamp(n, 0, 4) * 1000000L + (long)Math.max(0, n3) * 100L + (bl3 ? 10L : 0L);
                return new GpuAdapter(string2, n3, n, bl6, l);
            }
        }
    }

    private static final class PerformancePlan {
        final String effectivePregenerationMode;
        final String autoGenerationMode;
        final int c2meParallelism;
        final int openClInitial;
        final int openClMaximum;
        final int chunkyMinimum;
        final int chunkyMaximum;
        final int startupWorkingCount;
        final int steadyWorkingCount;
        final int teleportWorkingCount;
        final int voxyThreads;
        final int voxyIngestParallelism;
        final int voxyIngestServiceWeight;
        final int voxySaveServiceWeight;
        final int voxyBackpressureHigh;
        final int voxyBackpressureResume;
        final int voxyCacheSections;
        final int voxyWorldGenQueue;
        final int voxyWorldGenTasks;
        final int targetFps;
        final int preserveFpsPercent;
        final int targetTickMillis;
        final int criticalTickMillis;

        PerformancePlan(String string, String string2, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, int n12, int n13, int n14, int n15, int n16, int n17, int n18, int n19, int n20, int n21) {
            this.effectivePregenerationMode = string;
            this.autoGenerationMode = string2;
            this.c2meParallelism = n;
            this.openClInitial = n2;
            this.openClMaximum = n3;
            this.chunkyMinimum = n4;
            this.chunkyMaximum = n5;
            this.startupWorkingCount = n6;
            this.steadyWorkingCount = n7;
            this.teleportWorkingCount = n8;
            this.voxyThreads = n9;
            this.voxyIngestParallelism = n10;
            this.voxyIngestServiceWeight = n11;
            this.voxySaveServiceWeight = n12;
            this.voxyBackpressureHigh = n13;
            this.voxyBackpressureResume = n14;
            this.voxyCacheSections = n15;
            this.voxyWorldGenQueue = n16;
            this.voxyWorldGenTasks = n17;
            this.targetFps = n18;
            this.preserveFpsPercent = n19;
            this.targetTickMillis = n20;
            this.criticalTickMillis = n21;
        }

        static PerformancePlan select(String string, String string2, String string3, Hardware hardware, int n) {
            int n2;
            int n3;
            string3 = PlainCraftAutoTuneSafetyGuard.normalizeAutoGenerationMode(string3);
            String string4 = PerformancePlan.resolvePregenerationMode(string, string2, hardware, n);
            int n4 = PlainCraftAutoTuneSafetyGuard.dynamicC2meParallelism(hardware);
            int n5 = PerformancePlan.openClMaximum(string4, hardware);
            int n6 = Math.min(n5, switch (string4) {
                case "max" -> 14;
                case "fast" -> 10;
                default -> 4;
            });
            int n7 = PlainCraftAutoTuneSafetyGuard.dynamicChunkyMaximum(hardware, n4, n5);
            if (string4.equals("safe")) {
                if (n > 1024) {
                    n7 = PlainCraftAutoTuneSafetyGuard.scaled(n7, 9, 10);
                }
                if (n > 2048) {
                    n7 = PlainCraftAutoTuneSafetyGuard.scaled(n7, 9, 10);
                }
            }
            n7 = Math.max(4, n7);
            int n8 = PlainCraftAutoTuneSafetyGuard.clamp(hardware.logicalProcessors <= 8 ? 2 : 4, 2, n7);
            int n9 = switch (string4) {
                case "max" -> 6;
                case "fast" -> 5;
                default -> 3;
            };
            n9 = PlainCraftAutoTuneSafetyGuard.clamp(Math.min(n9, Math.max(1, hardware.physicalCores - 2)), 1, 8);
            int n10 = n3 = string4.equals("safe") ? 1 : 2;
            n2 = string4.equals("fast") ? 2000 : 2500;
            int n11 = string4.equals("max") ? 1600 : n2;
            int n12 = string4.equals("max") ? 400 : (string4.equals("fast") ? 250 : 200);
            int n13 = switch (string4) {
                case "max" -> 3072;
                case "fast" -> 2048;
                default -> 1024;
            };
            int n14 = switch (string4) {
                case "max" -> 1024;
                case "fast" -> 768;
                default -> 384;
            };
            int n15 = n13;
            int n16 = switch (string4) {
                case "max" -> 3500;
                case "fast" -> 3000;
                default -> 2500;
            };
            int n17 = string4.equals("max") ? 3 : 2;
            int n18 = n8;
            int n19 = n7;
            int n20 = 60;
            int n21 = 80;
            int n22 = 40;
            int n23 = 50;
            int n24 = Math.min(n19, Math.max(n8, 12));
            return new PerformancePlan(string4, string3, n4, n6, n5, n8, n7, n18, n19, n24, n9, n3, n2, n12, n13, n14, n15, n16, n17, n20, n21, n22, n23);
        }

        PerformancePlan withOverrides(int n, int n2, int n3, int n4) {
            int n5 = Math.min(this.startupWorkingCount, n3);
            int n6 = Math.min(this.steadyWorkingCount, n3);
            int n7 = Math.min(this.teleportWorkingCount, n3);
            return new PerformancePlan(this.effectivePregenerationMode, this.autoGenerationMode, n, Math.min(this.openClInitial, n2), n2, Math.min(this.chunkyMinimum, n3), n3, n5, n6, n7, n4, this.voxyIngestParallelism, this.voxyIngestServiceWeight, this.voxySaveServiceWeight, this.voxyBackpressureHigh, this.voxyBackpressureResume, this.voxyCacheSections, this.voxyWorldGenQueue, this.voxyWorldGenTasks, this.targetFps, this.preserveFpsPercent, this.targetTickMillis, this.criticalTickMillis);
        }

        private static String resolvePregenerationMode(String string, String string2, Hardware hardware, int n) {
            String string3;
            String string4;
            String string5 = string4 = string2 == null ? "auto" : string2.trim().toLowerCase(Locale.ROOT);
            if (string4.equals("off") || string4.equals("safe") || string4.equals("fast") || string4.equals("max")) {
                return string4;
            }
            String string6 = string3 = string == null ? "auto" : string.trim().toLowerCase(Locale.ROOT);
            if (string3.equals("extreme")) {
                return "max";
            }
            if (string3.equals("high")) {
                return "fast";
            }
            if (string3.equals("legacy") || string3.equals("low")) {
                return "safe";
            }
            String string7 = hardware.scoreTier(n);
            if (string7.equals("extreme")) {
                return "max";
            }
            if (string7.equals("high") || string7.equals("fast")) {
                return "fast";
            }
            return "safe";
        }

        private static int openClMaximum(String string, Hardware hardware) {
            int n = hardware.usableVramMb >= 24576 ? 32 : (hardware.usableVramMb >= 16384 ? 24 : (hardware.usableVramMb >= 12000 ? 20 : (hardware.usableVramMb >= 8000 ? 16 : (hardware.usableVramMb >= 6000 ? 12 : (hardware.usableVramMb >= 4000 ? 8 : 4)))));
            if (hardware.integratedGpu) {
                n = Math.min(n, string.equals("safe") ? 4 : 6);
            }
            return PlainCraftAutoTuneSafetyGuard.clamp(n, 1, 32);
        }
    }
}
