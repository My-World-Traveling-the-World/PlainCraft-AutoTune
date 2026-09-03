/*
 * Decompiled with CFR 0.152.
 */
package local.plaincraftautotune;

import com.sun.management.HotSpotDiagnosticMXBean;
import com.sun.management.OperatingSystemMXBean;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

public final class ZgcMemoryGovernor {
    private static final long MEBIBYTE = 0x100000L;
    private static final long GIBIBYTE = 0x40000000L;
    private static final String PREFIX = "plaincraft.zgc.";
    private static final Object LOCK = new Object();
    private static volatile boolean initialized;
    private static volatile boolean enabled;
    private static volatile HotSpotDiagnosticMXBean diagnostic;
    private static volatile Plan plan;
    private static volatile ScheduledExecutorService scheduler;
    private static volatile int activeChunkyTasks;
    private static volatile long restoreEpoch;
    private static volatile long currentSoftMaxMiB;

    private ZgcMemoryGovernor() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void initialize(Path path) {
        Object object = LOCK;
        synchronized (object) {
            if (initialized) {
                return;
            }
            initialized = true;
            try {
                Settings settings = Settings.load(path.resolve("plaincraft-zgc-memory.properties"));
                long l = ZgcMemoryGovernor.detectTotalPhysicalMemoryMiB();
                long l2 = Math.max(1L, Runtime.getRuntime().maxMemory() / 0x100000L);
                plan = Plan.create(l, l2, settings);
                ZgcMemoryGovernor.publishPlan("initializing");
                if (!settings.enabled) {
                    ZgcMemoryGovernor.disable("configuration-disabled");
                    return;
                }
                if (ZgcMemoryGovernor.plan.nominalMemoryGiB < 16) {
                    ZgcMemoryGovernor.disable("unsupported-physical-memory-" + ZgcMemoryGovernor.plan.nominalMemoryGiB + "GiB");
                    System.out.println("[PlainCraft AutoTune] ZGC memory governor requires at least 16 GiB physical memory; detected " + ZgcMemoryGovernor.plan.nominalMemoryGiB + " GiB. Dynamic SoftMax management is disabled.");
                    return;
                }
                diagnostic = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
                if (diagnostic == null || !Boolean.parseBoolean(diagnostic.getVMOption("UseZGC").getValue())) {
                    ZgcMemoryGovernor.disable("zgc-not-active");
                    System.out.println("[PlainCraft AutoTune] ZGC memory governor is idle because UseZGC is not active.");
                    return;
                }
                scheduler = Executors.newSingleThreadScheduledExecutor(new GovernorThreadFactory());
                enabled = true;
                ZgcMemoryGovernor.applySoftMaxLocked(ZgcMemoryGovernor.plan.normalSoftMaxMiB, "normal", "startup");
                System.out.println("[PlainCraft AutoTune] ZGC memory governor active: physical=" + ZgcMemoryGovernor.plan.nominalMemoryGiB + "GiB, max=" + ZgcMemoryGovernor.plan.maxHeapMiB + "MiB, normal=" + ZgcMemoryGovernor.plan.normalSoftMaxMiB + "MiB, chunky=" + ZgcMemoryGovernor.plan.chunkySoftMaxMiB + "MiB, restoreDelay=" + ZgcMemoryGovernor.plan.restoreDelaySeconds + "s, overrides=" + ZgcMemoryGovernor.plan.manualOverrides + ".");
            }
            catch (Throwable throwable) {
                ZgcMemoryGovernor.disable("initialization-failed");
                System.err.println("[PlainCraft AutoTune] ZGC memory governor initialization failed: " + throwable.getMessage());
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void enterChunkyPhase() {
        Object object = LOCK;
        synchronized (object) {
            if (!enabled) {
                return;
            }
            ++restoreEpoch;
            if (++activeChunkyTasks == 1) {
                ZgcMemoryGovernor.applySoftMaxLocked(ZgcMemoryGovernor.plan.chunkySoftMaxMiB, "chunky", "Chunky task started");
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void exitChunkyPhase() {
        Object object = LOCK;
        synchronized (object) {
            if (!enabled) {
                return;
            }
            if (activeChunkyTasks > 0) {
                --activeChunkyTasks;
            }
            if (activeChunkyTasks != 0) {
                return;
            }
            long l = ++restoreEpoch;
            System.setProperty("plaincraft.zgc.phase", "cooldown");
            ScheduledExecutorService scheduledExecutorService = scheduler;
            if (scheduledExecutorService == null || ZgcMemoryGovernor.plan.restoreDelaySeconds <= 0) {
                ZgcMemoryGovernor.restoreNormal(l);
                return;
            }
            scheduledExecutorService.schedule(() -> ZgcMemoryGovernor.restoreNormal(l), (long)ZgcMemoryGovernor.plan.restoreDelaySeconds, TimeUnit.SECONDS);
            System.out.println("[PlainCraft AutoTune] ZGC normal SoftMax restore scheduled in " + ZgcMemoryGovernor.plan.restoreDelaySeconds + " seconds.");
        }
    }

    public static String summary() {
        Plan plan = ZgcMemoryGovernor.plan;
        if (!enabled) {
            return "disabled(" + System.getProperty("plaincraft.zgc.reason", plan.reason) + ")";
        }
        return currentSoftMaxMiB + "MiB/" + plan.phase + " normal=" + plan.normalSoftMaxMiB + " chunky=" + plan.chunkySoftMaxMiB;
    }

    static long[] calculateAutomaticTargets(long l, long l2) {
        long l3;
        long l4;
        long l5 = Math.max(1L, l2);
        int n = (int)Math.max(1L, Math.round((double)l / 1024.0));
        if (n < 16) {
            return new long[]{l5, l5, n};
        }
        if (n < 20) {
            l4 = ZgcMemoryGovernor.clamp(Math.round((double)l5 * 0.72), 6144L, 7680L);
            l3 = Math.min(l5, 10240L);
        } else if (n < 28) {
            l4 = ZgcMemoryGovernor.clamp(Math.round((double)l5 * 0.72), 8192L, 10240L);
            l3 = Math.min(l5, 14336L);
        } else if (n < 40) {
            l4 = ZgcMemoryGovernor.clamp(Math.round((double)l5 * 0.7), 10240L, 12288L);
            l3 = Math.min(l5, 17408L);
        } else {
            l4 = ZgcMemoryGovernor.clamp(Math.round((double)l5 * 0.68), 13312L, 16384L);
            l3 = Math.min(l5, 22528L);
        }
        l4 = Math.min(l5, ZgcMemoryGovernor.alignMiB(l4));
        l3 = Math.min(l5, Math.max(l4, ZgcMemoryGovernor.alignMiB(l3)));
        return new long[]{l4, l3, n};
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void restoreNormal(long l) {
        Object object = LOCK;
        synchronized (object) {
            if (!enabled || activeChunkyTasks != 0 || restoreEpoch != l) {
                return;
            }
            ZgcMemoryGovernor.applySoftMaxLocked(ZgcMemoryGovernor.plan.normalSoftMaxMiB, "normal", "Chunky cooldown completed");
        }
    }

    private static void applySoftMaxLocked(long l, String string, String string2) {
        long l2 = ZgcMemoryGovernor.clamp(l, 1L, ZgcMemoryGovernor.plan.maxHeapMiB);
        try {
            if (currentSoftMaxMiB != l2) {
                diagnostic.setVMOption("SoftMaxHeapSize", Long.toString(l2 * 0x100000L));
                currentSoftMaxMiB = l2;
                System.out.println("[PlainCraft AutoTune] ZGC SoftMax=" + l2 + "MiB phase=" + string + " reason=" + string2 + ".");
            }
            plan = plan.withPhase(string);
            ZgcMemoryGovernor.publishPlan(string2);
        }
        catch (RuntimeException runtimeException) {
            ZgcMemoryGovernor.disable("softmax-update-failed");
            System.err.println("[PlainCraft AutoTune] Failed to set ZGC SoftMaxHeapSize: " + runtimeException.getMessage());
        }
    }

    private static void publishPlan(String string) {
        Plan plan = ZgcMemoryGovernor.plan;
        System.setProperty("plaincraft.zgc.governor.enabled", Boolean.toString(enabled));
        System.setProperty("plaincraft.zgc.reason", string);
        System.setProperty("plaincraft.zgc.phase", plan.phase);
        System.setProperty("plaincraft.zgc.totalMemoryGiB", Integer.toString(plan.nominalMemoryGiB));
        System.setProperty("plaincraft.zgc.maxHeapMiB", Long.toString(plan.maxHeapMiB));
        System.setProperty("plaincraft.zgc.normalSoftMaxMiB", Long.toString(plan.normalSoftMaxMiB));
        System.setProperty("plaincraft.zgc.chunkySoftMaxMiB", Long.toString(plan.chunkySoftMaxMiB));
        System.setProperty("plaincraft.zgc.softMaxMiB", Long.toString(currentSoftMaxMiB));
    }

    private static void disable(String string) {
        enabled = false;
        System.setProperty("plaincraft.zgc.governor.enabled", "false");
        System.setProperty("plaincraft.zgc.reason", string);
        System.setProperty("plaincraft.zgc.phase", "disabled");
    }

    private static long detectTotalPhysicalMemoryMiB() {
        OperatingSystemMXBean operatingSystemMXBean;
        long l;
        java.lang.management.OperatingSystemMXBean operatingSystemMXBean2 = ManagementFactory.getOperatingSystemMXBean();
        if (operatingSystemMXBean2 instanceof OperatingSystemMXBean && (l = (operatingSystemMXBean = (OperatingSystemMXBean)operatingSystemMXBean2).getTotalMemorySize()) > 0L) {
            return l / 0x100000L;
        }
        return Math.max(1L, Runtime.getRuntime().maxMemory() * 2L / 0x100000L);
    }

    private static long alignMiB(long l) {
        return Math.max(1L, (l + 8L) / 16L * 16L);
    }

    private static long clamp(long l, long l2, long l3) {
        return Math.max(l2, Math.min(l3, l));
    }

    static {
        plan = Plan.disabled("not-initialized");
    }

    private record Settings(boolean enabled, int normalSoftMaxPercent, int chunkySoftMaxPercent, long normalSoftMaxMiB, long chunkySoftMaxMiB, int restoreDelaySeconds) {
        static Settings load(Path path) throws IOException {
            Properties properties = new Properties();
            if (Files.isRegularFile(path, new LinkOption[0])) {
                try (BufferedReader bufferedReader = Files.newBufferedReader(path, StandardCharsets.UTF_8);){
                    properties.load(bufferedReader);
                }
            }
            boolean bl = false;
            bl |= Settings.putDefault(properties, "enabled", "true");
            bl |= Settings.putDefault(properties, "normalSoftMaxPercent", "0");
            bl |= Settings.putDefault(properties, "chunkySoftMaxPercent", "0");
            bl |= Settings.putDefault(properties, "normalSoftMaxMiB", "0");
            bl |= Settings.putDefault(properties, "chunkySoftMaxMiB", "0");
            if (bl |= Settings.putDefault(properties, "restoreDelaySeconds", "60")) {
                Settings.write(path, properties);
            }
            return new Settings(Boolean.parseBoolean(properties.getProperty("enabled", "true")), Settings.readInt(properties, "normalSoftMaxPercent", 0, 0, 100), Settings.readInt(properties, "chunkySoftMaxPercent", 0, 0, 100), Settings.readLong(properties, "normalSoftMaxMiB", 0L, 0L, Long.MAX_VALUE), Settings.readLong(properties, "chunkySoftMaxMiB", 0L, 0L, Long.MAX_VALUE), Settings.readInt(properties, "restoreDelaySeconds", 60, 0, 600));
        }

        private static boolean putDefault(Properties properties, String string, String string2) {
            if (properties.containsKey(string)) {
                return false;
            }
            properties.setProperty(string, string2);
            return true;
        }

        private static int readInt(Properties properties, String string, int n, int n2, int n3) {
            try {
                return (int)ZgcMemoryGovernor.clamp(Integer.parseInt(properties.getProperty(string, "")), n2, n3);
            }
            catch (NumberFormatException numberFormatException) {
                return n;
            }
        }

        private static long readLong(Properties properties, String string, long l, long l2, long l3) {
            try {
                return ZgcMemoryGovernor.clamp(Long.parseLong(properties.getProperty(string, "")), l2, l3);
            }
            catch (NumberFormatException numberFormatException) {
                return l;
            }
        }

        private static void write(Path path, Properties properties) throws IOException {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Path path2 = path.resolveSibling(String.valueOf(path.getFileName()) + ".tmp");
            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path2, StandardCharsets.UTF_8, new OpenOption[0]);){
                properties.store(bufferedWriter, "PlainCraft dynamic ZGC memory governor");
            }
            try {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private record Plan(long maxHeapMiB, long normalSoftMaxMiB, long chunkySoftMaxMiB, int nominalMemoryGiB, int restoreDelaySeconds, boolean manualOverrides, String phase, String reason) {
        static Plan create(long l, long l2, Settings settings) {
            long[] lArray = ZgcMemoryGovernor.calculateAutomaticTargets(l, l2);
            long l3 = Plan.applyOverride(lArray[0], settings.normalSoftMaxPercent, settings.normalSoftMaxMiB, l2);
            long l4 = Plan.applyOverride(lArray[1], settings.chunkySoftMaxPercent, settings.chunkySoftMaxMiB, l2);
            l3 = ZgcMemoryGovernor.clamp(l3, 1L, l2);
            l4 = ZgcMemoryGovernor.clamp(Math.max(l3, l4), 1L, l2);
            boolean bl = settings.normalSoftMaxPercent > 0 || settings.chunkySoftMaxPercent > 0 || settings.normalSoftMaxMiB > 0L || settings.chunkySoftMaxMiB > 0L;
            return new Plan(l2, l3, l4, (int)lArray[2], settings.restoreDelaySeconds, bl, "normal", "ready");
        }

        static Plan disabled(String string) {
            return new Plan(1L, 1L, 1L, 0, 60, false, "disabled", string);
        }

        Plan withPhase(String string) {
            return new Plan(this.maxHeapMiB, this.normalSoftMaxMiB, this.chunkySoftMaxMiB, this.nominalMemoryGiB, this.restoreDelaySeconds, this.manualOverrides, string, this.reason);
        }

        private static long applyOverride(long l, int n, long l2, long l3) {
            if (l2 > 0L) {
                return l2;
            }
            if (n > 0) {
                return Math.round((double)(l3 * ZgcMemoryGovernor.clamp(n, 1L, 100L)) / 100.0);
            }
            return l;
        }
    }

    private static final class GovernorThreadFactory
    implements ThreadFactory {
        private GovernorThreadFactory() {
        }

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "PlainCraft ZGC memory governor");
            thread.setDaemon(true);
            thread.setPriority(4);
            return thread;
        }
    }
}

