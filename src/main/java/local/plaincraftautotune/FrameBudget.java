package local.plaincraftautotune;

import java.lang.management.ManagementFactory;
import java.util.Locale;

/** Shared client load signals, sampled on the frame clock without a polling thread. */
public final class FrameBudget {
    // Process-local contract. Absent = original scheduling, 1 = normal, 2 = busy, 3 = constrained.
    private static final String PROPERTY = "plaincraft.autotune.framePressure";
    private static final long SECOND = 1_000_000_000L;
    private static final int PROCESSORS = Runtime.getRuntime().availableProcessors();
    private static final java.lang.management.OperatingSystemMXBean OS = ManagementFactory.getOperatingSystemMXBean();
    static volatile boolean enabled;
    private static int pressure;
    private static int heapPressure = -1;
    private static final HeapBudget HEAP = new HeapBudget();
    private static final FrameBudget GAME = new FrameBudget();

    private final VoxySubdivision subdivision = new VoxySubdivision();
    private long start;
    private long startCpu;
    private long lastReport;
    private long burstStart;
    private long lastFrame;
    private long lastSlowFrame;
    private long lastStutter;
    private int burstFrames;
    private int frames;
    private int level;
    private int healthyWindows;

    public static void frame(boolean inWorld, boolean localServer, boolean idle, int fpsLimit) {
        frame(inWorld, localServer, idle, fpsLimit, null, 0, 0, 0);
    }

    public static void frame(boolean inWorld, boolean localServer, boolean idle, int fpsLimit,
                             Object dimension, double x, double y, double z) {
        // The integrated server builds the world while client.level is still null.
        // Dynamic frame protection is optional. Heap sampling follows world lifetime.
        boolean monitorHeap = inWorld || localServer;
        if (!monitorHeap && heapPressure < 0 && pressure == 0) return;
        long now = System.nanoTime();
        GAME.subdivision.track(enabled && inWorld ? dimension : null, x, y, z, idle, now);
        int heap = HEAP.update(monitorHeap, now);
        int nextHeap = monitorHeap ? heap : -1;
        if (nextHeap != heapPressure) {
            if (monitorHeap) System.setProperty(HeapBudget.PROPERTY, Integer.toString(heap));
            else System.clearProperty(HeapBudget.PROPERTY);
            heapPressure = nextHeap;
        }
        int next = GAME.measure(enabled && inWorld, idle, fpsLimit, now);
        if (pressure != next) {
            pressure = next;
            if (next == 0) System.clearProperty(PROPERTY);
            else System.setProperty(PROPERTY, Integer.toString(next));
        }
    }

    public static float voxySubdivision(float configured) {
        return enabled ? GAME.subdivision.effective(configured) : configured;
    }

    public static void beginCruise() {
        GAME.subdivision.resetDetail();
    }

    static int targetFps(int fpsLimit) {
        return fpsLimit > 0 ? Math.min(fpsLimit, 60) : 60;
    }

    int measure(boolean inWorld, boolean idle, int fpsLimit, long now) {
        if (!inWorld || idle) {
            start = burstStart = 0;
            lastFrame = lastSlowFrame = lastStutter = 0;
            frames = burstFrames = healthyWindows = 0;
            level = inWorld ? 3 : 0;
            return level;
        }
        if (start == 0) {
            start = burstStart = lastFrame = now;
            startCpu = cpuTime();
            level = 2;
            return level;
        }
        frames++;
        burstFrames++;
        // Averages can hide a pair of slow frames among many fast ones. Yield
        // immediately, without starting the five-second load recovery clock.
        if (now - lastFrame > SECOND * 3 / (2 * targetFps(fpsLimit))) {
            if (lastSlowFrame != 0 && now - lastSlowFrame <= SECOND / 4) lastStutter = now;
            lastSlowFrame = now;
        }
        lastFrame = now;
        boolean stuttering = lastStutter != 0 && now - lastStutter < SECOND / 2;
        long burst = now - burstStart;
        if (burst >= SECOND / 4) {
            // Stop admitting extra background work while the next full CPU sample is pending.
            reactToBurst(burstFrames, burst, fpsLimit);
            burstStart = now;
            burstFrames = 0;
        }
        long elapsed = now - start;
        if (elapsed < SECOND) return stuttering ? 3 : level;
        long cpu = cpuTime();
        double load = cpu < 0 || startCpu < 0 ? 0 : (double) (cpu - startCpu) / elapsed / PROCESSORS;
        double host = OS instanceof com.sun.management.OperatingSystemMXBean bean ? bean.getCpuLoad() : -1;
        double fps = frames * (double) SECOND / elapsed;
        start = now;
        startCpu = cpu;
        frames = 0;
        sample(fps, load, host, fpsLimit);
        subdivision.sample(fps, fpsLimit, heapPressure, now);
        int effective = stuttering ? 3 : level;
        if (lastReport == 0 || now - lastReport >= 30 * SECOND) {
            System.out.println(String.format(Locale.ROOT,
                    "[PlainCraft AutoTune] frame budget=%d fps=%.1f processCpu=%.1f%% hostCpu=%.1f%% heapPressure=%d afterGcPercent=%s voxyScale=%.3f stutter=%b",
                    effective, fps, load * 100, host * 100, heapPressure, System.getProperty(HeapBudget.AFTER_GC, "-"),
                    subdivision.scale(), stuttering));
            lastReport = now;
        }
        return effective;
    }

    private static long cpuTime() {
        return OS instanceof com.sun.management.OperatingSystemMXBean bean ? bean.getProcessCpuTime() : -1;
    }

    int reactToBurst(int count, long nanos, int fpsLimit) {
        if (level == 3) return level;
        int target = targetFps(fpsLimit);
        double ratio = count * (double) SECOND / (target * nanos);
        int requested = ratio < .50 ? 3 : ratio < .75 ? 2 : 1;
        if (requested > level) {
            level = requested;
            healthyWindows = 0;
        }
        return level;
    }

    int sample(double fps, double load, double host, int fpsLimit) {
        int target = targetFps(fpsLimit);
        int requested = 1;
        if (fps < target * 0.55 || load >= 0.80 || host >= 0.95) requested = 3;
        else if (fps < target * 0.85 || load >= 0.60 || host >= 0.85) requested = 2;

        if (requested >= level) {
            level = requested;
            healthyWindows = 0;
        } else if (++healthyWindows >= 5) {
            level--;
            healthyWindows = 0;
        }
        return level;
    }
}
