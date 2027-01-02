package local.plaincraftautotune;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.lang.management.MemoryUsage;
import java.util.List;

/** The same post-collection pressure for generation, LOD and map workers. */
final class HeapBudget {
    static final String PROPERTY = "plaincraft.autotune.heapPressure";
    static final String AFTER_GC = "plaincraft.autotune.afterGcPercent";
    private static final long SAMPLE_NANOS = 250_000_000L;
    private static final long BUSY_SAMPLE_NANOS = 100_000_000L;
    private static final long SECOND = 1_000_000_000L;
    private static final long RECOVERY_NANOS = 3 * SECOND;
    private final double stopUsage = stopPercent(Runtime.getRuntime().maxMemory()) / 100.0;

    // Match Chunky's admission boundary. Every extra 2 GiB allows one more percent.
    static int stopPercent(long maxBytes) {
        return 93 + Math.clamp((maxBytes >> 31) - 4, 0, 3);
    }

    // ZGC and Shenandoah expose concurrent cycles and pauses as separate counters.
    private final List<GarbageCollectorMXBean> collectors = ManagementFactory.getGarbageCollectorMXBeans().stream()
            .filter(collector -> !collector.getName().endsWith(" Cycles")).toList();
    private final List<MemoryPoolMXBean> pools = ManagementFactory.getMemoryPoolMXBeans().stream()
            .filter(pool -> pool.getType() == MemoryType.HEAP).toList();
    private long lastSample;
    private long lastCollections = -1;
    private long lastWindow;
    private long lastGcMillis;
    private double afterGc;
    private int publishedPercent = -1;
    private double pauseRatio;
    private int level;
    private long recoveryStart;

    int update(boolean inWorld, long now) {
        if (!inWorld) {
            level = 0;
            lastSample = lastWindow = recoveryStart = 0;
            lastCollections = -1;
            afterGc = pauseRatio = 0;
            publishRetained(-1);
            return 0;
        }
        long interval = level >= 2 ? BUSY_SAMPLE_NANOS : SAMPLE_NANOS;
        if (lastSample != 0 && now - lastSample < interval) return level;
        lastSample = now;
        Runtime runtime = Runtime.getRuntime();
        long maximum = runtime.maxMemory();
        long used = runtime.totalMemory() - runtime.freeMemory();
        long count = 0;
        long millis = 0;
        for (int i = 0; i < collectors.size(); i++) {
            GarbageCollectorMXBean collector = collectors.get(i);
            count += Math.max(0, collector.getCollectionCount());
            millis += Math.max(0, collector.getCollectionTime());
        }
        // Eden grows between collections. Basing pressure solely on that sawtooth
        // repeatedly shrinks and refills the same array pools during travel.
        boolean collected = count > lastCollections && lastCollections >= 0;
        if (count != lastCollections) {
            long retained = 0;
            for (int i = 0; i < pools.size(); i++) {
                MemoryUsage usage = pools.get(i).getCollectionUsage();
                if (usage != null) retained += usage.getUsed();
            }
            afterGc = (double) Math.min(retained, used) / maximum;
            // A collector with no pool statistics must not advertise a healthy empty heap.
            int percent = count > 0 && retained > 0 ? (int) (100 * afterGc) : -1;
            publishRetained(percent);
            lastCollections = count;
        }
        long elapsed = now - lastWindow;
        if (lastWindow == 0 || elapsed >= SECOND) {
            pauseRatio = lastWindow == 0 ? 0 : (millis - lastGcMillis) * 1_000_000.0 / elapsed;
            lastGcMillis = millis;
            lastWindow = now;
        }
        return sample(now, (double) used / maximum, afterGc, pauseRatio, collected);
    }

    void publishRetained(int percent) {
        if (publishedPercent == percent) return;
        if (percent < 0) System.clearProperty(AFTER_GC);
        else System.setProperty(AFTER_GC, Integer.toString(percent));
        publishedPercent = percent;
    }

    int sample(long now, double used, double retained, double gcFraction) {
        return sample(now, used, retained, gcFraction, false);
    }

    int sample(long now, double used, double retained, double gcFraction, boolean collected) {
        int requested = 0;
        // A long collection during class loading can leave most of the heap empty.
        // Only escalate for pause time when the live set also consumes headroom.
        boolean littleHeadroom = retained >= .60;
        if (used >= stopUsage || retained >= .86 || (littleHeadroom && gcFraction >= .12)) requested = 3;
        else if (retained >= .78 || (littleHeadroom && gcFraction >= .06)) requested = 2;
        else if (retained >= .70 || (littleHeadroom && gcFraction >= .03)) requested = 1;

        // One full Eden can stop admissions. Once a new GC actually frees space,
        // allow in-flight C2ME tasks to drain without a three-second CPU clamp.
        if (level == 3 && requested < 2 && collected && retained > 0 && retained <= .75
                && used < stopUsage - .04 && gcFraction < .06) {
            level = 2;
            recoveryStart = now;
        } else if (requested >= level) {
            level = requested;
            recoveryStart = 0;
        } else if (recoveryStart == 0) {
            recoveryStart = now;
        } else if (now - recoveryStart >= RECOVERY_NANOS) {
            level--;
            recoveryStart = now;
        }
        return level;
    }
}
