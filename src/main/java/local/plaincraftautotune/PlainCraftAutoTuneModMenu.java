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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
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
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final int FIXED_PLAYER_VIEW_DISTANCE = 8;

    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return PlainCraftAutoTuneModMenu::createConfigScreen;
    }

    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        return Map.of("plaincraft-autotune", PlainCraftAutoTuneModMenu::createConfigScreen);
    }

    public static Screen createConfigScreen(Screen screen) {
        SubCategoryBuilder subCategoryBuilder;
        Targets targets = Targets.detect();
        Settings settings = Settings.load(targets);
        AdvancedSettings advancedSettings = settings.advanced();
        XaeroSettings xaeroSettings = settings.xaero();
        boolean[] blArray = new boolean[]{settings.enabled()};
        AutoTuneMode[] autoTuneModeArray = new AutoTuneMode[]{settings.mode()};
        boolean[] blArray2 = new boolean[]{settings.writeBackups()};
        boolean[] blArray3 = new boolean[]{settings.keepCtovLargeVillages()};
        boolean[] blArray4 = new boolean[]{advancedSettings.enabled()};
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
            AdvancedSettings newAdvancedSettings = new AdvancedSettings(blArray4[0], PlainCraftAutoTuneModMenu.clamp(nArray4[0], 1, 10), PlainCraftAutoTuneModMenu.clamp(nArray5[0], 1, 64), PlainCraftAutoTuneModMenu.clamp(nArray6[0], 16, 256), PlainCraftAutoTuneModMenu.clamp(nArray7[0], 4, 256), PlainCraftAutoTuneModMenu.clamp(nArray8[0], 50, 500), PlainCraftAutoTuneModMenu.clamp(nArray9[0], 25000, 500000), PlainCraftAutoTuneModMenu.clamp(nArray10[0], 4, 256), blArray5[0], blArray6[0], blArray7[0], PlainCraftAutoTuneModMenu.clamp(nArray11[0], 16, 2048), PlainCraftAutoTuneModMenu.clamp(nArray12[0], 1, 64), PlainCraftAutoTuneModMenu.clamp(nArray13[0], 4, 256), blArray8[0], PlainCraftAutoTuneModMenu.clamp(nArray14[0], 25, 300), PlainCraftAutoTuneModMenu.clamp(nArray15[0], 1, 64), PlainCraftAutoTuneModMenu.clamp(nArray16[0], 25, 300), PlainCraftAutoTuneModMenu.clamp(nArray17[0], 1, 32), PlainCraftAutoTuneModMenu.clamp(nArray18[0], 16, 512), PlainCraftAutoTuneModMenu.clamp(nArray19[0], 500, 50000), PlainCraftAutoTuneModMenu.clamp(nArray20[0], 1, 32), PlainCraftAutoTuneModMenu.clamp(nArray21[0], 1, 16), PlainCraftAutoTuneModMenu.clamp(nArray22[0], 1, 8), PlainCraftAutoTuneModMenu.clamp(nArray23[0], 1, 32), PlainCraftAutoTuneModMenu.clamp(nArray24[0], 1, 10), 8, 8, PlainCraftAutoTuneModMenu.clamp(nArray27[0], 4, 32), PlainCraftAutoTuneModMenu.clamp(nArray28[0], 3, 120), PlainCraftAutoTuneModMenu.clamp(nArray29[0], 8, 128), PlainCraftAutoTuneModMenu.clamp(nArray30[0], 8, 160), PlainCraftAutoTuneModMenu.clamp(nArray31[0], 8, 160), PlainCraftAutoTuneModMenu.clamp(nArray32[0], 16, 2048), PlainCraftAutoTuneModMenu.clamp(nArray33[0], 16, 2048), PlainCraftAutoTuneModMenu.clamp(nArray34[0], 1, 600));
            Settings newSettings = new Settings(blArray[0], autoTuneModeArray[0], blArray2[0], blArray3[0], pregenerationModeArray[0], chunkyAutoGenModeArray[0], PlainCraftAutoTuneModMenu.clamp(nArray[0], 16, 512), PlainCraftAutoTuneModMenu.clamp(nArray2[0], 1, 1440), PlainCraftAutoTuneModMenu.clamp(nArray3[0], 0, 8192), newAdvancedSettings, new XaeroSettings(PlainCraftAutoTuneModMenu.clamp(nArray35[0], 16, 2000), blArray9[0], blArray10[0]), targets);
            newSettings.save();
        });
        ConfigEntryBuilder configEntryBuilder = configBuilder.entryBuilder();
        ConfigCategory configCategory = configBuilder.getOrCreateCategory(PlainCraftAutoTuneModMenu.text("\u81ea\u52a8\u8c03\u4f18\u76f8\u5173"));
        configCategory.addEntry((AbstractConfigListEntry)configEntryBuilder.startTextDescription(PlainCraftAutoTuneModMenu.text(settings.lastHardwareSummary().isBlank() ? "\u81ea\u52a8\u8c03\u4f18\u4f1a\u5728 Fabric preLaunch \u9636\u6bb5\u6839\u636e CPU\u3001\u663e\u5361\u3001\u5185\u5b58\u548c\u5df2\u5b89\u88c5\u6a21\u7ec4\u5199\u5165\u542f\u52a8\u914d\u7f6e\u3002" : settings.lastHardwareSummary())).build());
        configCategory.addEntry((AbstractConfigListEntry)configEntryBuilder.startBooleanToggle(PlainCraftAutoTuneModMenu.text("\u542f\u7528\u81ea\u52a8\u8c03\u4f18"), blArray[0]).setDefaultValue(true).setTooltip(new Component[]{PlainCraftAutoTuneModMenu.text("\u5173\u95ed\u540e AutoTune \u542f\u52a8\u65f6\u4e0d\u4f1a\u518d\u6539\u5199\u4efb\u4f55\u914d\u7f6e\u3002")}).setSaveConsumer(bl -> {
            blArray[0] = bl;
        }).build());
        configCategory.addEntry((AbstractConfigListEntry)configEntryBuilder.startEnumSelector(PlainCraftAutoTuneModMenu.text("\u6574\u673a\u6863\u4f4d"), AutoTuneMode.class, autoTuneModeArray[0]).setDefaultValue(AutoTuneMode.AUTO).setTooltipSupplier(autoTuneMode -> Optional.of(new Component[]{PlainCraftAutoTuneModMenu.text(autoTuneMode.summary)})).setSaveConsumer(autoTuneMode -> {
            autoTuneModeArray[0] = autoTuneMode;
        }).build());
        configCategory.addEntry((AbstractConfigListEntry)configEntryBuilder.startBooleanToggle(PlainCraftAutoTuneModMenu.text("\u5199\u5165\u5907\u4efd"), blArray2[0]).setDefaultValue(true).setTooltip(new Component[]{PlainCraftAutoTuneModMenu.text("\u5f00\u542f\u540e\u6539\u914d\u7f6e\u524d\u4f1a\u5728 config/codex-backups \u4e0b\u4fdd\u5b58\u5907\u4efd\u3002")}).setSaveConsumer(bl -> {
            blArray[0] = bl;
        }).build());
        if (targets.ctov()) {
            configCategory.addEntry((AbstractConfigListEntry)configEntryBuilder.startBooleanToggle(PlainCraftAutoTuneModMenu.text("\u4fdd\u7559 CTOV \u5927\u578b\u6751\u5e84"), blArray3[0]).setDefaultValue(true).setTooltip(new Component[]{PlainCraftAutoTuneModMenu.text("\u5f00\u542f\u540e AutoTune \u4e0d\u4f1a\u4e3a\u4e86\u964d\u538b\u76f4\u63a5\u5173\u95ed\u5927\u578b\u6751\u5e84\uff0c\u53ea\u505a\u66f4\u6e29\u548c\u7684\u517c\u5bb9\u5904\u7406\u3002")}).setSaveConsumer(bl -> {
                blArray[0] = bl;
            }).build());
        }
        configCategory.addEntry((AbstractConfigListEntry)configEntryBuilder.startBooleanToggle(PlainCraftAutoTuneModMenu.text("\u542f\u7528\u9ad8\u7ea7\u53c2\u6570\u8986\u76d6"), blArray4[0]).setDefaultValue(false).setTooltip(new Component[]{PlainCraftAutoTuneModMenu.text("\u5173\u95ed\u65f6\u4f7f\u7528\u786c\u4ef6\u81ea\u52a8\u6863\u4f4d\uff1b\u5f00\u542f\u540e\u4e0b\u65b9\u8be6\u7ec6\u53c2\u6570\u4f1a\u8986\u76d6\u81ea\u52a8\u8ba1\u7b97\u503c\u3002")}).setSaveConsumer(bl -> {
            blArray[0] = bl;
        }).build());
        if (targets.c2me()) {
            subCategoryBuilder = configEntryBuilder.startSubCategory(PlainCraftAutoTuneModMenu.text("C2ME/OpenCL")).setExpanded(false);
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "C2ME \u7ebf\u7a0b\u4f18\u5148\u7ea7", nArray4, 4, 1, 10, "\u5bf9\u5e94 c2me.toml \u7684 threadPoolPriority\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "globalExecutorParallelism", nArray5, 5, 1, 64, "C2ME \u5168\u5c40\u6267\u884c\u5668\u7ebf\u7a0b\u6570\uff0cCPU \u6ee1\u8f7d\u65f6\u4f18\u5148\u964d\u4f4e\u8fd9\u91cc\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "maxViewDistance", nArray6, 48, 16, 256, "C2ME \u5141\u8bb8\u7684\u6700\u5927\u89c6\u8ddd\u4e0a\u9650\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "maxConcurrentChunkLoads", nArray7, 32, 4, 256, "\u65e0 tick \u533a\u5757\u5e76\u53d1\u52a0\u8f7d\u6570\u91cf\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "chunkSendingSpeedMultiplierPercentage", nArray8, 175, 50, 500, "\u533a\u5757\u53d1\u9001\u901f\u5ea6\u500d\u7387\u767e\u5206\u6bd4\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "midTickChunkTasksInterval", nArray9, 150000, 25000, 500000, "\u4e3b\u7ebf\u7a0b\u4e2d\u9014\u6267\u884c\u533a\u5757\u4efb\u52a1\u7684\u95f4\u9694\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "OpenCL \u6bcf\u8bbe\u5907\u4efb\u52a1\u6570", nArray10, 64, 4, 256, "GPU OpenCL \u53ef\u540c\u65f6\u6392\u961f\u7684\u4efb\u52a1\u6570\u91cf\u3002");
            PlainCraftAutoTuneModMenu.addBoolean(subCategoryBuilder, configEntryBuilder, "OpenCL \u4f4e\u4f18\u5148\u7ea7\u961f\u5217", blArray5, true, "\u964d\u4f4e GPU \u4efb\u52a1\u5bf9\u6e32\u67d3\u7684\u62a2\u5360\u3002");
            PlainCraftAutoTuneModMenu.addBoolean(subCategoryBuilder, configEntryBuilder, "\u5141\u8bb8 GPU \u8bbe\u5907", blArray6, true, "\u5173\u95ed\u540e C2ME OpenCL \u4e0d\u4f1a\u4f7f\u7528\u72ec\u663e/\u6838\u663e\u8bbe\u5907\u3002");
            PlainCraftAutoTuneModMenu.addBoolean(subCategoryBuilder, configEntryBuilder, "OpenCL \u5c0f\u6279\u6b21", blArray7, false, "\u66f4\u7a33\u4f46\u5cf0\u503c\u901f\u5ea6\u7565\u4f4e\u3002");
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
                PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Voxy \u670d\u52a1\u7ebf\u7a0b", nArray17, 2, 1, 32, "voxy-config.json \u7684 service_threads\u3002");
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
            PlainCraftAutoTuneModMenu.addBoolean(subCategoryBuilder, configEntryBuilder, "\u52a0\u8f7d\u65b0\u533a\u5757", blArray9, true, "\u5bf9\u5e94 default.cfg \u7684 load_new_chunks\u3002");
            PlainCraftAutoTuneModMenu.addBoolean(subCategoryBuilder, configEntryBuilder, "\u66f4\u65b0\u5df2\u52a0\u8f7d\u533a\u5757", blArray10, true, "\u5bf9\u5e94 default.cfg \u7684 update_chunks\u3002");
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
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Chunky maxWorkingCount", nArray11, 192, 16, 2048, "\u9884\u751f\u6210\u671f\u95f4\u5199\u5165 chunky.maxWorkingCount \u7684\u503c\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Chunky \u65f6 C2ME \u7ebf\u7a0b\u6570", nArray12, 5, 1, 64, "\u9884\u751f\u6210\u671f\u95f4\u964d\u4f4e\u6216\u63d0\u9ad8 C2ME globalExecutorParallelism\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "Chunky \u65f6 OpenCL \u4efb\u52a1\u6570", nArray13, 64, 4, 256, "\u9884\u751f\u6210\u671f\u95f4 OpenCL \u6bcf\u8bbe\u5907\u4efb\u52a1\u6570\u3002");
            PlainCraftAutoTuneModMenu.addBoolean(subCategoryBuilder, configEntryBuilder, "Chunky \u65f6 OpenCL \u5c0f\u6279\u6b21", blArray8, false, "\u63d0\u9ad8\u7a33\u5b9a\u6027\uff0c\u964d\u4f4e\u5cf0\u503c\u901f\u5ea6\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u5f00\u5c40\u5de5\u4f5c\u6570", nArray32, 96, 16, 2048, "plaincraft-chunky-autogen \u7684 startupWorkingCount\u3002");
            PlainCraftAutoTuneModMenu.addInt(subCategoryBuilder, configEntryBuilder, "\u5e38\u89c4\u5de5\u4f5c\u6570", nArray33, 64, 16, 2048, "plaincraft-chunky-autogen \u7684 steadyWorkingCount\u3002");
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

    private static void addBoolean(SubCategoryBuilder subCategoryBuilder, ConfigEntryBuilder configEntryBuilder, String string, boolean[] blArray, boolean bl2, String string2) {
        subCategoryBuilder.add((AbstractConfigListEntry)configEntryBuilder.startBooleanToggle(PlainCraftAutoTuneModMenu.text(string), blArray[0]).setDefaultValue(bl2).setTooltip(new Component[]{PlainCraftAutoTuneModMenu.text(string2)}).setSaveConsumer(bl -> {
            blArray[0] = bl;
        }).build());
    }

    private static void addInt(SubCategoryBuilder subCategoryBuilder, ConfigEntryBuilder configEntryBuilder, String string, int[] nArray, int n2, int n3, int n4, String string2) {
        subCategoryBuilder.add((AbstractConfigListEntry)configEntryBuilder.startIntField(PlainCraftAutoTuneModMenu.text(string), nArray[0]).setDefaultValue(n2).setMin(0).setMax(n4).setTooltip(new Component[]{PlainCraftAutoTuneModMenu.text(string2)}).setSaveConsumer(n -> {
            nArray[0] = n;
        }).build());
    }

    private static Component text(String string) {
        return Component.literal((String)string);
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static JsonObject readJson(Path path) {
        if (!Files.exists(path, new LinkOption[0])) {
            return new JsonObject();
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(path, StandardCharsets.UTF_8);){
            JsonElement jsonElement = JsonParser.parseReader((Reader)bufferedReader);
            if (jsonElement == null) return new JsonObject();
            if (!jsonElement.isJsonObject()) return new JsonObject();
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            return jsonObject;
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return new JsonObject();
    }

    private static void writeJson(Path path, JsonObject jsonObject) throws IOException {
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path, StandardCharsets.UTF_8, new OpenOption[0]);){
            GSON.toJson((JsonElement)jsonObject, (Appendable)bufferedWriter);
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

    private static void writeProperty(Path path, String string, String string2) throws IOException {
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        String string3 = Files.exists(path, new LinkOption[0]) ? Files.readString(path, StandardCharsets.UTF_8) : "";
        Pattern pattern = Pattern.compile("(?m)^(\\s*" + Pattern.quote(string) + "\\s*=\\s*).*$");
        Matcher matcher = pattern.matcher(string3);
        String string4 = matcher.find() ? matcher.replaceAll("$1" + Matcher.quoteReplacement(string2)) : (String)(string3.isBlank() ? "" : string3.stripTrailing() + System.lineSeparator()) + string + " = " + string2 + System.lineSeparator();
        Files.writeString(path, (CharSequence)string4, StandardCharsets.UTF_8, new OpenOption[0]);
    }

    private static String readString(Path path) {
        try {
            return Files.exists(path, new LinkOption[0]) ? Files.readString(path, StandardCharsets.UTF_8) : "";
        }
        catch (IOException iOException) {
            return "";
        }
    }

    private static JsonObject getObject(JsonObject jsonObject, String string) {
        JsonElement jsonElement = jsonObject.get(string);
        return jsonElement != null && jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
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
        return string3.isBlank() ? bl : Boolean.parseBoolean(string3.trim());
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

    private record Targets(boolean c2me, boolean chunky, boolean voxy, boolean sodium, boolean xaero, boolean chunkLoading, boolean structure, boolean ctov) {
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

    private record Settings(boolean enabled, AutoTuneMode mode, boolean writeBackups, boolean keepCtovLargeVillages, PregenerationMode pregenerationMode, ChunkyAutoGenMode chunkyAutoGenMode, int chunkyAutoGenRadiusChunks, int chunkyAutoGenIntervalMinutes, int chunkyAutoGenMovementThresholdChunks, AdvancedSettings advanced, XaeroSettings xaero, Targets targets) {
        static Settings load(Targets targets) {
            Path path = FabricLoader.getInstance().getConfigDir();
            JsonObject jsonObject = PlainCraftAutoTuneModMenu.readJson(path.resolve("plaincraft-autotune.json"));
            AdvancedSettings advancedSettings = AdvancedSettings.load(path, jsonObject);
            return new Settings(PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "enabled", true), AutoTuneMode.fromKey(PlainCraftAutoTuneModMenu.getString(jsonObject, "mode", "auto")), PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "writeBackups", true), PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "keepCtovLargeVillages", true), PregenerationMode.fromKey(PlainCraftAutoTuneModMenu.getString(jsonObject, "chunkyPregenerationMode", "auto")), ChunkyAutoGenMode.fromKey(PlainCraftAutoTuneModMenu.getString(jsonObject, "chunkyAutoGenMode", "playable")), PlainCraftAutoTuneModMenu.getInt(jsonObject, "chunkyAutoGenRadiusChunks", 64), PlainCraftAutoTuneModMenu.getInt(jsonObject, "chunkyAutoGenIntervalMinutes", 30), PlainCraftAutoTuneModMenu.getInt(jsonObject, "chunkyAutoGenMovementThresholdChunks", 32), advancedSettings, XaeroSettings.load(path), targets);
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

        void save() {
            Path path = FabricLoader.getInstance().getConfigDir();
            Path path2 = path.resolve("plaincraft-autotune.json");
            try {
                Files.createDirectories(path, new FileAttribute[0]);
                JsonObject jsonObject = PlainCraftAutoTuneModMenu.readJson(path2);
                jsonObject.addProperty("enabled", Boolean.valueOf(this.enabled));
                jsonObject.addProperty("mode", this.mode.key);
                jsonObject.addProperty("writeBackups", Boolean.valueOf(this.writeBackups));
                jsonObject.addProperty("keepCtovLargeVillages", Boolean.valueOf(this.keepCtovLargeVillages));
                jsonObject.addProperty("chunkyPregenerationMode", this.pregenerationMode.key);
                jsonObject.addProperty("chunkyAutoGenMode", this.chunkyAutoGenMode.key);
                jsonObject.addProperty("chunkyAutoGenRadiusChunks", (Number)this.chunkyAutoGenRadiusChunks);
                jsonObject.addProperty("chunkyAutoGenIntervalMinutes", (Number)this.chunkyAutoGenIntervalMinutes);
                jsonObject.addProperty("chunkyAutoGenMovementThresholdChunks", (Number)this.chunkyAutoGenMovementThresholdChunks);
                jsonObject.addProperty("advancedOverridesEnabled", Boolean.valueOf(this.advanced.enabled));
                jsonObject.addProperty("description", "PlainCraft AutoTune runs during Fabric preLaunch and writes startup configs from a CPU+GPU+memory profile. Advanced overrides are used only when advancedOverridesEnabled is true.");
                jsonObject.add("advancedOverrides", (JsonElement)this.advanced.toJson());
                PlainCraftAutoTuneModMenu.writeJson(path2, jsonObject);
                if (this.targets.xaero()) {
                    this.xaero.save(path);
                }
                if (this.targets.chunky()) {
                    this.mirrorChunky(path);
                }
            }
            catch (IOException iOException) {
                throw new IllegalStateException("Failed to save PlainCraft AutoTune config", iOException);
            }
        }

        private void mirrorChunky(Path path) throws IOException {
            Path path2 = path.resolve("plaincraft-chunky-autogen.properties");
            Properties properties = PlainCraftAutoTuneModMenu.readProperties(path2);
            properties.setProperty("profile", this.chunkyAutoGenMode.key);
            properties.setProperty("radiusChunks", Integer.toString(this.chunkyAutoGenRadiusChunks));
            properties.setProperty("intervalMinutes", Integer.toString(this.chunkyAutoGenIntervalMinutes));
            properties.setProperty("movementThresholdChunks", Integer.toString(this.chunkyAutoGenMovementThresholdChunks));
            properties.setProperty("startupWorkingCount", Integer.toString(this.advanced.chunkyAutoGenStartupWorkingCount));
            properties.setProperty("steadyWorkingCount", Integer.toString(this.advanced.chunkyAutoGenSteadyWorkingCount));
            properties.setProperty("startupDelaySeconds", Integer.toString(this.advanced.chunkyAutoGenStartupDelaySeconds));
            properties.setProperty("startupRadiusChunks", Integer.toString(this.chunkyAutoGenRadiusChunks));
            JsonObject jsonObject = PlainCraftAutoTuneModMenu.readJson(path.resolve("plaincraft-autotune.json"));
            properties.setProperty("forceLoadExistingChunks", Boolean.toString(PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "chunkyAutoGenForceLoadExistingChunks", true)));
            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path2, StandardCharsets.UTF_8, new OpenOption[0]);){
                bufferedWriter.write("# PlainCraft Chunky AutoGen mirrored by AutoTune\n");
                properties.store(bufferedWriter, null);
            }
        }
    }

    private record AdvancedSettings(boolean enabled, int c2meThreadPriority, int c2meParallelism, int c2meMaxViewDistance, int noTickConcurrentLoads, int chunkSendingSpeedPercent, int midTickChunkTasksInterval, int openclTasksPerDevice, boolean openclLowPriorityQueues, boolean openclAllowGpuDevices, boolean openclUseSmallerBatches, int chunkyMaxWorkingCount, int chunkyC2meParallelism, int chunkyOpenclTasksPerDevice, boolean chunkyUseSmallerBatches, int predictionLoadingSpeedPercent, int predictionArea, int smartChunkLoadingSpeedPercent, int voxyServiceThreads, int voxyGenerationRadius, int voxyMaxQueueSize, int voxyMaxActiveTasks, int sodiumChunkBuilderThreads, int sodiumRenderAhead, int stutterWorkerCount, int stutterThreadPriority, int dynamicMaxRenderDistance, int gameRenderDistance, int gameSimulationDistance, int structureSearchTimeoutSeconds, int mapSearchRadius, int locateSearchRadius, int globalSearchRadius, int chunkyAutoGenStartupWorkingCount, int chunkyAutoGenSteadyWorkingCount, int chunkyAutoGenStartupDelaySeconds) {
        static AdvancedSettings load(Path path, JsonObject jsonObject) {
            JsonObject jsonObject2 = PlainCraftAutoTuneModMenu.getObject(jsonObject, "advancedOverrides");
            String string = PlainCraftAutoTuneModMenu.readString(path.resolve("c2me.toml"));
            JsonObject jsonObject3 = PlainCraftAutoTuneModMenu.readJson(path.resolve("betterchunkloading.json"));
            JsonObject jsonObject4 = PlainCraftAutoTuneModMenu.readJson(path.resolve("voxy-config.json"));
            JsonObject jsonObject5 = PlainCraftAutoTuneModMenu.readJson(path.resolve("voxyworldgenv2.json"));
            JsonObject jsonObject6 = PlainCraftAutoTuneModMenu.readJson(path.resolve("sodium-options.json"));
            JsonObject jsonObject7 = PlainCraftAutoTuneModMenu.readJson(path.resolve("stutterfix-config.json"));
            JsonObject jsonObject8 = PlainCraftAutoTuneModMenu.readJson(path.resolve("dynamicrenderdistance.json"));
            JsonObject jsonObject9 = PlainCraftAutoTuneModMenu.readJson(path.resolve("structureessentials.json"));
            return new AdvancedSettings(PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "advancedOverridesEnabled", false), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "c2meThreadPriority", PlainCraftAutoTuneModMenu.getTomlInt(string, "threadPoolPriority", 4)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "c2meParallelism", PlainCraftAutoTuneModMenu.getTomlInt(string, "globalExecutorParallelism", 5)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "c2meMaxViewDistance", PlainCraftAutoTuneModMenu.getTomlInt(string, "maxViewDistance", 48)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "noTickConcurrentLoads", PlainCraftAutoTuneModMenu.getTomlInt(string, "maxConcurrentChunkLoads", 32)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "chunkSendingSpeedPercent", PlainCraftAutoTuneModMenu.getTomlInt(string, "chunkSendingSpeedMultiplierPercentage", 175)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "midTickChunkTasksInterval", PlainCraftAutoTuneModMenu.getTomlInt(string, "midTickChunkTasksInterval", 150000)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "openclTasksPerDevice", PlainCraftAutoTuneModMenu.getTomlInt(string, "maxConcurrentTasksPerDevice", 64)), PlainCraftAutoTuneModMenu.getBoolean(jsonObject2, "openclLowPriorityQueues", PlainCraftAutoTuneModMenu.getTomlBoolean(string, "lowPriorityQueues", true)), PlainCraftAutoTuneModMenu.getBoolean(jsonObject2, "openclAllowGpuDevices", PlainCraftAutoTuneModMenu.getTomlBoolean(string, "allowGPUDevices", true)), PlainCraftAutoTuneModMenu.getBoolean(jsonObject2, "openclUseSmallerBatches", PlainCraftAutoTuneModMenu.getTomlBoolean(string, "useSmallerBatches", false)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "chunkyMaxWorkingCount", PlainCraftAutoTuneModMenu.getInt(jsonObject, "lastChunkyMaxWorkingCount", 192)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "chunkyC2meParallelism", PlainCraftAutoTuneModMenu.getInt(jsonObject, "lastChunkyC2meParallelism", 5)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "chunkyOpenclTasksPerDevice", PlainCraftAutoTuneModMenu.getInt(jsonObject, "lastChunkyOpenclTasksPerDevice", 64)), PlainCraftAutoTuneModMenu.getBoolean(jsonObject2, "chunkyUseSmallerBatches", PlainCraftAutoTuneModMenu.getBoolean(jsonObject, "lastChunkyUseSmallerBatches", false)), PlainCraftAutoTuneModMenu.percent(PlainCraftAutoTuneModMenu.getDouble(jsonObject2, "predictionLoadingSpeed", PlainCraftAutoTuneModMenu.getNestedDouble(jsonObject3, 0.9, "predictionLoadingSpeed", "predictionLoadingSpeed"))), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "predictionArea", PlainCraftAutoTuneModMenu.getNestedInt(jsonObject3, 6, "predictionarea", "predictionarea")), PlainCraftAutoTuneModMenu.percent(PlainCraftAutoTuneModMenu.getDouble(jsonObject2, "smartChunkLoadingSpeed", PlainCraftAutoTuneModMenu.getNestedDouble(jsonObject3, 0.9, "smartChunkLoadingSpeed", "smartChunkLoadingSpeed"))), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "voxyServiceThreads", PlainCraftAutoTuneModMenu.getInt(jsonObject4, "service_threads", 2)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "voxyGenerationRadius", PlainCraftAutoTuneModMenu.getInt(jsonObject5, "generationRadius", 80)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "voxyMaxQueueSize", PlainCraftAutoTuneModMenu.getInt(jsonObject5, "maxQueueSize", 2500)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "voxyMaxActiveTasks", PlainCraftAutoTuneModMenu.getInt(jsonObject5, "maxActiveTasks", 2)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "sodiumChunkBuilderThreads", PlainCraftAutoTuneModMenu.getNestedInt(jsonObject6, 3, "performance", "chunk_builder_threads")), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "sodiumRenderAhead", PlainCraftAutoTuneModMenu.getNestedInt(jsonObject6, 1, "advanced", "cpu_render_ahead_limit")), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "stutterWorkerCount", PlainCraftAutoTuneModMenu.getInt(jsonObject7, "main_worker_executor_count", 5)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "stutterThreadPriority", PlainCraftAutoTuneModMenu.getInt(jsonObject7, "render_thread_priority", 6)), 8, 8, PlainCraftAutoTuneModMenu.getInt(jsonObject2, "gameSimulationDistance", 8), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "structureSearchTimeoutSeconds", PlainCraftAutoTuneModMenu.getNestedInt(jsonObject9, 12, "structureSearchTimeout", "structureSearchTimeout")), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "mapSearchRadius", PlainCraftAutoTuneModMenu.getNestedInt(jsonObject9, 20, "mapSearchRadius", "mapSearchRadius")), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "locateSearchRadius", PlainCraftAutoTuneModMenu.getNestedInt(jsonObject9, 40, "locateSearchRadius", "locateSearchRadius")), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "globalSearchRadius", PlainCraftAutoTuneModMenu.getNestedInt(jsonObject9, 32, "globalSearchRadius", "globalSearchRadius")), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "chunkyAutoGenStartupWorkingCount", PlainCraftAutoTuneModMenu.getInt(jsonObject, "lastChunkyAutoGenStartupWorkingCount", 96)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "chunkyAutoGenSteadyWorkingCount", PlainCraftAutoTuneModMenu.getInt(jsonObject, "lastChunkyAutoGenSteadyWorkingCount", 64)), PlainCraftAutoTuneModMenu.getInt(jsonObject2, "chunkyAutoGenStartupDelaySeconds", 45));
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
            jsonObject.addProperty("voxyServiceThreads", (Number)8);
            jsonObject.addProperty("voxyGenerationRadius", (Number)this.voxyGenerationRadius);
            jsonObject.addProperty("voxyMaxQueueSize", (Number)this.voxyMaxQueueSize);
            jsonObject.addProperty("voxyMaxActiveTasks", (Number)this.voxyMaxActiveTasks);
            jsonObject.addProperty("sodiumChunkBuilderThreads", (Number)16);
            jsonObject.addProperty("sodiumRenderAhead", (Number)this.sodiumRenderAhead);
            jsonObject.addProperty("stutterWorkerCount", (Number)16);
            jsonObject.addProperty("stutterThreadPriority", (Number)10);
            jsonObject.addProperty("dynamicMaxRenderDistance", (Number)6);
            jsonObject.addProperty("gameRenderDistance", (Number)6);
            jsonObject.addProperty("gameSimulationDistance", (Number)6);
            jsonObject.addProperty("structureSearchTimeoutSeconds", (Number)this.structureSearchTimeoutSeconds);
            jsonObject.addProperty("mapSearchRadius", (Number)this.mapSearchRadius);
            jsonObject.addProperty("locateSearchRadius", (Number)this.locateSearchRadius);
            jsonObject.addProperty("globalSearchRadius", (Number)this.globalSearchRadius);
            jsonObject.addProperty("chunkyAutoGenStartupWorkingCount", (Number)this.chunkyAutoGenStartupWorkingCount);
            jsonObject.addProperty("chunkyAutoGenSteadyWorkingCount", (Number)this.chunkyAutoGenSteadyWorkingCount);
            jsonObject.addProperty("chunkyAutoGenStartupDelaySeconds", (Number)this.chunkyAutoGenStartupDelaySeconds);
            return jsonObject;
        }

        public int voxyServiceThreads() {
            return 8;
        }

        public int sodiumChunkBuilderThreads() {
            return 16;
        }

        public int stutterWorkerCount() {
            return 16;
        }

        public int stutterThreadPriority() {
            return 10;
        }

        public int dynamicMaxRenderDistance() {
            return 6;
        }

        public int gameRenderDistance() {
            return 6;
        }

        public int gameSimulationDistance() {
            return 6;
        }
    }

    private record XaeroSettings(int maxLoadedRegions, boolean loadNewChunks, boolean updateChunks) {
        static XaeroSettings load(Path path) {
            Properties properties = PlainCraftAutoTuneModMenu.readProperties(path.resolve("xaero").resolve("world-map").resolve("client.cfg"));
            Properties properties2 = PlainCraftAutoTuneModMenu.readProperties(path.resolve("xaero").resolve("world-map").resolve("profiles").resolve("default.cfg"));
            return new XaeroSettings(PlainCraftAutoTuneModMenu.getInt(properties, "max_loaded_regions", 150), PlainCraftAutoTuneModMenu.getBoolean(properties2, "load_new_chunks", true), PlainCraftAutoTuneModMenu.getBoolean(properties2, "update_chunks", true));
        }

        void save(Path path) throws IOException {
            PlainCraftAutoTuneModMenu.writeProperty(path.resolve("xaero").resolve("world-map").resolve("client.cfg"), "max_loaded_regions", Integer.toString(this.maxLoadedRegions));
            PlainCraftAutoTuneModMenu.writeProperty(path.resolve("xaero").resolve("world-map").resolve("profiles").resolve("default.cfg"), "load_new_chunks", Boolean.toString(this.loadNewChunks));
            PlainCraftAutoTuneModMenu.writeProperty(path.resolve("xaero").resolve("world-map").resolve("profiles").resolve("default.cfg"), "update_chunks", Boolean.toString(this.updateChunks));
        }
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
