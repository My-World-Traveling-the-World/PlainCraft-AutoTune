package local.plaincraftautotune;

import java.lang.management.ManagementFactory;
import java.util.Locale;

/** One decision per second for work competing with the game. No polling thread. */
public final class FrameBudget {
    // Process-local contract. Absent = original scheduling, 1 = normal, 2 = busy, 3 = constrained.
    private static final String PROPERTY = "plaincraft.autotune.framePressure";
    private static final long SECOND = 1_000_000_000L;
    private static final int PROCESSORS = Runtime.getRuntime().availableProcessors();
    private static final java.lang.management.OperatingSystemMXBean OS = ManagementFactory.getOperatingSystemMXBean();
    static volatile boolean enabled;
    private static int pressure;
    private static final FrameBudget GAME = new FrameBudget();

    private long start;
    private long startCpu;
    private long lastReport;
    private int frames;
    private int level;
    private int healthyWindows;

    public static void frame(boolean inWorld, boolean idle, int fpsLimit) {
        if (!enabled) return;
        int next = GAME.measure(inWorld, idle, fpsLimit, System.nanoTime());
        if (pressure != next) {
            pressure = next;
            if (next == 0) System.clearProperty(PROPERTY);
            else System.setProperty(PROPERTY, Integer.toString(next));
        }
    }

    private int measure(boolean inWorld, boolean idle, int fpsLimit, long now) {
        if (!inWorld || idle) {
            start = 0;
            frames = healthyWindows = 0;
            level = inWorld ? 3 : 0;
            return level;
        }
        if (start == 0) {
            start = now;
            startCpu = cpuTime();
            level = 2;
            return level;
        }
        frames++;
        long elapsed = now - start;
        if (elapsed < SECOND) return level;
        long cpu = cpuTime();
        double load = cpu < 0 || startCpu < 0 ? 0 : (double) (cpu - startCpu) / elapsed / PROCESSORS;
        double fps = frames * (double) SECOND / elapsed;
        start = now;
        startCpu = cpu;
        frames = 0;
        sample(fps, load, fpsLimit);
        if (lastReport == 0 || now - lastReport >= 30 * SECOND) {
            System.out.printf(Locale.ROOT, "[PlainCraft AutoTune] frame budget=%d fps=%.1f processCpu=%.1f%%%n",
                    level, fps, load * 100);
            lastReport = now;
        }
        return level;
    }

    private static long cpuTime() {
        return OS instanceof com.sun.management.OperatingSystemMXBean bean ? bean.getProcessCpuTime() : -1;
    }

    int sample(double fps, double load, int fpsLimit) {
        int target = fpsLimit > 0 ? Math.min(fpsLimit, 60) : 60;
        int requested = 1;
        if (fps < target * 0.55 || load >= 0.80) requested = 3;
        else if (fps < target * 0.85 || load >= 0.60) requested = 2;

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
