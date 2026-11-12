/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
 */
package local.plaincraftautotune;

import net.shiroha233.roadweaver.api.incoming.ChunkyRuntimeApi;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import local.plaincraftautotune.ZgcMemoryGovernor;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class PlainCraftAutoTuneSafetyGuard
implements PreLaunchEntrypoint {
    public void onPreLaunch() {
        int n;
        boolean bl;
        int n2;
        int n3;
        Path path = FabricLoader.getInstance().getConfigDir();
        ZgcMemoryGovernor.initialize(path);
        Path path2 = path.resolve("plaincraft-chunky-autogen.properties");
        Path path3 = path.resolve("plaincraft-autotune.json");
        Properties properties = PlainCraftAutoTuneSafetyGuard.loadProperties(path2);
        if (!PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceSafetyGuardEnabled", true)) {
            System.out.println("[PlainCraft AutoTune] Performance safety guard disabled by configuration.");
            return;
        }
        String string = PlainCraftAutoTuneSafetyGuard.readText(path3);
        Hardware hardware = Hardware.detect(string);
        String string2 = PlainCraftAutoTuneSafetyGuard.readJsonString(string, "mode", "auto");
        String string3 = PlainCraftAutoTuneSafetyGuard.readJsonString(string, "chunkyPregenerationMode", "auto");
        String string4 = PlainCraftAutoTuneSafetyGuard.normalizeAutoGenerationMode(PlainCraftAutoTuneSafetyGuard.readJsonString(string, "chunkyAutoGenMode", "auto"));
        boolean bl2 = PlainCraftAutoTuneSafetyGuard.readJsonBoolean(string, "advancedOverridesEnabled", false);
        int n4 = PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceWorldHeight", 2176, 384, 8192);
        int n5 = PlainCraftAutoTuneSafetyGuard.heightScaledChunkDataCacheSoftLimit(n4);
        int n6 = n3 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "c2meChunkDataCacheSoftLimit", n5) : n5;
        if (n3 <= 0) {
            n3 = n5;
        }
        int n7 = Math.min(32768, n3 * 4);
        int n8 = n2 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "c2meChunkDataCacheLimit", n7) : n7;
        if (n2 < n3) {
            n2 = n7;
        }
        boolean bl3 = PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceVoxyRebuildMode", false);
        PerformancePlan performancePlan = PerformancePlan.select(string2, string3, string4, hardware, n4);
        boolean bl4 = PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceManualOverridesEnabled", false);
        boolean bl5 = "manual".equalsIgnoreCase(properties.getProperty("performanceC2meParallelismMode", "auto").trim());
        boolean bl6 = bl = bl4 && bl5;
        if (bl) {
            performancePlan = performancePlan.withOverrides(bl5 ? PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceC2meParallelism", performancePlan.c2meParallelism, 1, 128) : performancePlan.c2meParallelism, PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceOpenclMaxTasks", performancePlan.openClMaximum, 1, 32), PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceChunkyHardMaxWorkingCount", performancePlan.chunkyMaximum, 4, 64), PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceVoxyServiceThreads", performancePlan.voxyThreads, 1, 8));
        }
        int n9 = bl2 && bl5 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "c2meParallelism", performancePlan.c2meParallelism) : performancePlan.c2meParallelism;
        int n10 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "openclTasksPerDevice", performancePlan.openClMaximum) : performancePlan.openClMaximum;
        int n11 = bl2 && bl5 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "chunkyC2meParallelism", performancePlan.c2meParallelism) : performancePlan.c2meParallelism;
        int n12 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "chunkyOpenclTasksPerDevice", performancePlan.openClMaximum) : performancePlan.openClMaximum;
        int n13 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "chunkyMaxWorkingCount", performancePlan.chunkyMaximum) : performancePlan.chunkyMaximum;
        int n14 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "voxyServiceThreads", performancePlan.voxyThreads) : performancePlan.voxyThreads;
        int n15 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "chunkyAutoGenStartupWorkingCount", performancePlan.startupWorkingCount) : Math.min(performancePlan.startupWorkingCount, n13);
        int n16 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "chunkyAutoGenSteadyWorkingCount", performancePlan.steadyWorkingCount) : Math.min(performancePlan.steadyWorkingCount, n13);
        int n17 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "chunkyAutoGenStartupDelaySeconds", 90) : 90;
        int n18 = PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "chunkyAutoGenRadiusChunks", 64);
        int n19 = Math.min(performancePlan.teleportWorkingCount, n13);
        int n20 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonInt(string, "sodiumRenderAhead", 5) : 5;
        System.setProperty("chunky.maxWorkingCount", Integer.toString(n13));
        int n21 = Math.min(24, n13);
        int n22 = bl && !bl2 ? PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceChunkyHugeTreeMaxWorkingCount", n21, 0, Math.max(0, n13)) : n21;
        int n23 = Math.min(36, n13);
        int n24 = bl && !bl2 ? PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceChunkyHighWindowFallbackWorkingCount", n23, 0, Math.max(0, n13)) : n23;
        int n25 = n = bl ? PlainCraftAutoTuneSafetyGuard.readInt(properties, "performanceChunkyHighWindowVoxyPressurePercent", 35, 5, 100) : 35;
        boolean bl7 = bl ? PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceOpenclUseSmallerBatches", false) : hardware.integratedGpu || hardware.usableVramMb < 6000;
        boolean bl8 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonBoolean(string, "openclUseSmallerBatches", bl7) : bl7;
        boolean bl9 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonBoolean(string, "chunkyUseSmallerBatches", bl8) : bl7;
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
        boolean bl10 = bl2 ? PlainCraftAutoTuneSafetyGuard.readJsonBoolean(string, "openclLowPriorityQueues", true) : PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceOpenclLowPriorityQueues", true);
        boolean bl11 = bl && PlainCraftAutoTuneSafetyGuard.readBoolean(properties, "performanceOpenclExplicitFlushes", false);
        boolean bl12 = true;
        boolean bl13 = FabricLoader.getInstance().isModLoaded("zfastnoise");
        try {
            LinkedHashMap<String, String> linkedHashMap;
            LinkedHashMap<String, String> linkedHashMap2 = new LinkedHashMap<String, String>();
            linkedHashMap2.put("globalExecutorParallelism", Integer.toString(n9));
            linkedHashMap2.put("maxConcurrentChunkLoads", Integer.toString(bl2 ? n13 : Math.max(8, n13)));
            linkedHashMap2.put("maxConcurrentTasksPerDevice", Integer.toString(n10));
            linkedHashMap2.put("useSmallerBatches", Boolean.toString(bl8));
            linkedHashMap2.put("lowPriorityQueues", Boolean.toString(bl10));
            linkedHashMap2.put("doExplicitFlushes", Boolean.toString(bl11));
            linkedHashMap2.put("enableNvidiaFastCompilation", Boolean.toString(bl12));
            linkedHashMap2.put("chunkDataCacheSoftLimit", Integer.toString(n3));
            linkedHashMap2.put("chunkDataCacheLimit", Integer.toString(n2));
            PlainCraftAutoTuneSafetyGuard.updateAssignments(path.resolve("c2me.toml"), linkedHashMap2, true);
            // PlainCraft：强制关闭 Streams 的 GPU 地形采样，OpenCL 只留给 C2ME 与 RoadWeaver。
            //
            // 背景（2026-09-18 真机事故）：共创者机器为 AMD Radeon RX 9070 XT
            // （OpenCL 2.0 / AMD-APP 3679.0，且不支持 cl_khr_device_uuid，
            //  C2ME 日志明确警告 "device matching can be unstable"），
            // 且 Sodium 已报告 [AMD_GAME_OPTIMIZATION_BROKEN]。
            // 该机在 Streams 启动预热的 GPU 采样阶段出现 GPU 挂起
            // （真机日志 gpuWaitMs=275322，即 275 秒），
            // 8 秒后进程以 0xC0000005（访问违例，原生崩溃）退出，
            // 未生成 hs_err_pid（崩溃发生在驱动层，JVM 来不及写错误文件）。
            //
            // 注：Streams 的 GPU 采样等待（StreamsGpuTerrainSampler 里
            // gpuFuture.join()）没有超时，GPU 挂起时会一直等 —— 这是后续
            // 需要单独加固的点，但本次先按既定策略从源头关掉该路径。
            //
            // 本机（主人机器）早已手工把 gpuTerrainSampling 设为 false，
            // 但该配置属于 config 目录、不随 jar 分发，因此共创者拿到的是
            // 源码默认值 true，才会触发上述崩溃。由 autotune 在 preLaunch
            // 强制写入，可覆盖已有安装，确保所有机器一致走 CPU 采样。
            //
            // 若 Streams 未安装，该文件不存在，updateAssignments 会直接返回（其首行
            // 就有 Files.isRegularFile 判断），无副作用。
            linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("gpuTerrainSampling", "false");
            PlainCraftAutoTuneSafetyGuard.updateAssignments(
                    path.resolve("plaincraft-streams-prewarm.properties"), linkedHashMap, false);
            if (bl13) {
                linkedHashMap = new LinkedHashMap<String, String>();
                linkedHashMap.put("mixin.perf.biome", "false");
                linkedHashMap.put("mixin.perf.noise", "false");
                PlainCraftAutoTuneSafetyGuard.updateAssignments(path.resolve("zfastnoise.mixin.properties"), linkedHashMap, false);
            }
            linkedHashMap = new LinkedHashMap();
            linkedHashMap.put("profile", performancePlan.autoGenerationMode);
            linkedHashMap.put("openclBaseBiomeMode", "hybrid-v1");
            // 2026-11-05：这里是 "false"，与部署件 0.1.27 逐字节一致，不要改回 "true"。
            //
            // 反编译出来的源码写的是 "true"，而 0.1.27 部署件的字节码是：
            //   1237: ldc  // String startupAggressive
            //   1240: ldc  // String false
            // 即「源码比部署件旧」—— 关掉 aggressive startup 这个改动（版本名
            // `no-aggressive-startup` 就是它）发生在生成这份反编译源码之后。
            // 本轮源码恢复时若照抄源码的 "true"，就会把那个改动回滚掉（真机实测
            // plaincraft-chunky-autogen.properties 里 startupAggressive 从 false 变回 true）。
            //
            // 注意：PlainCraftAutoTune$Runner.tuneChunkyAutoGen 也写同一个文件、写的是
            // "true"（部署件亦然），但本类在大 map 里后写，所以最终生效的是这里的值。
            linkedHashMap.put("startupAggressive", "false");
            linkedHashMap.put("startupDelaySeconds", Integer.toString(n17));
            linkedHashMap.put("startupReadinessEnabled", "true");
            linkedHashMap.put("startupReadinessCheckMillis", "1000");
            linkedHashMap.put("startupReadinessLogSeconds", "5");
            linkedHashMap.put("startupReadinessMaxExtraSeconds", "30");
            linkedHashMap.put("startupReadinessStableChecks", "3");
            linkedHashMap.put("startupReadinessMaxTickMillis", "30");
            linkedHashMap.put("startupReadinessMaxHeapPercent", "75");
            linkedHashMap.put("startupReadinessMaxVoxyPressurePercent", "5");
            linkedHashMap.put("radiusChunks", Integer.toString(n18));
            linkedHashMap.put("startupRadiusChunks", Integer.toString(n18));
            linkedHashMap.put("pattern", "region");
            linkedHashMap.put("forceLoadExistingChunks", Boolean.toString(bl3));
            linkedHashMap.put("startupWorkingCount", Integer.toString(n15));
            linkedHashMap.put("steadyWorkingCount", Integer.toString(n16));
            linkedHashMap.put("teleportWorkingCount", Integer.toString(n19));
            linkedHashMap.put("chunkyHardMaxWorkingCount", Integer.toString(n13));
            linkedHashMap.put("chunkyHugeTreeMaxWorkingCount", Integer.toString(n22));
            linkedHashMap.put("chunkyHighWindowFallbackWorkingCount", Integer.toString(n24));
            linkedHashMap.put("chunkyHighWindowVoxyPressurePercent", Integer.toString(n));
            linkedHashMap.put("adaptiveChunkyEnabled", "true");
            linkedHashMap.put("adaptiveChunkyMinWorkingCount", Integer.toString(Math.min(performancePlan.chunkyMinimum, n13)));
            linkedHashMap.put("adaptiveChunkyStartupInitialWorkingCount", Integer.toString(Math.min(n13, Math.max(0, performancePlan.chunkyMinimum))));
            linkedHashMap.put("adaptiveChunkyStartupRampMillis", "750");
            linkedHashMap.put("adaptiveChunkyMinimumTargetFps", Integer.toString(performancePlan.targetFps));
            linkedHashMap.put("adaptiveChunkyPreserveFpsPercent", Integer.toString(performancePlan.preserveFpsPercent));
            linkedHashMap.put("adaptiveChunkyTargetTickMillis", Integer.toString(performancePlan.targetTickMillis));
            linkedHashMap.put("adaptiveChunkyCriticalTickMillis", Integer.toString(performancePlan.criticalTickMillis));
            linkedHashMap.put("adaptiveChunkyFullSpeedWhenUnfocused", "true");
            linkedHashMap.put("adaptiveOpenclEnabled", "true");
            linkedHashMap.put("adaptiveOpenclInitialTasks", Integer.toString(Math.min(performancePlan.openClInitial, n12)));
            linkedHashMap.put("adaptiveOpenclMaxTasks", Integer.toString(n12));
            linkedHashMap.put("voxyBackpressureEnabled", "true");
            linkedHashMap.put("voxyBackpressureHighSections", Integer.toString(performancePlan.voxyBackpressureHigh));
            linkedHashMap.put("voxyBackpressureResumeSections", Integer.toString(performancePlan.voxyBackpressureResume));
            linkedHashMap.put("voxySaveBackpressureEnabled", "true");
            linkedHashMap.put("voxySaveBackpressureHighSections", Integer.toString(performancePlan.voxyBackpressureHigh));
            linkedHashMap.put("voxySaveBackpressureResumeSections", Integer.toString(performancePlan.voxyBackpressureResume));
            linkedHashMap.put("voxyFinalDrainEnabled", "true");
            linkedHashMap.put("voxyMinimumDedicatedThreads", Integer.toString(n14));
            linkedHashMap.put("voxyIngestParallelism", Integer.toString(performancePlan.voxyIngestParallelism));
            linkedHashMap.put("voxyIngestServiceWeight", Integer.toString(performancePlan.voxyIngestServiceWeight));
            linkedHashMap.put("voxySaveServiceWeight", Integer.toString(performancePlan.voxySaveServiceWeight));
            linkedHashMap.put("voxySectionCreditLimit", Integer.toString(performancePlan.voxyBackpressureHigh));
            linkedHashMap.put("voxyEstimatedSectionsPerChunk", Integer.toString(Math.max(16, (n4 + 15) / 16)));
            linkedHashMap.put("voxyBacklogTrendLookaheadMillis", "2000");
            linkedHashMap.put("voxySecondaryCacheSections", Integer.toString(performancePlan.voxyCacheSections));
            linkedHashMap.put("backgroundPauseVoxyRendering", "true");
            linkedHashMap.put("voxyDynamicThreadsEnabled", "true");
            linkedHashMap.put("voxyIdleThreads", Integer.toString(Math.max(0, n14 - 1)));
            linkedHashMap.put("voxyActiveThreads", Integer.toString(n14));
            linkedHashMap.put("voxyBackgroundThreads", Integer.toString(Math.max(0, Math.min(8, n14 + 1))));
            linkedHashMap.put("voxyMaximumDynamicThreads", Integer.toString(Math.max(0, Math.min(8, n14 + 2))));
            linkedHashMap.put("voxyDynamicThreadUpdateMillis", "2000");
            linkedHashMap.put("voxyDynamicThreadMinimumDwellMillis", "10000");
            linkedHashMap.put("voxyDynamicThreadStableMillis", "4000");
            linkedHashMap.put("chunkyTurboModeEnabled", "true");
            linkedHashMap.put("chunkyTurboTargetFps", "15");
            linkedHashMap.put("chunkyTurboPauseHugeTreeLiving", "true");
            linkedHashMap.put("performanceManualOverridesEnabled", Boolean.toString(bl4));
            linkedHashMap.put("performanceC2meParallelismMode", bl5 ? "manual" : "auto");
            linkedHashMap.put("performanceWorldHeight", Integer.toString(n4));
            linkedHashMap.put("performanceVoxyRebuildMode", Boolean.toString(bl3));
            linkedHashMap.put("performanceC2meParallelism", Integer.toString(n11));
            linkedHashMap.put("performanceOpenclMaxTasks", Integer.toString(n12));
            linkedHashMap.put("performanceChunkyHardMaxWorkingCount", Integer.toString(n13));
            linkedHashMap.put("performanceChunkyHugeTreeMaxWorkingCount", Integer.toString(n22));
            linkedHashMap.put("performanceChunkyHighWindowFallbackWorkingCount", Integer.toString(n24));
            linkedHashMap.put("performanceChunkyHighWindowVoxyPressurePercent", Integer.toString(n));
            linkedHashMap.put("performanceVoxyServiceThreads", Integer.toString(n14));
            linkedHashMap.put("performanceOpenclUseSmallerBatches", Boolean.toString(bl9));
            linkedHashMap.put("performanceOpenclExplicitFlushes", Boolean.toString(bl11));
            linkedHashMap.put("performanceOpenclNvidiaFastCompilation", Boolean.toString(bl12));
            linkedHashMap.put("detectedCpuScore", Integer.toString(hardware.cpuScore()));
            linkedHashMap.put("detectedGpuScore", Integer.toString(hardware.gpuScore()));
            linkedHashMap.put("detectedMemoryScore", Integer.toString(hardware.memoryScore()));
            linkedHashMap.put("detectedTotalScore", Integer.toString(hardware.adjustedTotalScore(n4)));
            linkedHashMap.put("detectedHardwareTier", hardware.scoreTier(n4));
            PlainCraftAutoTuneSafetyGuard.updateAssignments(path2, linkedHashMap, false);
            LinkedHashMap<String, String> linkedHashMap3 = new LinkedHashMap<String, String>();
            linkedHashMap3.put("service_threads", Integer.toString(n14));
            // PlainCraft 0.1.26：dont_use_sodium_builder_threads 由 false 改为 true。
            //
            // 真机取证（20260919 09:34~09:37，跑图，CPU-GPU 关联采样）：
            //   GPU 在 120 秒内 min=3% / avg=60% / max=99%，>90% 出现 37 次，
            //   同时 Render thread 单次增量达 13453ms/0.4s（= 3363% 单核，33 倍），
            //   即 VSS 批量回吐 → Voxy 解码 → 一次性提交 → GPU 脉冲掉帧。
            //
            // 根因（VoxyClientInstance.updateDedicatedThreads() 反编译实证）：
            //   int target = VoxyConfig.CONFIG.serviceThreads;          // 8
            //   if (!dontUseSodiumBuilderThreads) {
            //       setNumThreads(max(1, target - rsm.getBuilder().getTotalThreadCount()));
            //   }                                                       // ← 减去 Sodium 线程数
            // 而本 mod 同时把 Sodium 的 chunk_builder_threads 设为 16
            //   ⇒ max(1, 8 - 16) = 1，Voxy 实际只拿到 1 个独立线程！
            // 于是 service_threads=8 这个设置完全失效，Voxy 与 Sodium 抢同一批线程，
            // 解码/上传被拖慢，积压后一次性提交造成 GPU 脉冲。
            //
            // 改为 true 后 Voxy 直接 setNumThreads(8)，拿满独立线程池，
            // 与 Sodium 的解码线程解耦。
            linkedHashMap3.put("dont_use_sodium_builder_threads", "true");
            PlainCraftAutoTuneSafetyGuard.updateJsonScalars(path.resolve("voxy-config.json"), linkedHashMap3);
            LinkedHashMap<String, String> linkedHashMap4 = new LinkedHashMap<String, String>();
            linkedHashMap4.put("cpu_render_ahead_limit", Integer.toString(n20));
            PlainCraftAutoTuneSafetyGuard.updateJsonScalars(path.resolve("sodium-options.json"), linkedHashMap4);
            LinkedHashMap<String, String> linkedHashMap5 = new LinkedHashMap<String, String>();
            linkedHashMap5.put("maxQueueSize", Integer.toString(performancePlan.voxyWorldGenQueue));
            linkedHashMap5.put("maxActiveTasks", Integer.toString(performancePlan.voxyWorldGenTasks));
            PlainCraftAutoTuneSafetyGuard.updateJsonScalars(path.resolve("voxyworldgenv2.json"), linkedHashMap5);
            LinkedHashMap<String, String> linkedHashMap6 = new LinkedHashMap<String, String>();
            linkedHashMap6.put("lastOpenCLBaseBiomeMode", PlainCraftAutoTuneSafetyGuard.quote("hybrid-v1"));
            linkedHashMap6.put("lastChunkyPregenerationMode", PlainCraftAutoTuneSafetyGuard.quote(performancePlan.effectivePregenerationMode));
            linkedHashMap6.put("lastChunkyMaxWorkingCount", Integer.toString(n13));
            linkedHashMap6.put("lastChunkyC2meParallelism", Integer.toString(n11));
            linkedHashMap6.put("lastChunkyOpenclTasksPerDevice", Integer.toString(n12));
            linkedHashMap6.put("lastChunkyUseSmallerBatches", Boolean.toString(bl9));
            linkedHashMap6.put("lastChunkyAutoGenMode", PlainCraftAutoTuneSafetyGuard.quote(performancePlan.autoGenerationMode));
            linkedHashMap6.put("lastChunkyAutoGenStartupWorkingCount", Integer.toString(n15));
            linkedHashMap6.put("lastChunkyAutoGenSteadyWorkingCount", Integer.toString(n16));
            linkedHashMap6.put("lastChunkyAutoGenStartupRadiusChunks", Integer.toString(n18));
            if (!bl2) {
                linkedHashMap6.put("sodiumRenderAhead", "5");
            }
            linkedHashMap6.put("lastFastBlockCopyLoaded", Boolean.toString(bl13));
            linkedHashMap6.put("lastFinalProfileRevision", PlainCraftAutoTuneSafetyGuard.quote("final-user-overrides-1"));
            PlainCraftAutoTuneSafetyGuard.updateJsonScalars(path3, linkedHashMap6);
            PlainCraftAutoTuneSafetyGuard.reloadStreamingSettings();
            System.out.println("[PlainCraft AutoTune] Adaptive generation profile applied: requested=" + string3 + ", effective=" + performancePlan.effectivePregenerationMode + ", autoGen=" + performancePlan.autoGenerationMode + ", CPU=" + hardware.physicalCores + "C/" + hardware.logicalProcessors + "T, heap=" + hardware.maxHeapMb + "MiB, VRAM=" + hardware.usableVramMb + "MiB, height=" + n4 + ", score=" + hardware.cpuScore() + "+" + hardware.gpuScore() + "+" + hardware.memoryScore() + "=" + hardware.adjustedTotalScore(n4) + "(" + hardware.scoreTier(n4) + "), advancedOverrides=" + bl2 + ", C2ME=" + n9 + "/" + n11 + ", C2MECache=" + n3 + "/" + n2 + ", OpenCL=" + n10 + "/" + n12 + ", OpenCLBaseBiome=hybrid-v1, FastBlockCopy=" + bl13 + ", SodiumRenderAhead=" + n20 + ", StartupRadius=" + n18 + ", revision=final-user-overrides-1, Chunky=" + n13 + ", Voxy=" + n14 + ", ZGC=" + ZgcMemoryGovernor.summary() + ".");
        }
        catch (IOException iOException) {
            System.err.println("[PlainCraft AutoTune] Adaptive generation guard failed: " + iOException.getMessage());
            iOException.printStackTrace(System.err);
        }
    }

    private static String normalizeAutoGenerationMode(String string) {
        return "auto";
    }

    /**
     * 通知 chunky-autogen 重新读取配置。
     *
     * <p>改造前是 {@code Class.forName("local.plaincraftchunkyautogen.StreamingSettings")}
     * 再 {@code getMethod("reload").invoke(null)}：autotune 改完 chunky 的配置文件后
     * 想让它立刻生效、不用重启。但 chunky 一改名就静默跳过（{@code ClassNotFoundException}
     * 被空 catch 吞掉），配置要等下次启动才生效，而且没有任何提示。</p>
     *
     * <p>现在走标准契约 {@link ChunkyRuntimeApi#reloadSettings()}。没装 chunky 时返回
     * {@code false} 属于正常降级，不是错误 —— 配置文件本身已经写好了，下次启动照样读到。</p>
     */
    private static void reloadStreamingSettings() {
        ChunkyRuntimeApi.reloadSettings();
    }

    private static String quote(String string) {
        return "\"" + string.replace("\"", "") + "\"";
    }

    private static Properties loadProperties(Path path) {
        Properties properties = new Properties();
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return properties;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(path, StandardCharsets.UTF_8);){
            properties.load(bufferedReader);
        }
        catch (IOException iOException) {
            System.err.println("[PlainCraft AutoTune] Failed to read safety settings: " + iOException.getMessage());
        }
        return properties;
    }

    private static String readText(Path path) {
        try {
            return Files.isRegularFile(path, new LinkOption[0]) ? Files.readString(path, StandardCharsets.UTF_8) : "";
        }
        catch (IOException iOException) {
            return "";
        }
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

    private static void updateAssignments(Path path, Map<String, String> map, boolean bl) throws IOException {
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return;
        }
        List<String> list = Files.readAllLines(path, StandardCharsets.UTF_8);
        ArrayList<String> arrayList = new ArrayList<String>(list.size() + map.size());
        HashSet<String> hashSet = new HashSet<String>();
        for (String object : list) {
            String string = object.stripLeading();
            if (string.startsWith("#") || string.startsWith("[") || !string.contains("=")) {
                arrayList.add(object);
                continue;
            }
            int n = string.indexOf(61);
            String string2 = string.substring(0, n).trim();
            String string3 = map.get(string2);
            if (string3 == null) {
                arrayList.add(object);
                continue;
            }
            String string4 = object.substring(0, object.length() - string.length());
            arrayList.add(string4 + string2 + (bl ? " = " : "=") + string3);
            hashSet.add(string2);
        }
        for (Map.Entry entry : map.entrySet()) {
            if (hashSet.contains(entry.getKey())) continue;
            arrayList.add((String)entry.getKey() + (bl ? " = " : "=") + (String)entry.getValue());
        }
        PlainCraftAutoTuneSafetyGuard.writeIfChanged(path, list, arrayList);
    }

    private static void updateJsonScalars(Path path, Map<String, String> map) throws IOException {
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return;
        }
        List<String> list = Files.readAllLines(path, StandardCharsets.UTF_8);
        ArrayList<String> arrayList = new ArrayList<String>(list.size());
        for (String string : list) {
            String string2 = string.stripLeading();
            String string3 = null;
            for (Map.Entry<String, String> entry : map.entrySet()) {
                boolean bl;
                String string4 = "\"" + entry.getKey() + "\"";
                if (!string2.startsWith(string4)) continue;
                String string5 = string.substring(0, string.length() - string2.length());
                string3 = string5 + string4 + ": " + entry.getValue() + ((bl = string2.endsWith(",")) ? "," : "");
                break;
            }
            arrayList.add((String)(string3 == null ? string : string3));
        }
        PlainCraftAutoTuneSafetyGuard.writeIfChanged(path, list, arrayList);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void writeIfChanged(Path path, List<String> list, List<String> list2) throws IOException {
        if (list.equals(list2)) {
            return;
        }
        Path path2 = path.getParent();
        if (path2 == null) {
            path2 = Path.of(".", new String[0]);
        }
        Path path3 = Files.createTempFile(path2, path.getFileName().toString(), ".tmp", new FileAttribute[0]);
        try {
            Files.write(path3, list2, StandardCharsets.UTF_8, new OpenOption[0]);
            try {
                Files.move(path3, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path3, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(path3);
        }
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
            boolean bl2 = PlainCraftAutoTuneSafetyGuard.readJsonBoolean(string, "c2meOpenclLoaded", false);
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
            if (string4.equals("safe") || string4.equals("fast") || string4.equals("max")) {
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
