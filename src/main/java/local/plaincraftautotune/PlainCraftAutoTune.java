/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.fabricmc.loader.api.FabricLoader
 *  net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
 */
package local.plaincraftautotune;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import local.plaincraftautotune.GenerationHardwareCaps;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class PlainCraftAutoTune
implements PreLaunchEntrypoint {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneId.systemDefault());
    private static final int FIXED_PLAYER_VIEW_DISTANCE = 8;

    public void onPreLaunch() {
        try {
            new Runner().run();
        }
        catch (Throwable throwable) {
            System.err.println("[PlainCraft AutoTune] Failed to apply startup tuning; continuing without changes.");
            throwable.printStackTrace();
        }
    }

    private static Profile selectProfile(String string, Hardware hardware) {
        int n;
        String string2;
        switch (string2 = string.toLowerCase(Locale.ROOT)) {
            case "legacy": {
                int n2 = 0;
                break;
            }
            case "low": {
                int n2 = 1;
                break;
            }
            case "balanced": {
                int n2 = 2;
                break;
            }
            case "high": {
                int n2 = 3;
                break;
            }
            case "extreme": {
                int n2 = 4;
                break;
            }
            default: {
                int n2 = n = -1;
            }
        }
        if (n >= 0) {
            return Profile.fromTier(n, hardware);
        }
        int n3 = PlainCraftAutoTune.estimateCpuTier(hardware);
        int n4 = PlainCraftAutoTune.estimateMemoryTier(hardware);
        int n5 = hardware.bestGpuTier();
        int n6 = Math.min(n3, n4);
        if (n5 <= 0) {
            n6 = Math.min(n6, 0);
        } else if (n5 == 1) {
            n6 = Math.min(n6, 1);
        } else if (n5 == 2) {
            n6 = Math.min(n6, 2);
        }
        if (hardware.laptopLikely && n6 >= 3) {
            --n6;
        }
        if (hardware.modCount >= 500 && hardware.logicalProcessors <= 12) {
            n6 = Math.min(n6, 1);
        } else if (hardware.modCount >= 500 && hardware.logicalProcessors <= 16 && n6 >= 3) {
            --n6;
        }
        if (hardware.bestGpuIntegrated() && n6 > 2) {
            n6 = 2;
        }
        if (hardware.maxHeapMb > 0L && hardware.maxHeapMb < 4096L) {
            n6 = 0;
        } else if (hardware.maxHeapMb > 0L && hardware.maxHeapMb < 6144L) {
            n6 = Math.min(n6, 1);
        }
        return Profile.fromTier(PlainCraftAutoTune.clamp(n6, 0, 4), hardware);
    }

    private static int estimateCpuTier(Hardware hardware) {
        int n;
        int n2 = hardware.logicalProcessors;
        int n3 = n2 <= 2 ? 0 : (n2 <= 4 ? 1 : (n2 < 12 ? 2 : (n2 < 20 ? 3 : 4)));
        String string = hardware.cpuName.toLowerCase(Locale.ROOT);
        if (PlainCraftAutoTune.containsAny(string, "celeron", "pentium", "atom", "a4-", "a6-", "a8-", "a10-", "athlon silver", "athlon 3000g")) {
            n3 = Math.min(n3, 1);
        }
        if (PlainCraftAutoTune.containsAny(string, "fx-", "phenom", "core2", "core 2", "athlon ii")) {
            n3 = Math.min(n3, 1);
        }
        if (string.contains("ryzen")) {
            n = PlainCraftAutoTune.firstNumberAfter(string, "ryzen\\s+[3579]\\s+");
            if (n >= 7000) {
                n3 = Math.max(n3, 3);
            } else if (n >= 5000) {
                n3 = Math.max(n3, 3);
            } else if (n >= 3000) {
                n3 = hardware.physicalCores > 8 ? Math.max(n3, 2) : Math.min(n3, 2);
            } else if (n > 0) {
                n3 = Math.min(n3, 2);
            }
        }
        if ((n = PlainCraftAutoTune.firstNumberAfter(string, "i[3579][- ]")) > 0) {
            int n4;
            int n5 = n4 = n >= 10000 ? n / 1000 : n / 100;
            if (n4 <= 4) {
                n3 = Math.min(n3, 1);
            } else if (n4 <= 7) {
                n3 = Math.min(n3, 2);
            } else if (n4 >= 12) {
                n3 = Math.max(n3, Math.min(4, n3 + 1));
            }
        }
        if (string.contains("core ultra")) {
            n3 = Math.max(n3, 3);
        }
        if (string.contains("apple m4") || string.contains("apple m3")) {
            n3 = Math.max(n3, 3);
        } else if (string.contains("apple m2") || string.contains("apple m1")) {
            n3 = Math.max(n3, 2);
        }
        return PlainCraftAutoTune.clamp(n3, 0, 4);
    }

    private static int estimateMemoryTier(Hardware hardware) {
        long l = hardware.totalPhysicalMemoryMb;
        long l2 = hardware.maxHeapMb;
        int n = 4;
        if (l > 0L) {
            if (l < 8192L) {
                n = 0;
            } else if (l < 12288L) {
                n = 1;
            } else if (l < 24576L) {
                n = 2;
            } else if (l < 49152L) {
                n = 3;
            }
        }
        if (l2 > 0L) {
            int n2 = l2 < 4096L ? 0 : (l2 < 6144L ? 1 : (l2 < 10240L ? 2 : (l2 < 14336L ? 3 : 4)));
            n = Math.min(n, n2);
        }
        return PlainCraftAutoTune.clamp(n, 0, 4);
    }

    private static boolean getBoolean(JsonObject jsonObject, String string, boolean bl) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return bl;
        }
        try {
            return jsonElement.getAsBoolean();
        }
        catch (RuntimeException runtimeException) {
            return bl;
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
        catch (RuntimeException runtimeException) {
            return string2;
        }
    }

    private static String getString(JsonObject jsonObject, String string) {
        return PlainCraftAutoTune.getString(jsonObject, string, "");
    }

    private static int getInt(JsonObject jsonObject, String string, int n) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return n;
        }
        try {
            return jsonElement.getAsInt();
        }
        catch (RuntimeException runtimeException) {
            return n;
        }
    }

    private static long getLong(JsonObject jsonObject, String string, long l) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return l;
        }
        try {
            return jsonElement.getAsLong();
        }
        catch (RuntimeException runtimeException) {
            return l;
        }
    }

    private static JsonObject asObject(JsonElement jsonElement) {
        return jsonElement != null && jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
    }

    private static JsonArray asArray(JsonElement jsonElement) {
        JsonArray jsonArray = new JsonArray();
        if (jsonElement == null || jsonElement.isJsonNull()) {
            return jsonArray;
        }
        if (jsonElement.isJsonArray()) {
            return jsonElement.getAsJsonArray();
        }
        jsonArray.add(jsonElement);
        return jsonArray;
    }

    private static boolean hasLaptopChassis(JsonArray jsonArray) {
        for (JsonElement jsonElement : jsonArray) {
            int n;
            if (!jsonElement.isJsonPrimitive()) continue;
            try {
                n = jsonElement.getAsInt();
            }
            catch (RuntimeException runtimeException) {
                continue;
            }
            if (n != 8 && n != 9 && n != 10 && n != 14 && n != 30 && n != 31 && n != 32) continue;
            return true;
        }
        return false;
    }

    private static String runCommand(long l, String ... stringArray) {
        try {
            Process process = new ProcessBuilder(stringArray).redirectErrorStream(true).start();
            if (!process.waitFor(l, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                return "";
            }
            return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
        catch (IOException iOException) {
            return "";
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return "";
        }
    }

    private static int parsePositiveInt(String string, int n) {
        try {
            int n2 = Integer.parseInt(string.trim());
            return n2 > 0 ? n2 : n;
        }
        catch (RuntimeException runtimeException) {
            return n;
        }
    }

    private static long parseVramMb(String string) {
        if (string == null || string.isBlank()) {
            return -1L;
        }
        Matcher matcher = Pattern.compile("(\\d+)").matcher(string);
        if (!matcher.find()) {
            return -1L;
        }
        long l = Long.parseLong(matcher.group(1));
        String string2 = string.toLowerCase(Locale.ROOT);
        if (string2.contains("gb")) {
            return l * 1024L;
        }
        return l;
    }

    private static int firstNumberAfter(String string, String string2) {
        Matcher matcher = Pattern.compile(string2 + "\\s*-?\\s*(\\d{3,5})").matcher(string);
        if (!matcher.find()) {
            return -1;
        }
        return PlainCraftAutoTune.parsePositiveInt(matcher.group(1), -1);
    }

    private static boolean containsAny(String string, String ... stringArray) {
        for (String string2 : stringArray) {
            if (!string.contains(string2)) continue;
            return true;
        }
        return false;
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static final class Runner {
        private final FabricLoader loader = FabricLoader.getInstance();
        private final Path configDir = this.loader.getConfigDir();
        private final Path backupDir = this.configDir.resolve("codex-backups");

        private Runner() {
        }

        void run() throws IOException {
            Files.createDirectories(this.configDir, new FileAttribute[0]);
            Files.createDirectories(this.backupDir, new FileAttribute[0]);
            Path path = this.configDir.resolve("plaincraft-autotune.json");
            JsonObject jsonObject = this.loadSelfConfig(path);
            if (!PlainCraftAutoTune.getBoolean(jsonObject, "enabled", true)) {
                System.out.println("[PlainCraft AutoTune] Disabled by config.");
                this.log("Disabled by config.");
                return;
            }
            Hardware hardware = Hardware.detect(this.loader);
            Profile profile = this.applyProfileOverrides(PlainCraftAutoTune.selectProfile(PlainCraftAutoTune.getString(jsonObject, "mode", "auto"), hardware), jsonObject);
            boolean bl = PlainCraftAutoTune.getBoolean(jsonObject, "keepCtovLargeVillages", true);
            boolean bl2 = PlainCraftAutoTune.getBoolean(jsonObject, "writeBackups", true);
            ChunkyPregenerationPlan chunkyPregenerationPlan = this.planChunkyPregeneration(PlainCraftAutoTune.getString(jsonObject, "chunkyPregenerationMode", "auto"), jsonObject, profile, hardware);
            ChunkyAutoGenPlan chunkyAutoGenPlan = this.planChunkyAutoGen(this.resolveChunkyAutoGenMode(jsonObject), jsonObject, hardware);
            ArrayList<String> arrayList = new ArrayList<String>();
            this.applyChunkyPregeneration(chunkyPregenerationPlan);
            this.tuneC2me(profile, chunkyPregenerationPlan, bl2, arrayList);
            this.tuneChunkyAutoGen(chunkyAutoGenPlan, bl2, arrayList);
            this.tuneBetterChunkLoading(profile, bl2, arrayList);
            this.tuneVoxy(profile, bl2, arrayList);
            this.tuneSodium(profile, bl2, arrayList);
            this.tuneStutterFix(profile, bl2, arrayList);
            this.tuneDynamicRenderDistance(profile, bl2, arrayList);
            this.tuneMinecraftOptions(profile, bl2, arrayList);
            this.tuneStructureEssentials(profile, bl2, arrayList);
            this.tuneStructureLayoutOptimizer(bl2, arrayList);
            this.tuneLightingAndAuxiliaryThreads(profile, bl2, arrayList);
            this.tuneRenderAndParticleBudgets(profile, bl2, arrayList);
            this.tuneSoundPhysics(profile, bl2, arrayList);
            this.tuneXaeroWorldMap(profile, bl2, arrayList);
            if (bl) {
                this.keepCtovLargeVillages(bl2, arrayList);
            }
            jsonObject.add("lastDetectedHardware", (JsonElement)hardware.toJson());
            jsonObject.addProperty("lastProfile", profile.name);
            jsonObject.addProperty("lastChunkyPregenerationRequestedMode", chunkyPregenerationPlan.requestedMode());
            jsonObject.addProperty("lastChunkyPregenerationMode", chunkyPregenerationPlan.effectiveMode());
            jsonObject.addProperty("lastChunkyPresent", Boolean.valueOf(chunkyPregenerationPlan.chunkyLoaded()));
            jsonObject.addProperty("lastChunkyMaxWorkingCount", (Number)chunkyPregenerationPlan.maxWorkingCount());
            jsonObject.addProperty("lastChunkyC2meParallelism", (Number)chunkyPregenerationPlan.effectiveC2meParallelism());
            jsonObject.addProperty("lastChunkyOpenclTasksPerDevice", (Number)chunkyPregenerationPlan.effectiveOpenclTasksPerDevice());
            jsonObject.addProperty("lastChunkyUseSmallerBatches", Boolean.valueOf(chunkyPregenerationPlan.effectiveOpenclUseSmallerBatches()));
            jsonObject.addProperty("lastChunkyAutoGenMode", chunkyAutoGenPlan.effectiveMode());
            jsonObject.addProperty("lastChunkyAutoGenStartupWorkingCount", (Number)chunkyAutoGenPlan.startupWorkingCount());
            jsonObject.addProperty("lastChunkyAutoGenSteadyWorkingCount", (Number)chunkyAutoGenPlan.steadyWorkingCount());
            jsonObject.addProperty("lastChunkyAutoGenStartupRadiusChunks", (Number)chunkyAutoGenPlan.startupRadiusChunks());
            jsonObject.addProperty("lastAppliedAt", Instant.now().toString());
            JsonArray jsonArray = new JsonArray();
            for (String string : arrayList) {
                jsonArray.add(string);
            }
            jsonObject.add("lastChangedFiles", (JsonElement)jsonArray);
            this.writeJson(path, jsonObject, false);
            System.out.printf(Locale.ROOT, "[PlainCraft AutoTune] Applied %s profile. cpu='%s', logical=%d, heap=%d MiB, memory=%d MiB, gpu='%s', gpuTier=%d, laptop=%s, mods=%d. Changed %d files.%n", profile.name, hardware.cpuName, hardware.logicalProcessors, hardware.maxHeapMb, hardware.totalPhysicalMemoryMb, hardware.bestGpuName(), hardware.bestGpuTier(), hardware.laptopLikely, hardware.modCount, arrayList.size());
            this.log(String.format(Locale.ROOT, "Applied %s profile. cpu='%s', logical=%d, heap=%d MiB, memory=%d MiB, gpu='%s', gpuTier=%d, laptop=%s, mods=%d. Chunky mode=%s, maxWorkingCount=%d, c2meParallelism=%d, openclTasks=%d, smallerBatches=%s. Changed files: %s", profile.name, hardware.cpuName, hardware.logicalProcessors, hardware.maxHeapMb, hardware.totalPhysicalMemoryMb, hardware.bestGpuName(), hardware.bestGpuTier(), hardware.laptopLikely, hardware.modCount, chunkyPregenerationPlan.effectiveMode(), chunkyPregenerationPlan.maxWorkingCount(), chunkyPregenerationPlan.effectiveC2meParallelism(), chunkyPregenerationPlan.effectiveOpenclTasksPerDevice(), chunkyPregenerationPlan.effectiveOpenclUseSmallerBatches(), arrayList));
        }

        private void tuneC2me(Profile profile, ChunkyPregenerationPlan chunkyPregenerationPlan, boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("c2me.toml");
            int n = chunkyPregenerationPlan.enabled() ? chunkyPregenerationPlan.effectiveC2meParallelism() : profile.c2meParallelism;
            int n2 = chunkyPregenerationPlan.enabled() ? chunkyPregenerationPlan.effectiveOpenclTasksPerDevice() : profile.openclTasksPerDevice;
            boolean bl2 = chunkyPregenerationPlan.enabled() ? chunkyPregenerationPlan.effectiveOpenclUseSmallerBatches() : profile.openclUseSmallerBatches;
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("threadPoolPriority", Integer.toString(profile.c2meThreadPriority));
            linkedHashMap.put("globalExecutorParallelism", Integer.toString(n));
            linkedHashMap.put("maxViewDistance", Integer.toString(profile.c2meMaxViewDistance));
            linkedHashMap.put("maxConcurrentChunkLoads", Integer.toString(24));
            linkedHashMap.put("chunkSendingSpeedMultiplierPercentage", Integer.toString(profile.chunkSendingSpeedPercent));
            linkedHashMap.put("midTickChunkTasksInterval", Integer.toString(profile.midTickChunkTasksInterval));
            linkedHashMap.put("maxConcurrentTasksPerDevice", Integer.toString(n2));
            linkedHashMap.put("lowPriorityQueues", Boolean.toString(profile.openclLowPriorityQueues));
            linkedHashMap.put("allowCPUDevices", "false");
            linkedHashMap.put("allowGPUDevices", Boolean.toString(profile.openclAllowGpuDevices));
            linkedHashMap.put("useSmallerBatches", Boolean.toString(bl2));
            this.replaceTomlValues(path, linkedHashMap, bl, list);
        }

        private ChunkyPregenerationPlan planChunkyPregeneration(String string, JsonObject jsonObject, Profile profile, Hardware hardware) {
            boolean bl;
            String string2;
            String string3 = string2 = string == null ? "auto" : string.trim().toLowerCase(Locale.ROOT);
            if (!(string2.equals("auto") || string2.equals("off") || string2.equals("safe") || string2.equals("fast") || string2.equals("max"))) {
                string2 = "auto";
            }
            if (!(bl = this.loader.isModLoaded("chunky")) || string2.equals("off")) {
                return new ChunkyPregenerationPlan(string2, bl ? "off" : "not-loaded", bl, false, 0, profile.c2meParallelism, profile.openclTasksPerDevice, profile.openclUseSmallerBatches);
            }
            String string4 = string2.equals("auto") ? "safe" : string2;
            int n = this.planChunkyMaxWorkingCount(string4, hardware);
            int n2 = this.planChunkyC2meParallelism(string4, profile, hardware);
            int n3 = this.planChunkyOpenclTasks(string4, profile, hardware);
            boolean bl2 = this.planChunkyUseSmallerBatches(profile, hardware);
            JsonObject jsonObject2 = Runner.advancedOverrides(jsonObject);
            if (Runner.advancedOverridesEnabled(jsonObject)) {
                n = Runner.overrideInt(jsonObject2, "chunkyMaxWorkingCount", n, 16, 2048);
                n2 = Runner.overrideInt(jsonObject2, "chunkyC2meParallelism", n2, 1, Math.max(1, hardware.logicalProcessors - 1));
                n3 = Runner.overrideInt(jsonObject2, "chunkyOpenclTasksPerDevice", n3, 4, 256);
                bl2 = Runner.overrideBoolean(jsonObject2, "chunkyUseSmallerBatches", bl2);
            }
            return new ChunkyPregenerationPlan(string2, string4, true, true, n, n2, n3, bl2);
        }

        private void applyChunkyPregeneration(ChunkyPregenerationPlan chunkyPregenerationPlan) {
            if (!chunkyPregenerationPlan.enabled()) {
                this.log(String.format(Locale.ROOT, "Chunky pregeneration tuning skipped: mode=%s, chunkyLoaded=%s.", chunkyPregenerationPlan.effectiveMode(), chunkyPregenerationPlan.chunkyLoaded()));
                return;
            }
            System.setProperty("chunky.maxWorkingCount", Integer.toString(chunkyPregenerationPlan.maxWorkingCount()));
            String string = String.format(Locale.ROOT, "Chunky pregeneration tuning: requested=%s, effective=%s, maxWorkingCount=%d, c2meParallelism=%d, openclTasks=%d, smallerBatches=%s.", chunkyPregenerationPlan.requestedMode(), chunkyPregenerationPlan.effectiveMode(), chunkyPregenerationPlan.maxWorkingCount(), chunkyPregenerationPlan.effectiveC2meParallelism(), chunkyPregenerationPlan.effectiveOpenclTasksPerDevice(), chunkyPregenerationPlan.effectiveOpenclUseSmallerBatches());
            System.out.println("[PlainCraft AutoTune] " + string);
            this.log(string);
        }

        private String resolveChunkyAutoGenMode(JsonObject jsonObject) {
            String string = this.readBundledChunkyAutoGenMode();
            if (!string.isBlank()) {
                return string;
            }
            return PlainCraftAutoTune.getString(jsonObject, "chunkyAutoGenMode", "playable");
        }

        /*
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        private String readBundledChunkyAutoGenMode() {
            try (InputStream inputStream = PlainCraftAutoTune.class.getClassLoader().getResourceAsStream("plaincraft-autotune-chunky-autogen-mode.txt");){
                if (inputStream == null) {
                    String string2 = "";
                    return string2;
                }
                String string = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
                return string;
            }
            catch (Throwable throwable3) {
                return "";
            }
        }

        private ChunkyAutoGenPlan planChunkyAutoGen(String string, JsonObject jsonObject, Hardware hardware) {
            String string2 = this.normalizeChunkyAutoGenMode(string);
            int n = this.planChunkyAutoGenWorkingCount(string2, false, hardware);
            int n2 = this.planChunkyAutoGenWorkingCount(string2, true, hardware);
            int n3 = PlainCraftAutoTune.clamp(PlainCraftAutoTune.getInt(jsonObject, "chunkyAutoGenRadiusChunks", 64), 16, 512);
            int n4 = switch (string2) {
                case "slow" -> 60;
                case "balanced" -> 30;
                case "aggressive" -> 15;
                default -> 45;
            };
            JsonObject string3 = Runner.advancedOverrides(jsonObject);
            if (Runner.advancedOverridesEnabled(jsonObject)) {
                n2 = Runner.overrideInt(string3, "chunkyAutoGenStartupWorkingCount", n2, 16, 2048);
                n = Runner.overrideInt(string3, "chunkyAutoGenSteadyWorkingCount", n, 16, 2048);
                n4 = Runner.overrideInt(string3, "chunkyAutoGenStartupDelaySeconds", n4, 1, 600);
            }
            return new ChunkyAutoGenPlan(string2, n2, n, n3, n4);
        }

        private String normalizeChunkyAutoGenMode(String string) {
            String string2;
            return switch (string2 = string == null ? "" : string.trim().toLowerCase(Locale.ROOT)) {
                case "off", "disabled", "disable", "false", "none", "slow", "safe" -> "slow";
                case "fast", "balanced" -> "balanced";
                case "max", "aggressive" -> "aggressive";
                default -> "playable";
            };
        }

        private int planChunkyAutoGenWorkingCount(String string, boolean bl, Hardware hardware) {
            int n;
            int n2 = Math.max(1, hardware.logicalProcessors);
            if ("slow".equals(string)) {
                int n3 = n2 <= 4 ? 24 : (n2 <= 8 ? 32 : (n2 <= 12 ? 48 : (n2 <= 16 ? 64 : (n2 <= 24 ? 80 : (n = n2 <= 32 ? 96 : 128)))));
                if (bl) {
                    n += n2 <= 8 ? 16 : 32;
                }
            } else if ("balanced".equals(string)) {
                int n4 = n2 <= 4 ? 48 : (n2 <= 8 ? 64 : (n2 <= 12 ? 96 : (n2 <= 16 ? 128 : (n2 <= 24 ? 160 : (n = n2 <= 32 ? 192 : 224)))));
                if (bl) {
                    n += n2 <= 8 ? 32 : (n2 <= 16 ? 48 : 64);
                }
            } else if ("aggressive".equals(string)) {
                n = bl ? this.planChunkyMaxWorkingCount("max", hardware) : (n2 <= 4 ? 32 : (n2 <= 8 ? 48 : (n2 <= 12 ? 64 : (n2 <= 16 ? 80 : (n2 <= 24 ? 96 : (n2 <= 32 ? 128 : 160))))));
            } else {
                int n5 = n2 <= 4 ? 32 : (n2 <= 8 ? 48 : (n2 <= 12 ? 64 : (n2 <= 16 ? 80 : (n2 <= 24 ? 96 : (n = n2 <= 32 ? 128 : 160)))));
                if (bl) {
                    n += n2 <= 8 ? 16 : (n2 <= 16 ? 32 : 48);
                }
            }
            if (hardware.laptopLikely && !"slow".equals(string)) {
                n = n * 5 / 6;
            }
            if (!hardware.c2meOpenclLoaded || hardware.bestGpuTier() <= 1 || hardware.bestGpuIntegrated()) {
                n = Math.min(n, bl ? 96 : 64);
            }
            int n6 = this.chunkyAutoGenMemoryCap(hardware, string);
            return GenerationHardwareCaps.capAutoGen(PlainCraftAutoTune.clamp(this.roundDownToMultiple(n, 16), 16, n6), hardware, bl);
        }

        private int chunkyAutoGenMemoryCap(Hardware hardware, String string) {
            long l = hardware.maxHeapMb;
            int n = l > 0L && l < 6144L ? 48 : (l > 0L && l < 10240L ? 96 : (l > 0L && l < 14336L ? 128 : (l > 0L && l < 20480L ? 160 : ("aggressive".equals(string) ? 320 : 192))));
            long l2 = hardware.totalPhysicalMemoryMb;
            int n2 = l2 > 0L && l2 < 12288L ? 64 : (l2 > 0L && l2 < 24576L ? 128 : ("aggressive".equals(string) ? 384 : 224));
            return Math.min(n, n2);
        }

        private void tuneChunkyAutoGen(ChunkyAutoGenPlan chunkyAutoGenPlan, boolean bl, List<String> list) throws IOException {
            if (!this.loader.isModLoaded("plaincraft-chunky-autogen")) {
                return;
            }
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("profile", chunkyAutoGenPlan.effectiveMode());
            linkedHashMap.put("startupAggressive", "true");
            linkedHashMap.put("startupRadiusChunks", Integer.toString(chunkyAutoGenPlan.startupRadiusChunks()));
            linkedHashMap.put("startupWorkingCount", Integer.toString(chunkyAutoGenPlan.startupWorkingCount()));
            linkedHashMap.put("steadyWorkingCount", Integer.toString(chunkyAutoGenPlan.steadyWorkingCount()));
            linkedHashMap.put("startupDelaySeconds", Integer.toString(chunkyAutoGenPlan.startupDelaySeconds()));
            linkedHashMap.put("emptyPlayerRetrySeconds", "2");
            linkedHashMap.put("forceLoadExistingChunks", "true");
            this.replacePropertyValues(this.configDir.resolve("plaincraft-chunky-autogen.properties"), linkedHashMap, bl, list);
        }

        private int planChunkyMaxWorkingCount(String string, Hardware hardware) {
            int n;
            int n2 = hardware.logicalProcessors;
            switch (string) {
                case "fast": {
                    int n3 = this.chunkyBaseWorkingCount(n2) + Math.max(32, this.chunkyBaseWorkingCount(n2) / 4);
                    break;
                }
                case "max": {
                    int n3 = this.chunkyBaseWorkingCount(n2) + Math.max(64, this.chunkyBaseWorkingCount(n2) / 2);
                    break;
                }
                default: {
                    int n3 = n = this.chunkyBaseWorkingCount(n2);
                }
            }
            if (hardware.laptopLikely && string.equals("safe")) {
                n = n * 5 / 6;
            }
            if (!hardware.c2meOpenclLoaded || hardware.bestGpuTier() <= 1 || hardware.bestGpuIntegrated()) {
                n = Math.min(n, n2 <= 8 ? 96 : 160);
            }
            int n4 = this.chunkyMemoryCap(hardware, string);
            n = Math.min(this.roundDownToMultiple(n, 16), n4);
            return GenerationHardwareCaps.capChunky(PlainCraftAutoTune.clamp(n, 32, n4), hardware);
        }

        private int chunkyBaseWorkingCount(int n) {
            if (n <= 4) {
                return 48;
            }
            if (n <= 8) {
                return 96;
            }
            if (n <= 12) {
                return 192;
            }
            if (n <= 16) {
                return 256;
            }
            if (n <= 24) {
                return 320;
            }
            if (n <= 32) {
                return 384;
            }
            return 512;
        }

        private int chunkyMemoryCap(Hardware hardware, String string) {
            long l = hardware.maxHeapMb;
            int n = l > 0L && l < 6144L ? 64 : (l > 0L && l < 10240L ? 128 : (l > 0L && l < 14336L ? 192 : (l > 0L && l < 20480L ? 256 : (l > 0L && l < 32768L ? 384 : 512))));
            long l2 = hardware.totalPhysicalMemoryMb;
            int n2 = l2 > 0L && l2 < 12288L ? 96 : (l2 > 0L && l2 < 24576L ? 192 : (l2 > 0L && l2 < 49152L ? (string.equals("max") ? 512 : 384) : 640));
            return Math.min(n, n2);
        }

        private int planChunkyC2meParallelism(String string, Profile profile, Hardware hardware) {
            int n;
            int n2 = hardware.logicalProcessors;
            int n3 = hardware.laptopLikely ? 14 : 16;
            switch (string) {
                case "fast": {
                    int n4 = PlainCraftAutoTune.clamp(n2 / 2, profile.c2meParallelism, Math.min(n3, 12));
                    break;
                }
                case "max": {
                    int n4 = PlainCraftAutoTune.clamp(n2 * 2 / 3, profile.c2meParallelism, n3);
                    break;
                }
                default: {
                    int n4 = n = n2 <= 12 ? profile.c2meParallelism : PlainCraftAutoTune.clamp(n2 / 3, profile.c2meParallelism, Math.min(n3, 10));
                }
            }
            if (hardware.maxHeapMb > 0L && hardware.maxHeapMb < 8192L) {
                n = Math.min(n, 4);
            }
            return GenerationHardwareCaps.capC2me(PlainCraftAutoTune.clamp(n, 1, Math.max(1, n2 - (hardware.laptopLikely ? 3 : 2))), hardware);
        }

        private int planChunkyOpenclTasks(String string, Profile profile, Hardware hardware) {
            int n;
            if (!hardware.c2meOpenclLoaded || hardware.bestGpuTier() <= 0) {
                return GenerationHardwareCaps.capOpenCl(profile.openclTasksPerDevice, hardware);
            }
            if (hardware.bestGpuIntegrated() || hardware.bestGpuTier() <= 1) {
                n = string.equals("max") ? 32 : 24;
            } else if (hardware.bestGpuTier() == 2) {
                n = switch (string) {
                    case "fast" -> 48;
                    case "max" -> 64;
                    default -> 32;
                };
            } else if (hardware.bestGpuTier() == 3) {
                n = switch (string) {
                    case "fast" -> 96;
                    case "max" -> 128;
                    default -> 64;
                };
            } else {
                switch (string) {
                    case "fast": {
                        int n2 = 128;
                        break;
                    }
                    case "max": {
                        int n2 = 160;
                        break;
                    }
                    default: {
                        int n2 = n = 96;
                    }
                }
            }
            if (hardware.laptopLikely && string.equals("safe")) {
                n = Math.min(n, 96);
            }
            return GenerationHardwareCaps.capOpenCl(Math.max(profile.openclTasksPerDevice, n), hardware);
        }

        private boolean planChunkyUseSmallerBatches(Profile profile, Hardware hardware) {
            if (!hardware.c2meOpenclLoaded || hardware.bestGpuIntegrated() || hardware.bestGpuTier() <= 1) {
                return profile.openclUseSmallerBatches;
            }
            return false;
        }

        private Profile applyProfileOverrides(Profile profile, JsonObject jsonObject) {
            if (!Runner.advancedOverridesEnabled(jsonObject)) {
                return profile;
            }
            JsonObject jsonObject2 = Runner.advancedOverrides(jsonObject);
            return new Profile(profile.name + "+manual", Runner.overrideInt(jsonObject2, "c2meThreadPriority", profile.c2meThreadPriority, 1, 10), Runner.overrideInt(jsonObject2, "c2meParallelism", profile.c2meParallelism, 1, 32), Runner.overrideInt(jsonObject2, "c2meMaxViewDistance", profile.c2meMaxViewDistance, 16, 256), Runner.overrideInt(jsonObject2, "noTickConcurrentLoads", profile.noTickConcurrentLoads, 4, 256), Runner.overrideInt(jsonObject2, "chunkSendingSpeedPercent", profile.chunkSendingSpeedPercent, 50, 500), Runner.overrideInt(jsonObject2, "midTickChunkTasksInterval", profile.midTickChunkTasksInterval, 25000, 500000), Runner.overrideInt(jsonObject2, "openclTasksPerDevice", profile.openclTasksPerDevice, 4, 256), Runner.overrideBoolean(jsonObject2, "openclLowPriorityQueues", profile.openclLowPriorityQueues), Runner.overrideBoolean(jsonObject2, "openclAllowGpuDevices", profile.openclAllowGpuDevices), Runner.overrideBoolean(jsonObject2, "openclUseSmallerBatches", profile.openclUseSmallerBatches), Runner.overrideDouble(jsonObject2, "predictionLoadingSpeed", profile.predictionLoadingSpeed, 0.25, 3.0), Runner.overrideInt(jsonObject2, "predictionArea", profile.predictionArea, 1, 32), Runner.overrideDouble(jsonObject2, "smartChunkLoadingSpeed", profile.smartChunkLoadingSpeed, 0.25, 3.0), Runner.overrideInt(jsonObject2, "voxyServiceThreads", profile.voxyServiceThreads, 1, 16), Runner.overrideInt(jsonObject2, "voxyGenerationRadius", profile.voxyGenerationRadius, 16, 512), Runner.overrideInt(jsonObject2, "voxyMaxQueueSize", profile.voxyMaxQueueSize, 500, 50000), Runner.overrideInt(jsonObject2, "voxyMaxActiveTasks", profile.voxyMaxActiveTasks, 1, 32), Runner.overrideInt(jsonObject2, "sodiumChunkBuilderThreads", profile.sodiumChunkBuilderThreads, 1, 16), Runner.overrideInt(jsonObject2, "sodiumRenderAhead", profile.sodiumRenderAhead, 1, 8), Runner.overrideInt(jsonObject2, "stutterWorkerCount", profile.stutterWorkerCount, 1, 32), Runner.overrideInt(jsonObject2, "stutterThreadPriority", profile.stutterThreadPriority, 1, 10), 8, 8, Runner.overrideInt(jsonObject2, "gameSimulationDistance", profile.gameSimulationDistance, 4, 32), Runner.overrideInt(jsonObject2, "structureSearchTimeoutSeconds", profile.structureSearchTimeoutSeconds, 3, 120), Runner.overrideInt(jsonObject2, "mapSearchRadius", profile.mapSearchRadius, 8, 128), Runner.overrideInt(jsonObject2, "locateSearchRadius", profile.locateSearchRadius, 8, 160), Runner.overrideInt(jsonObject2, "globalSearchRadius", profile.globalSearchRadius, 8, 160));
        }

        private static boolean advancedOverridesEnabled(JsonObject jsonObject) {
            return PlainCraftAutoTune.getBoolean(jsonObject, "advancedOverridesEnabled", false);
        }

        private static JsonObject advancedOverrides(JsonObject jsonObject) {
            JsonElement jsonElement = jsonObject.get("advancedOverrides");
            return jsonElement != null && jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
        }

        private static int overrideInt(JsonObject jsonObject, String string, int n, int n2, int n3) {
            return PlainCraftAutoTune.getInt(jsonObject, string, n);
        }

        private static boolean overrideBoolean(JsonObject jsonObject, String string, boolean bl) {
            return PlainCraftAutoTune.getBoolean(jsonObject, string, bl);
        }

        private static double overrideDouble(JsonObject jsonObject, String string, double d, double d2, double d3) {
            JsonElement jsonElement = jsonObject.get(string);
            double d4 = d;
            if (jsonElement != null && jsonElement.isJsonPrimitive()) {
                try {
                    d4 = jsonElement.getAsDouble();
                }
                catch (RuntimeException runtimeException) {
                    d4 = d;
                }
            }
            return d4;
        }

        private int roundDownToMultiple(int n, int n2) {
            return Math.max(n2, n / n2 * n2);
        }

        private void tuneBetterChunkLoading(Profile profile, boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("betterchunkloading.json");
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, 0.7, "predictionLoadingSpeed", "predictionLoadingSpeed");
            this.setNested(jsonObject, 4, "predictionarea", "predictionarea");
            this.setNested(jsonObject, 0.7, "smartChunkLoadingSpeed", "smartChunkLoadingSpeed");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
        }

        private void tuneVoxy(Profile profile, boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("voxy-config.json");
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, 8, "service_threads");
            // PlainCraft 0.1.26：与 SafetyGuard 同步，改 true。
            //
            // VoxyClientInstance.updateDedicatedThreads() 实证：
            //   if (!dontUseSodiumBuilderThreads)
            //       setNumThreads(max(1, serviceThreads - sodiumBuilderThreadCount));
            // 本 mod 把 Sodium chunk_builder_threads 设为 16，
            // 若此项为 false 则 Voxy 实际只得到 max(1, 8-16)=1 个线程 —— service_threads=8 形同虚设。
            // 改为 true 后 Voxy 直接拿满 8 个独立线程，消除「CPU 侧积压后一次性提交 GPU」的脉冲。
            this.setNested(jsonObject, true, "dont_use_sodium_builder_threads");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
            Path path2 = this.configDir.resolve("voxyworldgenv2.json");
            JsonObject jsonObject2 = this.readJson(path2);
            this.setNested(jsonObject2, profile.voxyGenerationRadius, "generationRadius");
            this.setNested(jsonObject2, profile.voxyMaxQueueSize, "maxQueueSize");
            this.setNested(jsonObject2, profile.voxyMaxActiveTasks, "maxActiveTasks");
            this.writeJsonIfChanged(path2, jsonObject2, bl, list);
        }

        private void tuneSodium(Profile profile, boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("sodium-options.json");
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, profile.sodiumRenderAhead, "advanced", "cpu_render_ahead_limit");
            this.setNested(jsonObject, 16, "performance", "chunk_builder_threads");
            this.setNested(jsonObject, (JsonElement)new JsonPrimitive("ALWAYS"), "performance", "chunk_build_defer_mode");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
        }

        private void tuneStutterFix(Profile profile, boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("stutterfix-config.json");
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, 16, "main_worker_executor_count");
            this.setNested(jsonObject, 0, "main_worker_executor_priority_cut");
            this.setNested(jsonObject, 10, "render_thread_priority");
            this.setNested(jsonObject, 6, "server_thread_priority");
            this.setNested(jsonObject, true, "render_remove_yield");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
        }

        private void tuneDynamicRenderDistance(Profile profile, boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("dynamicrenderdistance.json");
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, 6, "minRenderDistance");
            this.setNested(jsonObject, 6, "maxRenderDistance");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
        }

        private void tuneMinecraftOptions(Profile profile, boolean bl, List<String> list) throws IOException {
            Path path = this.loader.getGameDir().resolve("options.txt");
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("renderDistance", Integer.toString(6));
            linkedHashMap.put("simulationDistance", Integer.toString(6));
            linkedHashMap.put("enableVsync", "false");
            this.replaceColonValues(path, linkedHashMap, bl, list);
        }

        private void tuneStructureEssentials(Profile profile, boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("structureessentials.json");
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, profile.structureSearchTimeoutSeconds, "structureSearchTimeout", "structureSearchTimeout");
            this.setNested(jsonObject, profile.mapSearchRadius, "mapSearchRadius", "mapSearchRadius");
            this.setNested(jsonObject, profile.locateSearchRadius, "locateSearchRadius", "locateSearchRadius");
            this.setNested(jsonObject, profile.globalSearchRadius, "globalSearchRadius", "globalSearchRadius");
            this.setNested(jsonObject, false, "logDuplicatedSalt", "logDuplicatedSalt");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
        }

        private void tuneStructureLayoutOptimizer(boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("structure_layout_optimizer.jsonc");
            this.replaceJsoncValue(path, "deduplicateShuffledTemplatePoolElementList", "true", bl, list);
        }

        private void keepCtovLargeVillages(boolean bl, List<String> list) throws IOException {
            Path path = this.configDir.resolve("ctov.json");
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, true, "structures", "generatelargeVillage");
            this.setNested(jsonObject, 1, "weights", "largeVillageWeight");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
        }

        private void tuneLightingAndAuxiliaryThreads(Profile profile, boolean bl, List<String> list) throws IOException {
            int n = PlainCraftAutoTune.clamp(profile.c2meParallelism - 2, 1, 4);
            if (profile.gameRenderDistance <= 12) {
                n = Math.min(n, 3);
            }
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("parallelism", Integer.toString(n));
            this.replaceTomlValues(this.configDir.resolve("scalablelux.properties"), linkedHashMap, bl, list);
            LinkedHashMap<String, String> linkedHashMap2 = new LinkedHashMap<String, String>();
            linkedHashMap2.put("tracingThreads", Integer.toString(Math.min(n, 2)));
            linkedHashMap2.put("maxCPUPro", Integer.toString(Math.max(2, n + 1)));
            linkedHashMap2.put("maxthreads", Integer.toString(Math.max(2, n + 1)));
            this.replaceTomlValues(this.configDir.resolve("graphene-common.toml"), linkedHashMap2, bl, list);
            int n2 = PlainCraftAutoTune.clamp(profile.c2meParallelism + profile.sodiumChunkBuilderThreads, 2, 8);
            this.tuneStartupThreadCap(this.configDir.resolve("smoothboot.json"), n2, bl, list);
            this.tuneStartupThreadCap(this.configDir.resolve("threadtweak.json"), n2, bl, list);
        }

        private void tuneStartupThreadCap(Path path, int n, boolean bl, List<String> list) throws IOException {
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, n, "threadCount", "main");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
        }

        private void tuneRenderAndParticleBudgets(Profile profile, boolean bl, List<String> list) throws IOException {
            int n = profile.gameRenderDistance <= 12 ? 8192 : (profile.gameRenderDistance <= 16 ? 12288 : 16384);
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("maxParticlesPerSheet", Integer.toString(n));
            this.replaceTomlValues(this.configDir.resolve("particle_core_config.toml"), linkedHashMap, bl, list);
            Path path = this.configDir.resolve("asyncparticles").resolve("asyncparticles.json");
            JsonObject jsonObject = this.readJson(path);
            this.setNested(jsonObject, n, "particle", "particleLimit");
            this.writeJsonIfChanged(path, jsonObject, bl, list);
            LinkedHashMap<String, String> linkedHashMap2 = new LinkedHashMap<String, String>();
            linkedHashMap2.put("maxParticles", Integer.toString(n));
            this.replaceTomlValues(this.configDir.resolve("tritium").resolve("tritium_config.toml"), linkedHashMap2, bl, list);
            Path path2 = this.configDir.resolve("gpushift-client.json");
            JsonObject jsonObject2 = this.readJson(path2);
            int n2 = profile.gameRenderDistance <= 12 ? 80 : 96;
            double d = profile.gameRenderDistance <= 12 ? 0.75 : 1.0;
            this.setNested(jsonObject2, d, "particleBudgetScale");
            this.setNested(jsonObject2, n2, "entityCullDistance");
            this.setNested(jsonObject2, false, "gpuParticleDebugOverlay");
            this.setNested(jsonObject2, n2, "blockEntityBudgetDistance");
            this.setNested(jsonObject2, false, "blockEntityBudgetDebugOverlay");
            this.writeJsonIfChanged(path2, jsonObject2, bl, list);
        }

        private void tuneSoundPhysics(Profile profile, boolean bl, List<String> list) throws IOException {
            int n = profile.gameRenderDistance <= 12 ? 96 : (profile.gameRenderDistance <= 16 ? 128 : 160);
            int n2 = profile.gameRenderDistance <= 16 ? 2 : 3;
            int n3 = profile.gameRenderDistance <= 12 ? 128 : 160;
            int n4 = profile.gameRenderDistance <= 12 ? 20 : 15;
            int n5 = profile.gameRenderDistance <= 12 ? 64 : 80;
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("raysCast", Integer.toString(n));
            linkedHashMap.put("raysBounced", Integer.toString(n2));
            linkedHashMap.put("procRange", Integer.toString(n3));
            linkedHashMap.put("tickRate", Integer.toString(n4));
            linkedHashMap.put("maxSounds", Integer.toString(n5));
            linkedHashMap.put("experimentalReverb", profile.gameRenderDistance <= 16 ? "false" : "true");
            this.replaceLooseColonValues(this.configDir.resolve("SoundPhysicsPerfected.json5"), linkedHashMap, bl, list);
        }

        private void tuneXaeroWorldMap(Profile profile, boolean bl, List<String> list) throws IOException {
            int n = Math.min(profile.gameRenderDistance, profile.gameRenderDistance <= 12 ? 8 : 12);
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("map_writing_distance", Integer.toString(n));
            this.replaceTomlValues(this.configDir.resolve("xaero").resolve("world-map").resolve("profiles").resolve("default.cfg"), linkedHashMap, bl, list);
            LinkedHashMap<String, String> linkedHashMap2 = new LinkedHashMap<String, String>();
            linkedHashMap2.put("max_loaded_regions", Integer.toString(profile.gameRenderDistance <= 12 ? 150 : 300));
            this.replaceTomlValues(this.configDir.resolve("xaero").resolve("world-map").resolve("client.cfg"), linkedHashMap2, bl, list);
        }

        private JsonObject loadSelfConfig(Path path) throws IOException {
            JsonObject jsonObject;
            if (Files.exists(path, new LinkOption[0])) {
                try {
                    jsonObject = this.readJson(path);
                }
                catch (RuntimeException runtimeException) {
                    this.backupBrokenConfig(path);
                    jsonObject = new JsonObject();
                }
            } else {
                jsonObject = new JsonObject();
            }
            Runner.putDefault(jsonObject, "enabled", true);
            Runner.putDefault(jsonObject, "mode", "auto");
            Runner.putDefault(jsonObject, "chunkyPregenerationMode", "auto");
            Runner.putDefault(jsonObject, "chunkyAutoGenMode", "playable");
            Runner.putDefault(jsonObject, "chunkyAutoGenRadiusChunks", 64);
            Runner.putDefault(jsonObject, "chunkyAutoGenIntervalMinutes", 30);
            Runner.putDefault(jsonObject, "chunkyAutoGenMovementThresholdChunks", 32);
            Runner.putDefault(jsonObject, "chunkyAutoGenForceLoadExistingChunks", true);
            Runner.putDefault(jsonObject, "advancedOverridesEnabled", false);
            Runner.putDefault(jsonObject, "keepCtovLargeVillages", true);
            Runner.putDefault(jsonObject, "writeBackups", true);
            Runner.putDefault(jsonObject, "description", "Runs during Fabric preLaunch and rewrites startup config values from a CPU+GPU+memory hardware profile. Change player-facing values from the merged PlainCraft tuning screen before creating or entering a world. mode can be auto, legacy, low, balanced, high, or extreme. chunkyPregenerationMode can be auto, off, safe, fast, or max. chunkyAutoGenMode can be playable, balanced, or aggressive. Advanced values are only used when advancedOverridesEnabled is true.");
            this.writeJson(path, jsonObject, false);
            return jsonObject;
        }

        private void replaceTomlValues(Path path, Map<String, String> map, boolean bl, List<String> list) throws IOException {
            String string;
            if (!Files.exists(path, new LinkOption[0])) {
                return;
            }
            String string2 = string = Files.readString(path, StandardCharsets.UTF_8);
            for (Map.Entry<String, String> entry : map.entrySet()) {
                Pattern pattern = Pattern.compile("(?m)^(\\s*" + Pattern.quote(entry.getKey()) + "\\s*=\\s*).*$");
                Matcher matcher = pattern.matcher(string2);
                if (!matcher.find()) continue;
                string2 = matcher.replaceAll("$1" + Matcher.quoteReplacement(entry.getValue()));
            }
            this.writeTextIfChanged(path, string, string2, bl, list);
        }

        private void replacePropertyValues(Path path, Map<String, String> map, boolean bl, List<String> list) throws IOException {
            String string = Files.exists(path, new LinkOption[0]) ? Files.readString(path, StandardCharsets.UTF_8) : "";
            Object object = string;
            for (Map.Entry<String, String> entry : map.entrySet()) {
                String string2 = entry.getKey() + "=" + entry.getValue();
                Pattern pattern = Pattern.compile("(?m)^\\s*" + Pattern.quote(entry.getKey()) + "\\s*=.*$");
                Matcher matcher = pattern.matcher((CharSequence)object);
                if (matcher.find()) {
                    object = matcher.replaceAll(Matcher.quoteReplacement(string2));
                    continue;
                }
                if (!(((String)object).isEmpty() || ((String)object).endsWith("\n") || ((String)object).endsWith("\r"))) {
                    object = (String)object + System.lineSeparator();
                }
                object = (String)object + string2 + System.lineSeparator();
            }
            this.writeTextIfChanged(path, string, (String)object, bl, list);
        }

        private void replaceJsoncValue(Path path, String string, String string2, boolean bl, List<String> list) throws IOException {
            if (!Files.exists(path, new LinkOption[0])) {
                return;
            }
            String string3 = Files.readString(path, StandardCharsets.UTF_8);
            Pattern pattern = Pattern.compile("(?m)^(\\s*\"" + Pattern.quote(string) + "\"\\s*:\\s*)(true|false|[-0-9.]+|\"[^\"]*\")");
            Matcher matcher = pattern.matcher(string3);
            if (!matcher.find()) {
                return;
            }
            String string4 = matcher.replaceAll("$1" + Matcher.quoteReplacement(string2));
            this.writeTextIfChanged(path, string3, string4, bl, list);
        }

        private void replaceLooseColonValues(Path path, Map<String, String> map, boolean bl, List<String> list) throws IOException {
            String string;
            if (!Files.exists(path, new LinkOption[0])) {
                return;
            }
            String string2 = string = Files.readString(path, StandardCharsets.UTF_8);
            for (Map.Entry<String, String> entry : map.entrySet()) {
                Pattern pattern = Pattern.compile("(?m)^(\\s*\"?" + Pattern.quote(entry.getKey()) + "\"?\\s*:\\s*)(true|false|[-0-9.]+|\"[^\"]*\")");
                Matcher matcher = pattern.matcher(string2);
                if (!matcher.find()) continue;
                string2 = matcher.replaceAll("$1" + Matcher.quoteReplacement(entry.getValue()));
            }
            this.writeTextIfChanged(path, string, string2, bl, list);
        }

        private void replaceColonValues(Path path, Map<String, String> map, boolean bl, List<String> list) throws IOException {
            String string;
            if (!Files.exists(path, new LinkOption[0])) {
                return;
            }
            String string2 = string = Files.readString(path, StandardCharsets.UTF_8);
            for (Map.Entry<String, String> entry : map.entrySet()) {
                Pattern pattern = Pattern.compile("(?m)^(" + Pattern.quote(entry.getKey()) + ":).*$");
                Matcher matcher = pattern.matcher(string2);
                if (!matcher.find()) continue;
                string2 = matcher.replaceAll("$1" + Matcher.quoteReplacement(entry.getValue()));
            }
            this.writeTextIfChanged(path, string, string2, bl, list);
        }

        private JsonObject readJson(Path path) throws IOException {
            if (!Files.exists(path, new LinkOption[0])) {
                return new JsonObject();
            }
            String string = Files.readString(path, StandardCharsets.UTF_8);
            JsonElement jsonElement = JsonParser.parseString((String)string);
            if (!jsonElement.isJsonObject()) {
                return new JsonObject();
            }
            return jsonElement.getAsJsonObject();
        }

        private void setNested(JsonObject jsonObject, boolean bl, String ... stringArray) {
            this.setNested(jsonObject, (JsonElement)new JsonPrimitive(Boolean.valueOf(bl)), stringArray);
        }

        private void setNested(JsonObject jsonObject, int n, String ... stringArray) {
            this.setNested(jsonObject, (JsonElement)new JsonPrimitive((Number)n), stringArray);
        }

        private void setNested(JsonObject jsonObject, double d, String ... stringArray) {
            this.setNested(jsonObject, (JsonElement)new JsonPrimitive((Number)d), stringArray);
        }

        private void setNested(JsonObject jsonObject, JsonElement jsonElement, String ... stringArray) {
            JsonObject jsonObject2 = jsonObject;
            for (int i = 0; i < stringArray.length - 1; ++i) {
                JsonElement jsonElement2 = jsonObject2.get(stringArray[i]);
                if (jsonElement2 == null || !jsonElement2.isJsonObject()) {
                    JsonObject jsonObject3 = new JsonObject();
                    jsonObject2.add(stringArray[i], (JsonElement)jsonObject3);
                    jsonObject2 = jsonObject3;
                    continue;
                }
                jsonObject2 = jsonElement2.getAsJsonObject();
            }
            jsonObject2.add(stringArray[stringArray.length - 1], jsonElement);
        }

        private void writeJsonIfChanged(Path path, JsonObject jsonObject, boolean bl, List<String> list) throws IOException {
            String string = Files.exists(path, new LinkOption[0]) ? Files.readString(path, StandardCharsets.UTF_8) : "";
            String string2 = GSON.toJson((JsonElement)jsonObject) + System.lineSeparator();
            this.writeTextIfChanged(path, string, string2, bl, list);
        }

        private void writeJson(Path path, JsonObject jsonObject, boolean bl) throws IOException {
            String string = Files.exists(path, new LinkOption[0]) ? Files.readString(path, StandardCharsets.UTF_8) : "";
            String string2 = GSON.toJson((JsonElement)jsonObject) + System.lineSeparator();
            this.writeTextIfChanged(path, string, string2, bl, new ArrayList<String>());
        }

        private void writeTextIfChanged(Path path, String string, String string2, boolean bl, List<String> list) throws IOException {
            if (string.equals(string2)) {
                return;
            }
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            if (bl && Files.exists(path, new LinkOption[0])) {
                Path path2 = this.backupDir.resolve(String.valueOf(path.getFileName()) + "." + STAMP.format(Instant.now()) + ".plaincraft-autotune.bak");
                Files.copy(path, path2, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.writeString(path, (CharSequence)string2, StandardCharsets.UTF_8, new OpenOption[0]);
            list.add(this.configDir.relativize(path).toString().replace('\\', '/'));
        }

        private void backupBrokenConfig(Path path) throws IOException {
            if (!Files.exists(path, new LinkOption[0])) {
                return;
            }
            Path path2 = this.backupDir.resolve(String.valueOf(path.getFileName()) + "." + STAMP.format(Instant.now()) + ".broken.bak");
            Files.copy(path, path2, StandardCopyOption.REPLACE_EXISTING);
        }

        private void log(String string) {
            try {
                Path path = this.loader.getGameDir().resolve("logs");
                Files.createDirectories(path, new FileAttribute[0]);
                Files.writeString(path.resolve("plaincraft-autotune.log"), (CharSequence)("[" + String.valueOf(Instant.now()) + "] " + string + System.lineSeparator()), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }

        private static void putDefault(JsonObject jsonObject, String string, boolean bl) {
            if (!jsonObject.has(string)) {
                jsonObject.addProperty(string, Boolean.valueOf(bl));
            }
        }

        private static void putDefault(JsonObject jsonObject, String string, int n) {
            if (!jsonObject.has(string)) {
                jsonObject.addProperty(string, (Number)n);
            }
        }

        private static void putDefault(JsonObject jsonObject, String string, String string2) {
            if (!jsonObject.has(string)) {
                jsonObject.addProperty(string, string2);
            }
        }
    }

    private static final class Profile {
        final String name;
        final int c2meThreadPriority;
        final int c2meParallelism;
        final int c2meMaxViewDistance;
        final int noTickConcurrentLoads;
        final int chunkSendingSpeedPercent;
        final int midTickChunkTasksInterval;
        final int openclTasksPerDevice;
        final boolean openclLowPriorityQueues;
        final boolean openclAllowGpuDevices;
        final boolean openclUseSmallerBatches;
        final double predictionLoadingSpeed;
        final int predictionArea;
        final double smartChunkLoadingSpeed;
        final int voxyServiceThreads;
        final int voxyGenerationRadius;
        final int voxyMaxQueueSize;
        final int voxyMaxActiveTasks;
        final int sodiumChunkBuilderThreads;
        final int sodiumRenderAhead;
        final int stutterWorkerCount;
        final int stutterThreadPriority;
        final int dynamicMaxRenderDistance;
        final int gameRenderDistance;
        final int gameSimulationDistance;
        final int structureSearchTimeoutSeconds;
        final int mapSearchRadius;
        final int locateSearchRadius;
        final int globalSearchRadius;

        private Profile(String string, int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean bl, boolean bl2, boolean bl3, double d, int n8, double d2, int n9, int n10, int n11, int n12, int n13, int n14, int n15, int n16, int n17, int n18, int n19, int n20, int n21, int n22, int n23) {
            this.name = string;
            this.c2meThreadPriority = n;
            this.c2meParallelism = n2;
            this.c2meMaxViewDistance = n3;
            this.noTickConcurrentLoads = n4;
            this.chunkSendingSpeedPercent = n5;
            this.midTickChunkTasksInterval = n6;
            this.openclTasksPerDevice = n7;
            this.openclLowPriorityQueues = bl;
            this.openclAllowGpuDevices = bl2;
            this.openclUseSmallerBatches = bl3;
            this.predictionLoadingSpeed = d;
            this.predictionArea = n8;
            this.smartChunkLoadingSpeed = d2;
            this.voxyServiceThreads = n9;
            this.voxyGenerationRadius = n10;
            this.voxyMaxQueueSize = n11;
            this.voxyMaxActiveTasks = n12;
            this.sodiumChunkBuilderThreads = n13;
            this.sodiumRenderAhead = n14;
            this.stutterWorkerCount = n15;
            this.stutterThreadPriority = n16;
            this.dynamicMaxRenderDistance = n17;
            this.gameRenderDistance = n18;
            this.gameSimulationDistance = n19;
            this.structureSearchTimeoutSeconds = n20;
            this.mapSearchRadius = n21;
            this.locateSearchRadius = n22;
            this.globalSearchRadius = n23;
        }

        static Profile fromTier(int n, Hardware hardware) {
            int n2;
            int n3;
            int n4;
            int n5;
            int n6 = hardware.logicalProcessors;
            int n7 = hardware.bestGpuTier();
            boolean bl = hardware.bestGpuIntegrated();
            int n8 = hardware.bestGpuVramMb();
            boolean bl2 = hardware.laptopLikely;
            boolean bl3 = n7 <= 1 || n8 > 0 && n8 < 3072;
            int n9 = bl2 ? 3 : 2;
            int n10 = Math.max(1, n6 - n9);
            boolean bl4 = n == 1 && n6 >= 12 && n7 >= 2 && !bl && !bl2 && hardware.maxHeapMb >= 8192L;
            String string = switch (n) {
                case 0 -> "legacy";
                case 1 -> "low";
                case 3 -> "high";
                case 4 -> "extreme";
                default -> "balanced";
            };
            switch (n) {
                case 0: {
                    int n11 = PlainCraftAutoTune.clamp(n10 / 2, 1, 2);
                    break;
                }
                case 1: {
                    int n11 = PlainCraftAutoTune.clamp(n10 / 2, 2, 4);
                    break;
                }
                case 3: {
                    int n11 = PlainCraftAutoTune.clamp(n6 / 2, 6, 10);
                    break;
                }
                case 4: {
                    int n11 = PlainCraftAutoTune.clamp(n6 * 2 / 3, 8, 16);
                    break;
                }
                default: {
                    int n11 = n5 = PlainCraftAutoTune.clamp(n6 / 2, 4, 6);
                }
            }
            if (bl2 && n <= 2) {
                n5 = Math.max(1, n5 - 1);
            }
            if (bl4) {
                n5 = Math.max(n5, 5);
            }
            int n12 = switch (n) {
                case 0 -> 1;
                case 1 -> 2;
                case 3 -> 6;
                case 4 -> 8;
                default -> 4;
            };
            n12 = PlainCraftAutoTune.clamp(n12, 1, Math.max(1, n10 / 2));
            if (bl2 && n12 > 2) {
                --n12;
            }
            int n13 = switch (n) {
                case 0 -> 1;
                case 1 -> 2;
                case 3 -> 6;
                case 4 -> 8;
                default -> 4;
            };
            n13 = PlainCraftAutoTune.clamp(n13, 1, Math.max(1, n10 / 2));
            if (bl4) {
                n13 = Math.max(n13, 3);
            }
            switch (n) {
                case 0: {
                    int n14 = 8;
                    break;
                }
                case 1: {
                    int n14 = 24;
                    break;
                }
                case 3: {
                    int n14 = 96;
                    break;
                }
                case 4: {
                    int n14 = 128;
                    break;
                }
                default: {
                    int n14 = n4 = 64;
                }
            }
            if (bl) {
                n4 = Math.min(n4, n <= 1 ? 12 : 24);
            } else if (n8 > 0 && n8 < 3500) {
                n4 = Math.min(n4, 24);
            } else if (n8 > 0 && n8 < 8192) {
                n4 = Math.min(n4, 64);
            }
            if (bl4) {
                n4 = Math.max(n4, 32);
            }
            switch (n) {
                case 0: {
                    int n15 = 8;
                    break;
                }
                case 1: {
                    int n15 = 12;
                    break;
                }
                case 3: {
                    int n15 = 24;
                    break;
                }
                case 4: {
                    int n15 = 32;
                    break;
                }
                default: {
                    int n15 = n3 = 20;
                }
            }
            if (bl3) {
                n3 = Math.min(n3, 12);
            } else if (bl) {
                n3 = Math.min(n3, 16);
            }
            if (bl2) {
                n3 = Math.max(8, n3 - 4);
            }
            int n16 = switch (n) {
                case 0 -> 32;
                case 1 -> 48;
                case 3 -> 96;
                case 4 -> 128;
                default -> 64;
            };
            switch (n) {
                case 0: {
                    int n17 = 48;
                    break;
                }
                case 1: {
                    int n17 = 80;
                    break;
                }
                case 3: {
                    int n17 = 192;
                    break;
                }
                case 4: {
                    int n17 = 256;
                    break;
                }
                default: {
                    int n17 = n2 = 128;
                }
            }
            if (bl3) {
                n2 = Math.min(n2, 80);
            } else if (bl) {
                n2 = Math.min(n2, 128);
            }
            int n18 = switch (n) {
                case 0 -> 1000;
                case 1 -> 2500;
                case 3 -> 9000;
                case 4 -> 12000;
                default -> 5000;
            };
            int n19 = Math.min(n12, switch (n) {
                case 0 -> 1;
                case 1 -> 2;
                case 3 -> 6;
                case 4 -> 8;
                default -> 4;
            });
            boolean bl5 = n <= 1 || bl || bl2 && n7 <= 2 || n8 > 0 && n8 < 4096;
            boolean bl6 = hardware.c2meOpenclLoaded && n7 > 0;
            int n20 = n <= 1 ? 4 : 5;
            int n21 = switch (n) {
                case 0 -> 12;
                case 1 -> {
                    if (bl4) {
                        yield 32;
                    }
                    yield 24;
                }
                case 3 -> 64;
                case 4 -> 96;
                default -> 48;
            };
            int n22 = switch (n) {
                case 0 -> 100;
                case 1 -> {
                    if (bl4) {
                        yield 175;
                    }
                    yield 150;
                }
                case 3 -> 300;
                case 4 -> 400;
                default -> 200;
            };
            int n23 = n >= 4 ? 75000 : (n <= 1 ? 150000 : 100000);
            double d = switch (n) {
                case 0 -> 0.5;
                case 1 -> {
                    if (bl4) {
                        yield 0.9;
                    }
                    yield 0.75;
                }
                case 3 -> 1.25;
                case 4 -> 1.5;
                default -> 1.0;
            };
            int n24 = switch (n) {
                case 0 -> 4;
                case 1 -> {
                    if (bl4) {
                        yield 6;
                    }
                    yield 5;
                }
                case 3 -> 10;
                case 4 -> 12;
                default -> 8;
            };
            double d2 = switch (n) {
                case 0 -> 0.5;
                case 1 -> {
                    if (bl4) {
                        yield 0.9;
                    }
                    yield 0.75;
                }
                case 3 -> 1.25;
                case 4 -> 1.5;
                default -> 1.0;
            };
            int n25 = n <= 1 ? 1 : Math.min(3, n);
            int n26 = n <= 1 ? 6 : 8;
            return new Profile(string, n20, n5, n16, n21, n22, n23, n4, true, bl6, bl5, d, n24, d2, n12, n2, n18, n19, n13, n25, n5, n26, 8, 8, switch (n) {
                case 0 -> 6;
                case 1 -> 8;
                case 3 -> 12;
                case 4 -> 12;
                default -> 10;
            }, switch (n) {
                case 0 -> 10;
                case 1 -> 12;
                case 3 -> 25;
                case 4 -> 30;
                default -> 20;
            }, switch (n) {
                case 0 -> 16;
                case 1 -> 20;
                case 3 -> 32;
                case 4 -> 40;
                default -> 28;
            }, switch (n) {
                case 0 -> 32;
                case 1 -> 40;
                case 3 -> 80;
                case 4 -> 96;
                default -> 64;
            }, switch (n) {
                case 0 -> 24;
                case 1 -> 32;
                case 3 -> 56;
                case 4 -> 64;
                default -> 48;
            });
        }
    }

    private static final class Hardware {
        final String osName;
        final String cpuName;
        final int physicalCores;
        final int logicalProcessors;
        final int maxClockMhz;
        final long maxHeapMb;
        final long totalPhysicalMemoryMb;
        final boolean laptopLikely;
        final boolean c2meOpenclLoaded;
        final int modCount;
        final List<GpuInfo> gpus;

        private Hardware(String string, String string2, int n, int n2, int n3, long l, long l2, boolean bl, boolean bl2, int n4, List<GpuInfo> list) {
            this.osName = string;
            this.cpuName = string2.isBlank() ? "unknown" : string2;
            this.physicalCores = n;
            this.logicalProcessors = Math.max(1, n2);
            this.maxClockMhz = n3;
            this.maxHeapMb = l;
            this.totalPhysicalMemoryMb = l2;
            this.laptopLikely = bl;
            this.c2meOpenclLoaded = bl2;
            this.modCount = n4;
            this.gpus = list.isEmpty() ? List.of(GpuInfo.unknown()) : List.copyOf(list);
        }

        static Hardware detect(FabricLoader fabricLoader) {
            String string = System.getProperty("os.name", "unknown");
            String string2 = string.toLowerCase(Locale.ROOT);
            int n = Math.max(1, Runtime.getRuntime().availableProcessors());
            long l = Runtime.getRuntime().maxMemory() / 1024L / 1024L;
            long l2 = Hardware.detectPhysicalMemoryMb();
            String string3 = "";
            int n2 = -1;
            int n3 = n;
            int n4 = -1;
            boolean bl = false;
            ArrayList<GpuInfo> arrayList = new ArrayList<GpuInfo>();
            try {
                if (string2.contains("win")) {
                    var14_12 = Hardware.detectWindowsHardware();
                    JsonObject jsonObject = PlainCraftAutoTune.asObject(var14_12.get("Cpu"));
                    string3 = PlainCraftAutoTune.getString(jsonObject, "Name");
                    n2 = PlainCraftAutoTune.getInt(jsonObject, "NumberOfCores", -1);
                    n3 = Math.max(n, PlainCraftAutoTune.getInt(jsonObject, "NumberOfLogicalProcessors", n));
                    n4 = PlainCraftAutoTune.getInt(jsonObject, "MaxClockSpeed", -1);
                    for (JsonElement jsonElement : PlainCraftAutoTune.asArray(var14_12.get("Gpus"))) {
                        JsonObject jsonObject2 = PlainCraftAutoTune.asObject(jsonElement);
                        arrayList.add(GpuInfo.fromDetected(PlainCraftAutoTune.getString(jsonObject2, "Name"), PlainCraftAutoTune.getLong(jsonObject2, "AdapterRAM", -1L) / 1024L / 1024L, PlainCraftAutoTune.getString(jsonObject2, "VideoProcessor"), PlainCraftAutoTune.getString(jsonObject2, "PNPDeviceID")));
                    }
                    bl = PlainCraftAutoTune.getBoolean((JsonObject)var14_12, "BatteryPresent", false) || PlainCraftAutoTune.hasLaptopChassis(PlainCraftAutoTune.asArray(var14_12.get("ChassisTypes")));
                } else if (string2.contains("mac")) {
                    string3 = PlainCraftAutoTune.runCommand(2000L, "sysctl", "-n", "machdep.cpu.brand_string").trim();
                    n2 = PlainCraftAutoTune.parsePositiveInt(PlainCraftAutoTune.runCommand(2000L, "sysctl", "-n", "hw.physicalcpu").trim(), -1);
                    n3 = Math.max(n, PlainCraftAutoTune.parsePositiveInt(PlainCraftAutoTune.runCommand(2000L, "sysctl", "-n", "hw.logicalcpu").trim(), n));
                    var14_12 = PlainCraftAutoTune.runCommand(2000L, "sysctl", "-n", "hw.model").trim().toLowerCase(Locale.ROOT);
                    bl = ((String)var14_12).contains("macbook");
                    arrayList.addAll(Hardware.detectMacGpus());
                } else {
                    var14_12 = Hardware.detectLinuxCpu();
                    string3 = ((CpuInfo)var14_12).name;
                    n2 = ((CpuInfo)var14_12).physicalCores;
                    n4 = ((CpuInfo)var14_12).maxClockMhz;
                    bl = Files.exists(Path.of("/sys/class/power_supply/BAT0", new String[0]), new LinkOption[0]) || Files.exists(Path.of("/sys/class/power_supply/BAT1", new String[0]), new LinkOption[0]);
                    arrayList.addAll(Hardware.detectLinuxGpus());
                }
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            boolean bl2 = fabricLoader.isModLoaded("c2me-opts-accel-opencl");
            int n5 = fabricLoader.getAllMods().size();
            return new Hardware(string, string3, n2, n3, n4, l, l2, bl, bl2, n5, arrayList);
        }

        String bestGpuName() {
            return this.bestGpu().name;
        }

        int bestGpuTier() {
            return this.bestGpu().tier;
        }

        boolean bestGpuIntegrated() {
            return this.bestGpu().integrated;
        }

        int bestGpuVramMb() {
            return this.bestGpu().vramMb;
        }

        GpuInfo bestGpu() {
            GpuInfo gpuInfo = this.gpus.getFirst();
            for (GpuInfo gpuInfo2 : this.gpus) {
                if (gpuInfo2.tier <= gpuInfo.tier && (gpuInfo2.tier != gpuInfo.tier || gpuInfo2.vramMb <= gpuInfo.vramMb)) continue;
                gpuInfo = gpuInfo2;
            }
            return gpuInfo;
        }

        JsonObject toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("osName", this.osName);
            jsonObject.addProperty("cpuName", this.cpuName);
            jsonObject.addProperty("physicalCores", (Number)this.physicalCores);
            jsonObject.addProperty("logicalProcessors", (Number)this.logicalProcessors);
            jsonObject.addProperty("maxClockMhz", (Number)this.maxClockMhz);
            jsonObject.addProperty("maxHeapMb", (Number)this.maxHeapMb);
            jsonObject.addProperty("totalPhysicalMemoryMb", (Number)this.totalPhysicalMemoryMb);
            jsonObject.addProperty("laptopLikely", Boolean.valueOf(this.laptopLikely));
            jsonObject.addProperty("c2meOpenclLoaded", Boolean.valueOf(this.c2meOpenclLoaded));
            jsonObject.addProperty("modCount", (Number)this.modCount);
            JsonArray jsonArray = new JsonArray();
            for (GpuInfo gpuInfo : this.gpus) {
                jsonArray.add((JsonElement)gpuInfo.toJson());
            }
            jsonObject.add("gpus", (JsonElement)jsonArray);
            return jsonObject;
        }

        private static long detectPhysicalMemoryMb() {
            OperatingSystemMXBean operatingSystemMXBean = ManagementFactory.getOperatingSystemMXBean();
            for (String string : new String[]{"getTotalMemorySize", "getTotalPhysicalMemorySize"}) {
                try {
                    Method method = operatingSystemMXBean.getClass().getMethod(string, new Class[0]);
                    Object object = method.invoke((Object)operatingSystemMXBean, new Object[0]);
                    if (!(object instanceof Number)) continue;
                    Number number = (Number)object;
                    return number.longValue() / 1024L / 1024L;
                }
                catch (ReflectiveOperationException | RuntimeException exception) {
                    // empty catch block
                }
            }
            return -1L;
        }

        private static JsonObject detectWindowsHardware() {
            String string = "$cpu=Get-CimInstance Win32_Processor -ErrorAction SilentlyContinue | Select-Object -First 1 Name,NumberOfCores,NumberOfLogicalProcessors,MaxClockSpeed;$gpus=@(Get-CimInstance Win32_VideoController -ErrorAction SilentlyContinue | ForEach-Object {[pscustomobject]@{Name=$_.Name;AdapterRAM=([UInt64]($_.AdapterRAM));VideoProcessor=$_.VideoProcessor;PNPDeviceID=$_.PNPDeviceID}});$enc=Get-CimInstance Win32_SystemEnclosure -ErrorAction SilentlyContinue | Select-Object -First 1;$battery=@(Get-CimInstance Win32_Battery -ErrorAction SilentlyContinue);[pscustomobject]@{Cpu=$cpu;Gpus=$gpus;ChassisTypes=@($enc.ChassisTypes);BatteryPresent=($battery.Count -gt 0)} | ConvertTo-Json -Compress -Depth 5";
            String string2 = PlainCraftAutoTune.runCommand(5000L, "powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", string);
            if (string2.isBlank()) {
                return new JsonObject();
            }
            JsonElement jsonElement = JsonParser.parseString((String)string2);
            return jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
        }

        private static CpuInfo detectLinuxCpu() {
            Path path = Path.of("/proc/cpuinfo", new String[0]);
            String string = "";
            int n = -1;
            if (Files.exists(path, new LinkOption[0])) {
                try {
                    for (String object2 : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                        int iOException = object2.indexOf(58);
                        if (iOException < 0) continue;
                        String string2 = object2.substring(0, iOException).trim();
                        String string3 = object2.substring(iOException + 1).trim();
                        if (string.isBlank() && string2.equalsIgnoreCase("model name")) {
                            string = string3;
                        }
                        if (n >= 0 || !string2.equalsIgnoreCase("cpu cores")) continue;
                        n = PlainCraftAutoTune.parsePositiveInt(string3, -1);
                    }
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
            int n3 = -1;
            Path path2 = Path.of("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq", new String[0]);
            if (Files.exists(path2, new LinkOption[0])) {
                try {
                    n3 = PlainCraftAutoTune.parsePositiveInt(Files.readString(path2, StandardCharsets.UTF_8).trim(), -1) / 1000;
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
            return new CpuInfo(string, n, n3);
        }

        private static List<GpuInfo> detectLinuxGpus() {
            ArrayList<GpuInfo> arrayList = new ArrayList<GpuInfo>();
            String string = PlainCraftAutoTune.runCommand(2500L, "sh", "-c", "command -v lspci >/dev/null 2>&1 && lspci | grep -Ei 'vga|3d|display' || true");
            for (String string2 : string.split("\\R")) {
                String string3 = string2.trim();
                if (string3.isBlank()) continue;
                arrayList.add(GpuInfo.fromDetected(string3, -1L, "", ""));
            }
            return arrayList;
        }

        private static List<GpuInfo> detectMacGpus() {
            ArrayList<GpuInfo> arrayList = new ArrayList<GpuInfo>();
            String string = PlainCraftAutoTune.runCommand(5000L, "system_profiler", "SPDisplaysDataType", "-json");
            if (!string.isBlank()) {
                try {
                    JsonObject jsonObject = JsonParser.parseString((String)string).getAsJsonObject();
                    for (JsonElement jsonElement : PlainCraftAutoTune.asArray(jsonObject.get("SPDisplaysDataType"))) {
                        JsonObject jsonObject2 = PlainCraftAutoTune.asObject(jsonElement);
                        String string2 = PlainCraftAutoTune.getString(jsonObject2, "sppci_model");
                        long l = PlainCraftAutoTune.parseVramMb(PlainCraftAutoTune.getString(jsonObject2, "spdisplays_vram"));
                        arrayList.add(GpuInfo.fromDetected(string2, l, "", ""));
                    }
                }
                catch (RuntimeException runtimeException) {
                    // empty catch block
                }
            }
            return arrayList;
        }
    }

    private static final class GpuInfo {
        final String name;
        final int vramMb;
        final int tier;
        final boolean integrated;
        final String videoProcessor;
        final String pnpDeviceId;

        private GpuInfo(String string, int n, int n2, boolean bl, String string2, String string3) {
            this.name = string.isBlank() ? "unknown" : string;
            this.vramMb = Math.max(-1, n);
            this.tier = PlainCraftAutoTune.clamp(n2, 0, 4);
            this.integrated = bl;
            this.videoProcessor = string2 == null ? "" : string2;
            this.pnpDeviceId = string3 == null ? "" : string3;
        }

        static GpuInfo unknown() {
            return new GpuInfo("unknown", -1, 2, false, "", "");
        }

        static GpuInfo fromDetected(String string, long l, String string2, String string3) {
            String string4 = string == null || string.isBlank() ? string2 : string;
            int n = l > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)l;
            String string5 = string4.toLowerCase(Locale.ROOT);
            boolean bl = PlainCraftAutoTune.containsAny(string5, "microsoft basic", "remote display", "virtual display", "llvmpipe", "software adapter");
            boolean bl2 = GpuInfo.isIntegratedGpu(string5);
            int n2 = bl ? 0 : GpuInfo.scoreGpu(string5, n, bl2);
            return new GpuInfo(string4, n, n2, bl2, string2, string3);
        }

        JsonObject toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("name", this.name);
            jsonObject.addProperty("vramMb", (Number)this.vramMb);
            jsonObject.addProperty("tier", (Number)this.tier);
            jsonObject.addProperty("integrated", Boolean.valueOf(this.integrated));
            jsonObject.addProperty("videoProcessor", this.videoProcessor);
            jsonObject.addProperty("pnpDeviceId", this.pnpDeviceId);
            return jsonObject;
        }

        private static boolean isIntegratedGpu(String string) {
            if (string.contains("intel") && !string.contains("arc")) {
                return true;
            }
            if (PlainCraftAutoTune.containsAny(string, "radeon graphics", "vega", "apu", "integrated")) {
                return !string.contains(" rx ");
            }
            return string.contains("apple m") || string.contains("apple gpu");
        }

        private static int scoreGpu(String string, int n, boolean bl) {
            int n2;
            int n3;
            int n4 = n3 = bl ? 1 : 2;
            if (PlainCraftAutoTune.containsAny(string, "rtx", "geforce")) {
                n2 = PlainCraftAutoTune.firstNumberAfter(string, "rtx\\s*");
                if (n2 <= 0) {
                    n2 = PlainCraftAutoTune.firstNumberAfter(string, "gtx\\s*");
                }
                n3 = Math.max(n3, GpuInfo.scoreNvidiaModel(n2, string.contains("rtx")));
                if (string.contains("mx")) {
                    n3 = Math.min(n3, 1);
                }
            }
            if (string.contains("radeon") || string.contains(" amd ")) {
                n2 = PlainCraftAutoTune.firstNumberAfter(string, "rx\\s*");
                if (n2 <= 0) {
                    n2 = PlainCraftAutoTune.firstNumberAfter(string, "radeon\\s+rx\\s*");
                }
                n3 = Math.max(n3, GpuInfo.scoreAmdModel(n2, bl));
            }
            if (string.contains("intel")) {
                if (string.contains("arc")) {
                    n2 = PlainCraftAutoTune.firstNumberAfter(string, "a");
                    n3 = Math.max(n3, n2 >= 700 ? 3 : (n2 >= 500 ? 2 : 1));
                } else if (string.contains("iris xe")) {
                    n3 = Math.max(n3, 1);
                } else if (string.contains("uhd") || string.contains("hd graphics")) {
                    n3 = Math.min(n3, 1);
                }
            }
            if (string.contains("apple m")) {
                n3 = Math.max(n3, PlainCraftAutoTune.containsAny(string, "ultra", "max") ? 4 : (PlainCraftAutoTune.containsAny(string, "pro") ? 3 : 2));
            }
            if (n >= 12288) {
                n3 = Math.max(n3, 4);
            } else if (n >= 8192) {
                n3 = Math.max(n3, 3);
            } else if (n >= 4096) {
                n3 = Math.max(n3, 2);
            } else if (n > 0 && n < 3072 && !bl) {
                n3 = Math.min(n3, 1);
            }
            if (bl) {
                n3 = Math.min(n3, string.contains("apple m") ? 3 : 2);
            }
            return PlainCraftAutoTune.clamp(n3, 0, 4);
        }

        private static int scoreNvidiaModel(int n, boolean bl) {
            if (n <= 0) {
                return bl ? 3 : 1;
            }
            int n2 = n / 1000;
            int n3 = n % 1000;
            if (n2 >= 5) {
                return n3 >= 70 ? 4 : 3;
            }
            if (n2 == 4) {
                return n3 >= 80 ? 4 : (n3 >= 60 ? 3 : 2);
            }
            if (n2 == 3) {
                return n3 >= 70 ? 3 : (n3 >= 60 ? 2 : 1);
            }
            if (n2 == 2) {
                return n3 >= 70 ? 3 : 2;
            }
            if (n2 == 1) {
                return n >= 1660 ? 2 : 1;
            }
            return 1;
        }

        private static int scoreAmdModel(int n, boolean bl) {
            if (bl) {
                return 1;
            }
            if (n <= 0) {
                return 2;
            }
            if (n >= 9000) {
                return 3;
            }
            if (n >= 7900) {
                return 4;
            }
            if (n >= 7700) {
                return 3;
            }
            if (n >= 7600) {
                return 2;
            }
            if (n >= 6800) {
                return 3;
            }
            if (n >= 6600) {
                return 2;
            }
            if (n >= 5600) {
                return 2;
            }
            return 1;
        }
    }

    private record ChunkyAutoGenPlan(String effectiveMode, int startupWorkingCount, int steadyWorkingCount, int startupRadiusChunks, int startupDelaySeconds) {
    }

    private record ChunkyPregenerationPlan(String requestedMode, String effectiveMode, boolean chunkyLoaded, boolean enabled, int maxWorkingCount, int effectiveC2meParallelism, int effectiveOpenclTasksPerDevice, boolean effectiveOpenclUseSmallerBatches) {
    }

    private record CpuInfo(String name, int physicalCores, int maxClockMhz) {
    }
}

