/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.terraformersmc.modmenu.api.ConfigScreenFactory
 *  com.terraformersmc.modmenu.api.ModMenuApi
 *  me.shedaniel.clothconfig2.api.AbstractConfigListEntry
 *  me.shedaniel.clothconfig2.api.ConfigBuilder
 *  me.shedaniel.clothconfig2.api.ConfigCategory
 *  me.shedaniel.clothconfig2.api.ConfigEntryBuilder
 *  me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package local.plaincraftautotune;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PlainCraftAutoTuneModMenu
implements ModMenuApi {
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return PlainCraftAutoTuneModMenu::createConfigScreen;
    }

    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        return Map.of("plaincraft-autotune", PlainCraftAutoTuneModMenu::createConfigScreen);
    }

    public static Screen createConfigScreen(Screen screen) {
        SubCategoryBuilder subCategoryBuilder;
        Targets targets = Targets.detect();
        Path configDir = FabricLoader.getInstance().getConfigDir();
        Settings settings = Settings.load(configDir, targets);
        AdvancedSettings advancedSettings = settings.advanced();
        XaeroSettings xaeroSettings = settings.xaero();
        boolean[] enabled = new boolean[]{settings.enabled()};
        boolean[] frameBudget = {settings.dynamicFrameBudget()};
        AutoTuneMode[] autoTuneModeArray = new AutoTuneMode[]{settings.mode()};
        ComputePreference[] compute = {settings.computePreference()};
        GraphicsCompatibility[] graphics = {settings.graphicsCompatibility()};
        boolean[] writeBackups = new boolean[]{settings.writeBackups()};
        boolean[] keepLargeVillages = new boolean[]{settings.keepCtovLargeVillages()};
        boolean[] advancedEnabled = new boolean[]{advancedSettings.enabled()};
        PregenerationMode[] pregenerationModeArray = new PregenerationMode[]{settings.pregenerationMode()};
        ChunkyAutoGenMode[] chunkyAutoGenModeArray = new ChunkyAutoGenMode[]{settings.chunkyAutoGenMode()};
        int[] nArray = new int[]{settings.chunkyAutoGenRadiusChunks()};
        int[] nArray2 = new int[]{settings.chunkyAutoGenIntervalMinutes()};
        int[] nArray3 = new int[]{settings.chunkyAutoGenMovementThresholdChunks()};
        int[] nArray4 = new int[]{advancedSettings.c2meThreadPriority()};
        int[] nArray5 = new int[]{advancedSettings.c2meParallelism()};
        int[] nArray6 = new int[]{advancedSettings.c2meMaxViewDistance()};
        int[] nArray7 = new int[]{advancedSettings.noTickConcurrentLoads()};
        int[] nArray8 = new int[]{advancedSettings.chunkSendingSpeedPercent()};
        int[] nArray9 = new int[]{advancedSettings.midTickChunkTasksInterval()};
        int[] nArray10 = new int[]{advancedSettings.openclTasksPerDevice()};
        boolean[] blArray5 = new boolean[]{advancedSettings.openclLowPriorityQueues()};
        boolean[] blArray6 = new boolean[]{advancedSettings.openclAllowGpuDevices()};
        boolean[] blArray7 = new boolean[]{advancedSettings.openclUseSmallerBatches()};
        int[] nArray11 = new int[]{advancedSettings.chunkyMaxWorkingCount()};
        int[] nArray12 = new int[]{advancedSettings.chunkyC2meParallelism()};
        int[] nArray13 = new int[]{advancedSettings.chunkyOpenclTasksPerDevice()};
        boolean[] blArray8 = new boolean[]{advancedSettings.chunkyUseSmallerBatches()};
        int[] nArray14 = new int[]{advancedSettings.predictionLoadingSpeedPercent()};
        int[] nArray15 = new int[]{advancedSettings.predictionArea()};
        int[] nArray16 = new int[]{advancedSettings.smartChunkLoadingSpeedPercent()};
        int[] nArray17 = new int[]{advancedSettings.voxyServiceThreads()};
        int[] nArray18 = new int[]{advancedSettings.voxyGenerationRadius()};
        int[] nArray19 = new int[]{advancedSettings.voxyMaxQueueSize()};
        int[] nArray20 = new int[]{advancedSettings.voxyMaxActiveTasks()};
        int[] nArray21 = new int[]{advancedSettings.sodiumChunkBuilderThreads()};
        int[] nArray22 = new int[]{advancedSettings.sodiumRenderAhead()};
        int[] nArray23 = new int[]{advancedSettings.stutterWorkerCount()};
        int[] nArray24 = new int[]{advancedSettings.stutterThreadPriority()};
        int[] nArray25 = new int[]{advancedSettings.dynamicMaxRenderDistance()};
        int[] nArray26 = new int[]{advancedSettings.gameRenderDistance()};
        int[] nArray27 = new int[]{advancedSettings.gameSimulationDistance()};
        int[] nArray28 = new int[]{advancedSettings.structureSearchTimeoutSeconds()};
        int[] nArray29 = new int[]{advancedSettings.mapSearchRadius()};
        int[] nArray30 = new int[]{advancedSettings.locateSearchRadius()};
        int[] nArray31 = new int[]{advancedSettings.globalSearchRadius()};
        int[] nArray32 = new int[]{advancedSettings.chunkyAutoGenStartupWorkingCount()};
        int[] nArray33 = new int[]{advancedSettings.chunkyAutoGenSteadyWorkingCount()};
        int[] nArray34 = new int[]{advancedSettings.chunkyAutoGenStartupDelaySeconds()};
        int[] nArray35 = new int[]{xaeroSettings.maxLoadedRegions()};
        boolean[] blArray9 = new boolean[]{xaeroSettings.loadNewChunks()};
        boolean[] blArray10 = new boolean[]{xaeroSettings.updateChunks()};
        ConfigBuilder configBuilder = ConfigBuilder.create().setParentScreen(screen).setTitle(PlainCraftAutoTuneModMenu.text("\u81ea\u52a8\u8c03\u4f18\u914d\u7f6e")).setSavingRunnable(() -> {
            AdvancedSettings newAdvancedSettings = new AdvancedSettings(advancedEnabled[0],
                    nArray4[0], nArray5[0], nArray6[0], nArray7[0], nArray8[0], nArray9[0], nArray10[0],
                    blArray5[0], blArray6[0], blArray7[0], nArray11[0], nArray12[0], nArray13[0], blArray8[0],
                    nArray14[0], nArray15[0], nArray16[0], nArray17[0], nArray18[0], nArray19[0], nArray20[0],
                    nArray21[0], nArray22[0], nArray23[0], nArray24[0], nArray25[0], nArray26[0], nArray27[0],
                    nArray28[0], nArray29[0], nArray30[0], nArray31[0], nArray32[0], nArray33[0], nArray34[0]);
            Settings edited = new Settings(enabled[0], autoTuneModeArray[0], compute[0], graphics[0],
                    frameBudget[0], writeBackups[0], keepLargeVillages[0],
                    pregenerationModeArray[0], chunkyAutoGenModeArray[0], nArray[0], nArray2[0], nArray3[0],
                    newAdvancedSettings, new XaeroSettings(nArray35[0], blArray9[0], blArray10[0]), targets);
            edited.save(configDir, settings);
        });
        ConfigEntryBuilder configEntryBuilder = configBuilder.entryBuilder();
        ConfigCategory configCategory = configBuilder.getOrCreateCategory(PlainCraftAutoTuneModMenu.text("\u81ea\u52a8\u8c03\u4f18\u76f8\u5173"));
        configCategory.addEntry((AbstractConfigListEntry)configEntryBuilder.startTextDescription(PlainCraftAutoTuneModMenu.text(settings.lastHardwareSummary().isBlank() ? "\u81ea\u52a8\u8c03\u4f18\u4f1a\u5728 Fabric preLaunch \u9636\u6bb5\u6839\u636e CPU\u3001\u663e\u5361\u3001\u5185\u5b58\u548c\u5df2\u5b89\u88c5\u6a21\u7ec4\u5199\u5165\u542f\u52a8\u914d\u7f6e\u3002" : settings.lastHardwareSummary())).build());
        configCategory.addEntry(toggle(configEntryBuilder, "启用自动调优", enabled, true,
                "关闭后 AutoTune 启动时不再改写配置。"));
        configCategory.addEntry(toggle(configEntryBuilder, "动态帧率保护", frameBudget, true,
                "掉帧或 CPU 繁忙时，放缓地图烘焙和远景缓存写入。帧率稳定后逐步恢复。重启游戏后生效。"));
        configCategory.addEntry(configEntryBuilder.startEnumSelector(text("世界生成加速"), ComputePreference.class, compute[0])
                .setDefaultValue(ComputePreference.AUTO)
                .setTooltipSupplier(value -> Optional.of(new Component[]{text(value.summary + " 重启游戏后生效。")}))
                .setSaveConsumer(value -> compute[0] = value).build());
        configCategory.addEntry(configEntryBuilder.startEnumSelector(text("图形兼容模式"), GraphicsCompatibility.class, graphics[0])
                .setDefaultValue(GraphicsCompatibility.AUTO)
                .setTooltipSupplier(value -> Optional.of(new Component[]{text(value.summary + " 重启游戏后生效。")}))
                .setSaveConsumer(value -> graphics[0] = value).build());
        configCategory.addEntry((AbstractConfigListEntry)configEntryBuilder.startEnumSelector(PlainCraftAutoTuneModMenu.text("\u6574\u673a\u6863\u4f4d"), AutoTuneMode.class, autoTuneModeArray[0]).setDefaultValue(AutoTuneMode.AUTO).setTooltipSupplier(autoTuneMode -> Optional.of(new Component[]{PlainCraftAutoTuneModMenu.text(autoTuneMode.summary)})).setSaveConsumer(autoTuneMode -> {
            autoTuneModeArray[0] = autoTuneMode;
        }).build());
        configCategory.addEntry(toggle(configEntryBuilder, "写入备份", writeBackups, true,
                "开启后改配置前会在 config/codex-backups 下保存备份。"));
        if (targets.ctov()) {
            configCategory.addEntry(toggle(configEntryBuilder, "保留 CTOV 大型村庄", keepLargeVillages, true,
                    "开启后会启用大型村庄，保留正权重。权重缺失或小于等于 0 时补为 1。"));
        }
        configCategory.addEntry(toggle(configEntryBuilder, "启用高级参数覆盖", advancedEnabled, false,
                "关闭时使用自动硬件档位，开启后下方高级参数会覆盖自动计算值。"));
        if (targets.c2me()) {
            subCategoryBuilder = configEntryBuilder.startSubCategory(PlainCraftAutoTuneModMenu.text("C2ME/OpenCL")).setExpanded(false);
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "C2ME \u7ebf\u7a0b\u4f18\u5148\u7ea7", nArray4, 4, 1, 10, "\u5bf9\u5e94 c2me.toml \u7684 threadPoolPriority\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "globalExecutorParallelism", nArray5, 5, 1, 64, "C2ME \u5168\u5c40\u6267\u884c\u5668\u7ebf\u7a0b\u6570\uff0cCPU \u6ee1\u8f7d\u65f6\u4f18\u5148\u964d\u4f4e\u8fd9\u91cc\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "maxViewDistance", nArray6, 48, 16, 256, "C2ME \u5141\u8bb8\u7684\u6700\u5927\u89c6\u8ddd\u4e0a\u9650\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "maxConcurrentChunkLoads", nArray7, 32, 4, 256, "\u65e0 tick \u533a\u5757\u5e76\u53d1\u52a0\u8f7d\u6570\u91cf\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "chunkSendingSpeedMultiplierPercentage", nArray8, 175, 50, 500, "\u533a\u5757\u53d1\u9001\u901f\u5ea6\u500d\u7387\u767e\u5206\u6bd4\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "midTickChunkTasksInterval", nArray9, 150000, 25000, 500000, "\u4e3b\u7ebf\u7a0b\u4e2d\u9014\u6267\u884c\u533a\u5757\u4efb\u52a1\u7684\u95f4\u9694\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "OpenCL \u6bcf\u8bbe\u5907\u4efb\u52a1\u6570", nArray10, 64, 4, 256, "GPU OpenCL \u53ef\u540c\u65f6\u6392\u961f\u7684\u4efb\u52a1\u6570\u91cf\u3002");
            subCategoryBuilder.add(toggle(configEntryBuilder, "OpenCL 低优先级队列", blArray5, true, "降低 GPU 任务对渲染的抢占。"));
            subCategoryBuilder.add(toggle(configEntryBuilder, "允许 GPU 设备", blArray6, true, "关闭会禁止 C2ME 使用 OpenCL。开启时仍遵循世界生成加速偏好和 C2ME 设备设置。"));
            subCategoryBuilder.add(toggle(configEntryBuilder, "OpenCL 小批次", blArray7, false, "更稳但峰值速度略低。"));
            configCategory.addEntry((AbstractConfigListEntry)subCategoryBuilder.build());
        }
        if (targets.chunkLoading()) {
            subCategoryBuilder = configEntryBuilder.startSubCategory(PlainCraftAutoTuneModMenu.text("\u533a\u5757\u52a0\u8f7d\u4e0e\u89c6\u8ddd")).setExpanded(false);
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u6e38\u620f\u6e32\u67d3\u8ddd\u79bb", nArray26, 6, 6, 6, "\u56fa\u5b9a\u5199\u5165 options.txt \u7684 renderDistance=6\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u6e38\u620f\u6a21\u62df\u8ddd\u79bb", nArray27, 6, 6, 6, "\u5199\u5165 options.txt \u7684 simulationDistance=6\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u52a8\u6001\u6700\u5927\u89c6\u8ddd", nArray25, 6, 6, 6, "\u56fa\u5b9a\u5199\u5165 dynamicrenderdistance.json \u7684 min/maxRenderDistance=6\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u9884\u6d4b\u52a0\u8f7d\u901f\u5ea6 %", nArray14, 90, 25, 300, "betterchunkloading \u7684\u9884\u6d4b\u52a0\u8f7d\u901f\u5ea6\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u9884\u6d4b\u533a\u57df", nArray15, 6, 1, 64, "betterchunkloading \u7684\u9884\u6d4b\u533a\u57df\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u667a\u80fd\u52a0\u8f7d\u901f\u5ea6 %", nArray16, 90, 25, 300, "betterchunkloading \u7684\u667a\u80fd\u52a0\u8f7d\u901f\u5ea6\u3002");
            configCategory.addEntry((AbstractConfigListEntry)subCategoryBuilder.build());
        }
        if (targets.voxyOrSodium()) {
            subCategoryBuilder = configEntryBuilder.startSubCategory(PlainCraftAutoTuneModMenu.text("Voxy/Sodium")).setExpanded(false);
            if (targets.voxy()) {
                PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Voxy \u670d\u52a1\u7ebf\u7a0b", nArray17, PlainCraftAutoTune.DEFAULT_VOXY_SERVICE_THREADS, 1, 32, "Voxy 服务线程数，启动时启用“使用钠的线程”。");
                PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Voxy \u751f\u6210\u534a\u5f84", nArray18, 80, 16, 512, "voxyworldgenv2.json \u7684 generationRadius\u3002");
                PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Voxy \u961f\u5217\u4e0a\u9650", nArray19, 2500, 500, 50000, "voxyworldgenv2.json \u7684 maxQueueSize\u3002");
                PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Voxy \u6d3b\u8dc3\u4efb\u52a1", nArray20, 2, 1, 32, "voxyworldgenv2.json \u7684 maxActiveTasks\u3002");
            }
            if (targets.sodium()) {
                PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Sodium \u533a\u5757\u6784\u5efa\u7ebf\u7a0b", nArray21, 3, 1, 16, "sodium-options.json \u7684 chunk_builder_threads\u3002");
                PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Sodium CPU \u9884\u6e32\u67d3", nArray22, 1, 1, 8, "sodium-options.json \u7684 cpu_render_ahead_limit\u3002");
            }
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "StutterFix worker", nArray23, 5, 1, 32, "\u68c0\u6d4b\u5230 stutterfix \u65f6\u751f\u6548\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "StutterFix \u4f18\u5148\u7ea7", nArray24, 6, 1, 10, "\u68c0\u6d4b\u5230 stutterfix \u65f6\u751f\u6548\u3002");
            configCategory.addEntry((AbstractConfigListEntry)subCategoryBuilder.build());
        }
        if (targets.xaero()) {
            subCategoryBuilder = configEntryBuilder.startSubCategory(PlainCraftAutoTuneModMenu.text("Xaero \u4e16\u754c\u5730\u56fe")).setExpanded(false);
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u6700\u5927\u52a0\u8f7d\u533a\u57df", nArray35, 150, 16, 2000, "Xaero World Map \u7684 max_loaded_regions\u3002");
            subCategoryBuilder.add(toggle(configEntryBuilder, "加载新区块", blArray9, true, "对应 default.cfg 的 load_new_chunks。"));
            subCategoryBuilder.add(toggle(configEntryBuilder, "更新已加载区块", blArray10, true, "对应 default.cfg 的 update_chunks。"));
            configCategory.addEntry((AbstractConfigListEntry)subCategoryBuilder.build());
        }
        if (targets.chunky()) {
            subCategoryBuilder = configEntryBuilder.startSubCategory(PlainCraftAutoTuneModMenu.text("Chunky \u8054\u52a8")).setExpanded(false);
            subCategoryBuilder.add((AbstractConfigListEntry)configEntryBuilder.startEnumSelector(PlainCraftAutoTuneModMenu.text("C2ME/Chunky \u9884\u751f\u6210\u8c03\u4f18"), PregenerationMode.class, pregenerationModeArray[0]).setDefaultValue(PregenerationMode.AUTO).setTooltipSupplier(pregenerationMode -> Optional.of(new Component[]{PlainCraftAutoTuneModMenu.text(pregenerationMode.summary)})).setSaveConsumer(pregenerationMode -> {
                pregenerationModeArray[0] = pregenerationMode;
            }).build());
            subCategoryBuilder.add((AbstractConfigListEntry)configEntryBuilder.startEnumSelector(PlainCraftAutoTuneModMenu.text("\u81ea\u52a8 Chunky \u6a21\u5f0f"), ChunkyAutoGenMode.class, chunkyAutoGenModeArray[0]).setDefaultValue(ChunkyAutoGenMode.PLAYABLE).setTooltipSupplier(chunkyAutoGenMode -> Optional.of(new Component[]{PlainCraftAutoTuneModMenu.text(chunkyAutoGenMode.summary)})).setSaveConsumer(chunkyAutoGenMode -> {
                chunkyAutoGenModeArray[0] = chunkyAutoGenMode;
            }).build());
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u81ea\u52a8\u534a\u5f84\uff08\u533a\u5757\uff09", nArray, 64, 16, 512, "AutoTune \u5199\u5165 plaincraft-chunky-autogen.properties \u7684\u534a\u5f84\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u81ea\u52a8\u95f4\u9694\uff08\u5206\u949f\uff09", nArray2, 30, 1, 1440, "\u540e\u7eed\u81ea\u52a8\u4efb\u52a1\u68c0\u67e5\u95f4\u9694\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u79fb\u52a8\u9608\u503c\uff08\u533a\u5757\uff09", nArray3, 32, 0, 8192, "\u4f4e\u4e8e\u8fd9\u4e2a\u8ddd\u79bb\u4e0d\u4f1a\u91cd\u65b0\u521b\u5efa\u4efb\u52a1\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Chunky maxWorkingCount", nArray11, 192, 1, 2048, "\u9884\u751f\u6210\u671f\u95f4\u5199\u5165 chunky.maxWorkingCount \u7684\u503c\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Chunky \u65f6 C2ME \u7ebf\u7a0b\u6570", nArray12, 5, 1, 64, "\u9884\u751f\u6210\u671f\u95f4\u964d\u4f4e\u6216\u63d0\u9ad8 C2ME globalExecutorParallelism\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Chunky \u65f6 OpenCL \u4efb\u52a1\u6570", nArray13, 64, 4, 256, "\u9884\u751f\u6210\u671f\u95f4 OpenCL \u6bcf\u8bbe\u5907\u4efb\u52a1\u6570\u3002");
            subCategoryBuilder.add(toggle(configEntryBuilder, "Chunky 时 OpenCL 小批次", blArray8, false, "提高稳定性，降低峰值速度。"));
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u5f00\u5c40\u5de5\u4f5c\u6570", nArray32, 96, 0, 2048, "plaincraft-chunky-autogen \u7684 startupWorkingCount\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u5e38\u89c4\u5de5\u4f5c\u6570", nArray33, 64, 0, 2048, "plaincraft-chunky-autogen \u7684 steadyWorkingCount\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u5f00\u5c40\u5ef6\u8fdf\uff08\u79d2\uff09", nArray34, 45, 1, 600, "plaincraft-chunky-autogen \u7684 startupDelaySeconds\u3002");
            configCategory.addEntry((AbstractConfigListEntry)subCategoryBuilder.build());
        }
        if (targets.structure()) {
            subCategoryBuilder = configEntryBuilder.startSubCategory(PlainCraftAutoTuneModMenu.text("\u7ed3\u6784\u4e0e\u5149\u7167")).setExpanded(false);
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u7ed3\u6784\u641c\u7d22\u8d85\u65f6\uff08\u79d2\uff09", nArray28, 12, 3, 120, "Structure Essentials \u7684\u641c\u7d22\u8d85\u65f6\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u5730\u56fe\u641c\u7d22\u534a\u5f84", nArray29, 20, 8, 128, "\u63a2\u9669\u5730\u56fe\u7c7b\u641c\u7d22\u534a\u5f84\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "locate \u641c\u7d22\u534a\u5f84", nArray30, 40, 8, 160, "locate \u7c7b\u641c\u7d22\u534a\u5f84\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u5168\u5c40\u641c\u7d22\u534a\u5f84", nArray31, 32, 8, 160, "\u7ed3\u6784\u641c\u7d22\u5168\u5c40\u534a\u5f84\u3002");
            configCategory.addEntry((AbstractConfigListEntry)subCategoryBuilder.build());
        }
        return configBuilder.build();
    }

    private static AbstractConfigListEntry<Boolean> toggle(ConfigEntryBuilder builder, String label,
                                                            boolean[] value, boolean defaultValue, String tooltip) {
        return builder.startBooleanToggle(text(label), value[0])
                .setDefaultValue(defaultValue)
                .setTooltip(new Component[]{text(tooltip)})
                .setSaveConsumer(selected -> value[0] = selected)
                .build();
    }

    private static void addInt(SubCategoryBuilder category, ConfigEntryBuilder builder, String label,
                               int[] value, int defaultValue, int min, int max, String tooltip) {
        // 旧配置允许保留原值，打开其他选项时不自动截断它。
        category.add(builder.startIntField(text(label), value[0])
                .setDefaultValue(defaultValue)
                .setMin(Math.min(min, value[0]))
                .setMax(Math.max(max, value[0]))
                .setTooltip(text(tooltip))
                .setSaveConsumer(selected -> value[0] = selected)
                .build());
    }

    private static Component text(String string) {
        return Component.literal((String)string);
    }

    private static JsonObject readJson(Path path) {
        try {
            return ConfigFiles.readJson(path);
        } catch (IOException failure) {
            // 允许打开菜单，保存前再次严格读取，损坏的文件保留原文。
            return new JsonObject();
        }
    }

    private static Properties readProperties(Path path) {
        Properties properties = new Properties();
        if (!Files.exists(path, new LinkOption[0])) {
            return properties;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(path, StandardCharsets.UTF_8);){
            properties.load(bufferedReader);
        }
        catch (IOException iOException) {
            // empty catch block
        }
        return properties;
    }

    private static String readString(Path path) {
        try {
            return Files.exists(path, new LinkOption[0]) ? Files.readString(path, StandardCharsets.UTF_8) : "";
        }
        catch (IOException iOException) {
            return "";
        }
    }

    private static JsonElement getNested(JsonObject jsonObject, String ... stringArray) {
        JsonObject jsonObject2 = jsonObject;
        for (int i = 0; i < stringArray.length; ++i) {
            JsonElement jsonElement = jsonObject2.get(stringArray[i]);
            if (i == stringArray.length - 1) {
                return jsonElement;
            }
            if (jsonElement == null || !jsonElement.isJsonObject()) {
                return null;
            }
            jsonObject2 = jsonElement.getAsJsonObject();
        }
        return null;
    }

    private static int getNestedInt(JsonObject jsonObject, int n, String ... stringArray) {
        JsonElement jsonElement = PlainCraftAutoTuneModMenu.getNested(jsonObject, stringArray);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return n;
        }
        try {
            return jsonElement.getAsInt();
        }
        catch (Throwable throwable) {
            return n;
        }
    }

    private static double getNestedDouble(JsonObject jsonObject, double d, String ... stringArray) {
        JsonElement jsonElement = PlainCraftAutoTuneModMenu.getNested(jsonObject, stringArray);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return d;
        }
        try {
            return jsonElement.getAsDouble();
        }
        catch (Throwable throwable) {
            return d;
        }
    }

    private static boolean getBoolean(Properties properties, String string, boolean bl) {
        String string2 = properties.getProperty(string);
        return string2 == null ? bl : Boolean.parseBoolean(string2.trim());
    }

    private static int getInt(Properties properties, String string, int n) {
        String string2 = properties.getProperty(string);
        if (string2 == null) {
            return n;
        }
        try {
            return Integer.parseInt(string2.trim());
        }
        catch (NumberFormatException numberFormatException) {
            return n;
        }
    }

    private static boolean getBoolean(JsonObject jsonObject, String string, boolean bl) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return bl;
        }
        try {
            return jsonElement.getAsBoolean();
        }
        catch (Throwable throwable) {
            return bl;
        }
    }

    private static int getInt(JsonObject jsonObject, String string, int n) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return n;
        }
        try {
            return jsonElement.getAsInt();
        }
        catch (Throwable throwable) {
            return n;
        }
    }

    private static double getDouble(JsonObject jsonObject, String string, double d) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return d;
        }
        try {
            return jsonElement.getAsDouble();
        }
        catch (Throwable throwable) {
            return d;
        }
    }

    private static String getString(JsonObject jsonObject, String string, String string2) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return string2;
        }
        try {
            return jsonElement.getAsString();
        }
        catch (Throwable throwable) {
            return string2;
        }
    }

    private static int percent(double d) {
        return (int)Math.round(d * 100.0);
    }

    private static int getTomlInt(String string, String string2, int n) {
        String string3 = PlainCraftAutoTuneModMenu.getTomlValue(string, string2);
        if (string3.isBlank()) {
            return n;
        }
        try {
            return Integer.parseInt(string3.trim());
        }
        catch (NumberFormatException numberFormatException) {
            return n;
        }
    }

    private static boolean getTomlBoolean(String string, String string2, boolean bl) {
        String string3 = PlainCraftAutoTuneModMenu.getTomlValue(string, string2);
        return string3.isBlank() || "default".equalsIgnoreCase(string3) ? bl : Boolean.parseBoolean(string3.trim());
    }

    private static String getTomlValue(String string, String string2) {
        Matcher matcher = Pattern.compile("(?m)^\\s*" + Pattern.quote(string2) + "\\s*=\\s*([^#\\r\\n]+)").matcher(string);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group(1).trim().replace("\"", "");
    }

    private static String bestGpuName(JsonObject jsonObject) {
        JsonElement jsonElement = jsonObject.get("gpus");
        if (jsonElement == null || !jsonElement.isJsonArray()) {
            return "";
        }
        String string = "";
        int n = Integer.MIN_VALUE;
        for (JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
            if (jsonElement2 == null || !jsonElement2.isJsonObject()) continue;
            JsonObject jsonObject2 = jsonElement2.getAsJsonObject();
            String string2 = PlainCraftAutoTuneModMenu.getString(jsonObject2, "name", "");
            int n2 = PlainCraftAutoTuneModMenu.getInt(jsonObject2, "tier", 0);
            if (string2.isBlank() || n2 < n) continue;
            string = string2;
            n = n2;
        }
        return string;
    }

    private static String compact(String string, int n) {
        String string2;
        String string3 = string2 = string == null ? "" : string.trim().replaceAll("\\s+", " ");
        if (string2.length() <= n) {
            return string2;
        }
        return string2.substring(0, Math.max(1, n - 1)) + "...";
    }

    record Targets(boolean c2me, boolean chunky, boolean voxy, boolean sodium, boolean xaero, boolean chunkLoading, boolean structure, boolean ctov) {
        static Targets detect() {
            FabricLoader fabricLoader = FabricLoader.getInstance();
            Path path = fabricLoader.getConfigDir();
            boolean bl = Targets.loaded(fabricLoader, "c2me") || Targets.loaded(fabricLoader, "c2me-opts-accel-opencl") || Targets.loaded(fabricLoader, "c2me-opts-dfc") || Files.exists(path.resolve("c2me.toml"), new LinkOption[0]);
            boolean bl2 = Targets.loaded(fabricLoader, "chunky") || Targets.loaded(fabricLoader, "plaincraft-chunky-autogen") || Files.exists(path.resolve("plaincraft-chunky-autogen.properties"), new LinkOption[0]);
            boolean bl3 = Targets.loaded(fabricLoader, "voxy") || Targets.loaded(fabricLoader, "voxyworldgenv2") || Files.exists(path.resolve("voxy-config.json"), new LinkOption[0]) || Files.exists(path.resolve("voxyworldgenv2.json"), new LinkOption[0]);
            boolean bl4 = Targets.loaded(fabricLoader, "sodium") || Files.exists(path.resolve("sodium-options.json"), new LinkOption[0]);
            boolean bl5 = Targets.loaded(fabricLoader, "xaeroworldmap") || Files.exists(path.resolve("xaero").resolve("world-map").resolve("client.cfg"), new LinkOption[0]);
            boolean bl6 = bl || Targets.loaded(fabricLoader, "betterchunkloading") || Files.exists(path.resolve("betterchunkloading.json"), new LinkOption[0]) || Files.exists(path.resolve("dynamicrenderdistance.json"), new LinkOption[0]);
            boolean bl7 = Targets.loaded(fabricLoader, "structureessentials") || Targets.loaded(fabricLoader, "structure_layout_optimizer") || Files.exists(path.resolve("structureessentials.json"), new LinkOption[0]) || Files.exists(path.resolve("structure_layout_optimizer.json"), new LinkOption[0]);
            boolean bl8 = Targets.loaded(fabricLoader, "ctov") || Files.exists(path.resolve("ctov.json"), new LinkOption[0]);
            return new Targets(bl, bl2, bl3, bl4, bl5, bl6, bl7, bl8);
        }

        boolean voxyOrSodium() {
            return this.voxy || this.sodium;
        }

        private static boolean loaded(FabricLoader fabricLoader, String string) {
            try {
                return fabricLoader.isModLoaded(string);
            }
            catch (Throwable throwable) {
                return false;
            }
        }
    }

    record Settings(boolean enabled, AutoTuneMode mode, ComputePreference computePreference,
                    GraphicsCompatibility graphicsCompatibility, boolean dynamicFrameBudget,
                    boolean writeBackups, boolean keepCtovLargeVillages,
                    PregenerationMode pregenerationMode, ChunkyAutoGenMode chunkyAutoGenMode,
                    int chunkyAutoGenRadiusChunks, int chunkyAutoGenIntervalMinutes, int chunkyAutoGenMovementThresholdChunks,
                    AdvancedSettings advanced, XaeroSettings xaero, Targets targets) {
        static Settings load(Path path, Targets targets) {
            JsonObject jsonObject = PlainCraftAutoTuneModMenu.readJson(path.resolve("plaincraft-autotune.json"));
            AdvancedSettings advancedSettings = AdvancedSettings.load(path, jsonObject);
            return new Settings(
                    PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "enabled", true),
                    AutoTuneMode.fromKey(PlainCraftAutoTuneModMenu.getString(jsonObject, "mode", "auto")),
                    ComputePreference.fromKey(getString(jsonObject, "computePreference", "auto")),
                    GraphicsCompatibility.fromKey(getString(jsonObject, "graphicsCompatibility", "auto")),
                    getBoolean(jsonObject, "dynamicFrameBudget", true),
                    PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "writeBackups", true),
                    PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "keepCtovLargeVillages", true),
                    PregenerationMode.fromKey(PlainCraftAutoTuneModMenu.getString(jsonObject, "chunkyPregenerationMode", "auto")),
                    ChunkyAutoGenMode.fromKey(PlainCraftAutoTuneModMenu.getString(jsonObject, "chunkyAutoGenMode", "playable")),
                    PlainCraftAutoTuneModMenu.getInt(jsonObject, "chunkyAutoGenRadiusChunks", 64),
                    PlainCraftAutoTuneModMenu.getInt(jsonObject, "chunkyAutoGenIntervalMinutes", 30),
                    PlainCraftAutoTuneModMenu.getInt(jsonObject, "chunkyAutoGenMovementThresholdChunks", 32),
                    advancedSettings,
                    XaeroSettings.load(path),
                    targets);
        }

        String lastHardwareSummary() {
            Path path = FabricLoader.getInstance().getConfigDir();
            JsonObject jsonObject = PlainCraftAutoTuneModMenu.readJson(path.resolve("plaincraft-autotune.json"));
            JsonElement jsonElement = jsonObject.get("lastDetectedHardware");
            if (jsonElement == null || !jsonElement.isJsonObject()) {
                return "";
            }
            JsonObject jsonObject2 = jsonElement.getAsJsonObject();
            String string = PlainCraftAutoTuneModMenu.getString(jsonObject2, "cpuName", "\u672a\u77e5 CPU");
            String string2 = PlainCraftAutoTuneModMenu.bestGpuName(jsonObject2);
            int n = PlainCraftAutoTuneModMenu.getInt(jsonObject2, "totalPhysicalMemoryMb", 0);
            String string3 = PlainCraftAutoTuneModMenu.getString(jsonObject, "lastProfile", "\u672a\u77e5");
            return "\u4e0a\u6b21\u68c0\u6d4b\uff1a" + PlainCraftAutoTuneModMenu.compact(string, 42) + (String)(string2.isBlank() ? "" : " / " + PlainCraftAutoTuneModMenu.compact(string2, 36)) + (String)(n > 0 ? " / \u5185\u5b58 " + Math.max(1, n / 1024) + "GB" : "") + " / \u4e0a\u6b21\u6863\u4f4d " + string3;
        }

        private JsonObject fields() {
            JsonObject fields = new JsonObject();
            fields.addProperty("enabled", enabled);
            fields.addProperty("dynamicFrameBudget", dynamicFrameBudget);
            fields.addProperty("mode", mode.key);
            fields.addProperty("computePreference", computePreference.name().toLowerCase(java.util.Locale.ROOT));
            fields.addProperty("graphicsCompatibility", graphicsCompatibility.name().toLowerCase(java.util.Locale.ROOT));
            fields.addProperty("writeBackups", writeBackups);
            fields.addProperty("keepCtovLargeVillages", keepCtovLargeVillages);
            fields.addProperty("chunkyPregenerationMode", pregenerationMode.key);
            fields.addProperty("chunkyAutoGenMode", chunkyAutoGenMode.key);
            fields.addProperty("chunkyAutoGenRadiusChunks", chunkyAutoGenRadiusChunks);
            fields.addProperty("chunkyAutoGenIntervalMinutes", chunkyAutoGenIntervalMinutes);
            fields.addProperty("chunkyAutoGenMovementThresholdChunks", chunkyAutoGenMovementThresholdChunks);
            fields.addProperty("advancedOverridesEnabled", advanced.enabled);
            fields.add("advancedOverrides", advanced.toJson());
            fields.addProperty("xaeroMaxLoadedRegions", xaero.maxLoadedRegions);
            return fields;
        }

        void save(Path configDir, Settings opened) {
            if (equals(opened)) return;
            Path path = configDir.resolve("plaincraft-autotune.json");
            try {
                JsonObject latest = ConfigFiles.readJson(path);
                JsonObject before = opened.fields();
                JsonObject after = fields();
                mergeChanges(latest, before, after);
                ConfigFiles files = new ConfigFiles(configDir, getBoolean(latest, "writeBackups", true));
                if (!before.equals(after)) files.writeJson(path, latest);
                if (!getBoolean(latest, "enabled", true)) return;
                if (targets.xaero()) xaero.save(configDir, files, opened.xaero);
                if (targets.chunky() && !"off".equalsIgnoreCase(getString(latest, "chunkyPregenerationMode", "auto"))) {
                    mirrorChunky(configDir, files, opened, getBoolean(latest, "advancedOverridesEnabled", false));
                }
            } catch (IOException failure) {
                throw new IllegalStateException("Failed to save PlainCraft AutoTune config", failure);
            }
        }

        private static void mergeChanges(JsonObject latest, JsonObject opened, JsonObject edited) throws IOException {
            for (var entry : edited.entrySet()) {
                String key = entry.getKey();
                JsonElement value = entry.getValue();
                if (value.equals(opened.get(key))) continue;
                if (value.isJsonObject()) {
                    if (!latest.has(key)) latest.add(key, new JsonObject());
                    if (!latest.get(key).isJsonObject()) throw new IOException("配置项必须是 JSON 对象 " + key);
                    mergeChanges(latest.getAsJsonObject(key), opened.getAsJsonObject(key), value.getAsJsonObject());
                } else {
                    latest.add(key, value);
                }
            }
        }

        private void mirrorChunky(Path configDir, ConfigFiles files, Settings opened, boolean manual) throws IOException {
            Map<String, String> changes = new LinkedHashMap<>();
            if (chunkyAutoGenMode != opened.chunkyAutoGenMode) changes.put("profile", chunkyAutoGenMode.key);
            if (chunkyAutoGenRadiusChunks != opened.chunkyAutoGenRadiusChunks) {
                changes.put("radiusChunks", Integer.toString(chunkyAutoGenRadiusChunks));
                changes.put("startupRadiusChunks", Integer.toString(chunkyAutoGenRadiusChunks));
            }
            if (chunkyAutoGenIntervalMinutes != opened.chunkyAutoGenIntervalMinutes) {
                changes.put("intervalMinutes", Integer.toString(chunkyAutoGenIntervalMinutes));
            }
            if (chunkyAutoGenMovementThresholdChunks != opened.chunkyAutoGenMovementThresholdChunks) {
                changes.put("movementThresholdChunks", Integer.toString(chunkyAutoGenMovementThresholdChunks));
            }
            if (manual) {
                if (advanced.chunkyAutoGenStartupWorkingCount != opened.advanced.chunkyAutoGenStartupWorkingCount) {
                    changes.put("startupWorkingCount", Integer.toString(advanced.chunkyAutoGenStartupWorkingCount));
                }
                if (advanced.chunkyAutoGenSteadyWorkingCount != opened.advanced.chunkyAutoGenSteadyWorkingCount) {
                    changes.put("steadyWorkingCount", Integer.toString(advanced.chunkyAutoGenSteadyWorkingCount));
                }
                if (advanced.chunkyAutoGenStartupDelaySeconds != opened.advanced.chunkyAutoGenStartupDelaySeconds) {
                    changes.put("startupDelaySeconds", Integer.toString(advanced.chunkyAutoGenStartupDelaySeconds));
                }
            }
            files.updateAssignments(configDir.resolve("plaincraft-chunky-autogen.properties"), changes, false);
        }
    }

    record AdvancedSettings(boolean enabled, int c2meThreadPriority, int c2meParallelism, int c2meMaxViewDistance, int noTickConcurrentLoads, int chunkSendingSpeedPercent, int midTickChunkTasksInterval, int openclTasksPerDevice, boolean openclLowPriorityQueues, boolean openclAllowGpuDevices, boolean openclUseSmallerBatches, int chunkyMaxWorkingCount, int chunkyC2meParallelism, int chunkyOpenclTasksPerDevice, boolean chunkyUseSmallerBatches, int predictionLoadingSpeedPercent, int predictionArea, int smartChunkLoadingSpeedPercent, int voxyServiceThreads, int voxyGenerationRadius, int voxyMaxQueueSize, int voxyMaxActiveTasks, int sodiumChunkBuilderThreads, int sodiumRenderAhead, int stutterWorkerCount, int stutterThreadPriority, int dynamicMaxRenderDistance, int gameRenderDistance, int gameSimulationDistance, int structureSearchTimeoutSeconds, int mapSearchRadius, int locateSearchRadius, int globalSearchRadius, int chunkyAutoGenStartupWorkingCount, int chunkyAutoGenSteadyWorkingCount, int chunkyAutoGenStartupDelaySeconds) {
        static AdvancedSettings load(Path path, JsonObject settings) {
            JsonObject overrides = PlainCraftAutoTune.advancedOverrides(settings);
            String c2me = readString(path.resolve("c2me.toml"));
            JsonObject chunkLoading = readJson(path.resolve("betterchunkloading.json"));
            JsonObject voxy = readJson(path.resolve("voxy-config.json"));
            JsonObject voxyWorldgen = readJson(path.resolve("voxyworldgenv2.json"));
            JsonObject sodium = readJson(path.resolve("sodium-options.json"));
            JsonObject stutter = readJson(path.resolve("stutterfix-config.json"));
            JsonObject structures = readJson(path.resolve("structureessentials.json"));
            return new AdvancedSettings(
                    getBoolean(settings, "advancedOverridesEnabled", false),
                    getInt(overrides, "c2meThreadPriority", getTomlInt(c2me, "threadPoolPriority", 4)),
                    getInt(overrides, "c2meParallelism", getTomlInt(c2me, "globalExecutorParallelism", 5)),
                    getInt(overrides, "c2meMaxViewDistance", getTomlInt(c2me, "maxViewDistance", 48)),
                    getInt(overrides, "noTickConcurrentLoads", getTomlInt(c2me, "maxConcurrentChunkLoads", 32)),
                    getInt(overrides, "chunkSendingSpeedPercent", getTomlInt(c2me, "chunkSendingSpeedMultiplierPercentage", 175)),
                    getInt(overrides, "midTickChunkTasksInterval", getTomlInt(c2me, "midTickChunkTasksInterval", 150000)),
                    getInt(overrides, "openclTasksPerDevice", getTomlInt(c2me, "maxConcurrentTasksPerDevice", 64)),
                    getBoolean(overrides, "openclLowPriorityQueues", getTomlBoolean(c2me, "lowPriorityQueues", true)),
                    getBoolean(overrides, "openclAllowGpuDevices", getTomlBoolean(c2me, "allowGPUDevices", true)),
                    getBoolean(overrides, "openclUseSmallerBatches", getTomlBoolean(c2me, "useSmallerBatches", false)),
                    getInt(overrides, "chunkyMaxWorkingCount", getInt(settings, "lastChunkyMaxWorkingCount", 192)),
                    getInt(overrides, "chunkyC2meParallelism", getInt(settings, "lastChunkyC2meParallelism", 5)),
                    getInt(overrides, "chunkyOpenclTasksPerDevice", getInt(settings, "lastChunkyOpenclTasksPerDevice", 64)),
                    getBoolean(overrides, "chunkyUseSmallerBatches", getBoolean(settings, "lastChunkyUseSmallerBatches", false)),
                    percent(getDouble(overrides, "predictionLoadingSpeed", getNestedDouble(chunkLoading, 0.9, "predictionLoadingSpeed", "predictionLoadingSpeed"))),
                    getInt(overrides, "predictionArea", getNestedInt(chunkLoading, 6, "predictionarea", "predictionarea")),
                    percent(getDouble(overrides, "smartChunkLoadingSpeed", getNestedDouble(chunkLoading, 0.9, "smartChunkLoadingSpeed", "smartChunkLoadingSpeed"))),
                    getInt(overrides, "voxyServiceThreads", getInt(voxy, "service_threads", PlainCraftAutoTune.DEFAULT_VOXY_SERVICE_THREADS)),
                    getInt(overrides, "voxyGenerationRadius", getInt(voxyWorldgen, "generationRadius", 80)),
                    getInt(overrides, "voxyMaxQueueSize", getInt(voxyWorldgen, "maxQueueSize", 2500)),
                    getInt(overrides, "voxyMaxActiveTasks", getInt(voxyWorldgen, "maxActiveTasks", 2)),
                    getInt(overrides, "sodiumChunkBuilderThreads", getNestedInt(sodium, 3, "performance", "chunk_builder_threads")),
                    getInt(overrides, "sodiumRenderAhead", getNestedInt(sodium, 1, "advanced", "cpu_render_ahead_limit")),
                    getInt(overrides, "stutterWorkerCount", getInt(stutter, "main_worker_executor_count", 5)),
                    getInt(overrides, "stutterThreadPriority", getInt(stutter, "render_thread_priority", 6)),
                    6,
                    6,
                    6,
                    getInt(overrides, "structureSearchTimeoutSeconds", getNestedInt(structures, 12, "structureSearchTimeout", "structureSearchTimeout")),
                    getInt(overrides, "mapSearchRadius", getNestedInt(structures, 20, "mapSearchRadius", "mapSearchRadius")),
                    getInt(overrides, "locateSearchRadius", getNestedInt(structures, 40, "locateSearchRadius", "locateSearchRadius")),
                    getInt(overrides, "globalSearchRadius", getNestedInt(structures, 32, "globalSearchRadius", "globalSearchRadius")),
                    getInt(overrides, "chunkyAutoGenStartupWorkingCount", getInt(settings, "lastChunkyAutoGenStartupWorkingCount", 96)),
                    getInt(overrides, "chunkyAutoGenSteadyWorkingCount", getInt(settings, "lastChunkyAutoGenSteadyWorkingCount", 64)),
                    getInt(overrides, "chunkyAutoGenStartupDelaySeconds", 45));
        }

        JsonObject toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("c2meThreadPriority", (Number)this.c2meThreadPriority);
            jsonObject.addProperty("c2meParallelism", (Number)this.c2meParallelism);
            jsonObject.addProperty("c2meMaxViewDistance", (Number)this.c2meMaxViewDistance);
            jsonObject.addProperty("noTickConcurrentLoads", (Number)this.noTickConcurrentLoads);
            jsonObject.addProperty("chunkSendingSpeedPercent", (Number)this.chunkSendingSpeedPercent);
            jsonObject.addProperty("midTickChunkTasksInterval", (Number)this.midTickChunkTasksInterval);
            jsonObject.addProperty("openclTasksPerDevice", (Number)this.openclTasksPerDevice);
            jsonObject.addProperty("openclLowPriorityQueues", Boolean.valueOf(this.openclLowPriorityQueues));
            jsonObject.addProperty("openclAllowGpuDevices", Boolean.valueOf(this.openclAllowGpuDevices));
            jsonObject.addProperty("openclUseSmallerBatches", Boolean.valueOf(this.openclUseSmallerBatches));
            jsonObject.addProperty("chunkyMaxWorkingCount", (Number)this.chunkyMaxWorkingCount);
            jsonObject.addProperty("chunkyC2meParallelism", (Number)this.chunkyC2meParallelism);
            jsonObject.addProperty("chunkyOpenclTasksPerDevice", (Number)this.chunkyOpenclTasksPerDevice);
            jsonObject.addProperty("chunkyUseSmallerBatches", Boolean.valueOf(this.chunkyUseSmallerBatches));
            jsonObject.addProperty("predictionLoadingSpeed", (Number)((double)this.predictionLoadingSpeedPercent / 100.0));
            jsonObject.addProperty("predictionArea", (Number)this.predictionArea);
            jsonObject.addProperty("smartChunkLoadingSpeed", (Number)((double)this.smartChunkLoadingSpeedPercent / 100.0));
            jsonObject.addProperty("voxyServiceThreads", voxyServiceThreads);
            jsonObject.addProperty("voxyGenerationRadius", (Number)this.voxyGenerationRadius);
            jsonObject.addProperty("voxyMaxQueueSize", (Number)this.voxyMaxQueueSize);
            jsonObject.addProperty("voxyMaxActiveTasks", (Number)this.voxyMaxActiveTasks);
            jsonObject.addProperty("sodiumChunkBuilderThreads", sodiumChunkBuilderThreads);
            jsonObject.addProperty("sodiumRenderAhead", (Number)this.sodiumRenderAhead);
            jsonObject.addProperty("stutterWorkerCount", stutterWorkerCount);
            jsonObject.addProperty("stutterThreadPriority", stutterThreadPriority);
            jsonObject.addProperty("dynamicMaxRenderDistance", dynamicMaxRenderDistance);
            jsonObject.addProperty("gameRenderDistance", gameRenderDistance);
            jsonObject.addProperty("gameSimulationDistance", gameSimulationDistance);
            jsonObject.addProperty("structureSearchTimeoutSeconds", (Number)this.structureSearchTimeoutSeconds);
            jsonObject.addProperty("mapSearchRadius", (Number)this.mapSearchRadius);
            jsonObject.addProperty("locateSearchRadius", (Number)this.locateSearchRadius);
            jsonObject.addProperty("globalSearchRadius", (Number)this.globalSearchRadius);
            jsonObject.addProperty("chunkyAutoGenStartupWorkingCount", (Number)this.chunkyAutoGenStartupWorkingCount);
            jsonObject.addProperty("chunkyAutoGenSteadyWorkingCount", (Number)this.chunkyAutoGenSteadyWorkingCount);
            jsonObject.addProperty("chunkyAutoGenStartupDelaySeconds", (Number)this.chunkyAutoGenStartupDelaySeconds);
            return jsonObject;
        }

    }

    record XaeroSettings(int maxLoadedRegions, boolean loadNewChunks, boolean updateChunks) {
        static XaeroSettings load(Path path) {
            Properties properties = PlainCraftAutoTuneModMenu.readProperties(path.resolve("xaero").resolve("world-map").resolve("client.cfg"));
            Properties properties2 = PlainCraftAutoTuneModMenu.readProperties(path.resolve("xaero").resolve("world-map").resolve("profiles").resolve("default.cfg"));
            return new XaeroSettings(PlainCraftAutoTuneModMenu.getInt(properties, "max_loaded_regions", 150), PlainCraftAutoTuneModMenu.getBoolean(properties2, "load_new_chunks", true), PlainCraftAutoTuneModMenu.getBoolean(properties2, "update_chunks", true));
        }

        void save(Path path, ConfigFiles files, XaeroSettings opened) throws IOException {
            Path worldMap = path.resolve("xaero").resolve("world-map");
            if (maxLoadedRegions != opened.maxLoadedRegions) {
                files.updateAssignments(worldMap.resolve("client.cfg"), Map.of("max_loaded_regions", Integer.toString(maxLoadedRegions)), false);
            }
            Map<String, String> changes = new LinkedHashMap<>();
            if (loadNewChunks != opened.loadNewChunks) changes.put("load_new_chunks", Boolean.toString(loadNewChunks));
            if (updateChunks != opened.updateChunks) changes.put("update_chunks", Boolean.toString(updateChunks));
            files.updateAssignments(worldMap.resolve("profiles").resolve("default.cfg"), changes, false);
        }
    }

    enum ComputePreference {
        AUTO("自动选择", "按显卡和可用内存选择 C2ME 与道路的计算设备。"),
        GPU("GPU 优先", "优先尝试可用的 GPU，设备或驱动不兼容时回退 CPU。"),
        CPU("CPU 优先", "C2ME 和道路使用 CPU，保留 C2ME 多线程。");

        final String label;
        final String summary;

        ComputePreference(String label, String summary) {
            this.label = label;
            this.summary = summary;
        }

        static ComputePreference fromKey(String key) {
            for (var value : values()) if (value.name().equalsIgnoreCase(key.trim())) return value;
            return AUTO;
        }

        @Override public String toString() { return label; }
    }

    enum GraphicsCompatibility {
        AUTO("自动降级", "按实际渲染显卡和可用资源调整 Voxy、光影与菜单特效。"),
        FULL("完整效果", "硬件支持时沿用 Voxy 和 Iris 的设置，显示完整菜单特效。"),
        REDUCED("简化效果", "暂停 Voxy 和 Iris 光影，简化菜单特效。");

        final String label;
        final String summary;

        GraphicsCompatibility(String label, String summary) {
            this.label = label;
            this.summary = summary;
        }

        static GraphicsCompatibility fromKey(String key) {
            for (var value : values()) if (value.name().equalsIgnoreCase(key.trim())) return value;
            return AUTO;
        }

        @Override public String toString() { return label; }
    }

    private static enum AutoTuneMode {
        AUTO("auto", "\u81ea\u52a8", "\u6839\u636e\u5f53\u524d CPU\u3001\u663e\u5361\u3001\u5185\u5b58\u3001\u7b14\u8bb0\u672c/\u53f0\u5f0f\u673a\u548c\u6a21\u7ec4\u6570\u91cf\u81ea\u52a8\u9009\u62e9\u3002"),
        LEGACY("legacy", "\u5341\u5e74\u524d/\u8001\u7535\u8111", "\u5c3d\u91cf\u4fdd\u5b88\uff0c\u7ed9\u4e3b\u7ebf\u7a0b\u7559\u66f4\u591a\u4f59\u91cf\u3002"),
        LOW("low", "\u4f4e\u7aef", "\u9002\u5408\u4f4e\u7aef CPU\u3001\u6838\u663e\u6216\u8f83\u5c0f\u5185\u5b58\u3002"),
        BALANCED("balanced", "\u5747\u8861", "\u5927\u591a\u6570\u4e2d\u7aef\u7535\u8111\u7684\u9ed8\u8ba4\u9009\u62e9\u3002"),
        HIGH("high", "\u9ad8\u7aef", "\u66f4\u79ef\u6781\u4f7f\u7528\u7ebf\u7a0b\u548c\u961f\u5217\u3002"),
        EXTREME("extreme", "\u65d7\u8230", "\u53ea\u5efa\u8bae\u9ad8\u7aef\u53f0\u5f0f\u673a\u6216\u6563\u70ed\u5f88\u5f3a\u7684\u9ad8\u7aef\u672c\u4f7f\u7528\u3002");

        final String key;
        final String label;
        final String summary;

        private AutoTuneMode(String string2, String string3, String string4) {
            this.key = string2;
            this.label = string3;
            this.summary = string4;
        }

        static AutoTuneMode fromKey(String string) {
            if (string != null) {
                for (AutoTuneMode autoTuneMode : AutoTuneMode.values()) {
                    if (!autoTuneMode.key.equalsIgnoreCase(string) && !autoTuneMode.name().equalsIgnoreCase(string)) continue;
                    return autoTuneMode;
                }
            }
            return AUTO;
        }

        public String toString() {
            return this.label;
        }
    }

    private static enum PregenerationMode {
        AUTO("auto", "\u81ea\u52a8", "\u81ea\u52a8\u5224\u65ad\u662f\u5426\u4e3a Chunky \u9884\u751f\u6210\u964d\u4f4e/\u63d0\u9ad8 C2ME \u548c OpenCL \u53c2\u6570\u3002"),
        OFF("off", "\u5173\u95ed", "\u4e0d\u4e3a Chunky \u9884\u751f\u6210\u5355\u72ec\u8c03\u6574 C2ME/OpenCL\u3002"),
        SAFE("safe", "\u5b89\u5168", "\u964d\u4f4e\u62a2\u5360\uff0c\u6e38\u73a9\u66f4\u7a33\u3002"),
        FAST("fast", "\u5feb\u901f", "\u9002\u5ea6\u63d0\u9ad8\u9884\u751f\u6210\u901f\u5ea6\u3002"),
        MAX("max", "\u6700\u5927", "\u5c3d\u91cf\u8ffd\u6c42 Chunky \u901f\u5ea6\uff0cCPU \u5360\u7528\u4f1a\u66f4\u9ad8\u3002");

        final String key;
        final String label;
        final String summary;

        private PregenerationMode(String string2, String string3, String string4) {
            this.key = string2;
            this.label = string3;
            this.summary = string4;
        }

        static PregenerationMode fromKey(String string) {
            if (string != null) {
                for (PregenerationMode pregenerationMode : PregenerationMode.values()) {
                    if (!pregenerationMode.key.equalsIgnoreCase(string) && !pregenerationMode.name().equalsIgnoreCase(string)) continue;
                    return pregenerationMode;
                }
            }
            return AUTO;
        }

        public String toString() {
            return this.label;
        }
    }

    private static enum ChunkyAutoGenMode {
        PLAYABLE("playable", "\u6e29\u548c", "\u8fb9\u73a9\u8fb9\u6162\u6162\u751f\u6210\uff0c\u4f18\u5148\u964d\u4f4e\u6389\u5e27\u3002"),
        BALANCED("balanced", "\u7a0d\u5feb", "\u901f\u5ea6\u548c\u53ef\u73a9\u6027\u6298\u4e2d\u3002"),
        AGGRESSIVE("aggressive", "\u6fc0\u8fdb", "\u66f4\u5feb\u751f\u6210\uff0cCPU \u62a2\u5360\u66f4\u660e\u663e\u3002");

        final String key;
        final String label;
        final String summary;

        private ChunkyAutoGenMode(String string2, String string3, String string4) {
            this.key = string2;
            this.label = string3;
            this.summary = string4;
        }

        static ChunkyAutoGenMode fromKey(String string) {
            if (string != null) {
                for (ChunkyAutoGenMode chunkyAutoGenMode : ChunkyAutoGenMode.values()) {
                    if (!chunkyAutoGenMode.key.equalsIgnoreCase(string) && !chunkyAutoGenMode.name().equalsIgnoreCase(string)) continue;
                    return chunkyAutoGenMode;
                }
            }
            return PLAYABLE;
        }

        public String toString() {
            return this.label;
        }
    }
}
