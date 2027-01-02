package local.plaincraftautotune;

/** Render-thread policy. A larger projected size keeps a coarser LOD for longer. */
final class VoxySubdivision {
    private static final long SETTLE_NANOS = 2_000_000_000L;
    private static final double MOTION_DISTANCE_SQUARED = 0.08 * 0.08;
    private static final float MAX_EXTRA_SIZE = 60.0f;
    private Object dimension;
    private double x;
    private double y;
    private double z;
    private long lastMotion;
    private float baseline = PlainCraftAutoTune.DEFAULT_VOXY_SUBDIVISION;
    private boolean previousSampleLow;
    private float offset;

    void resetDetail() {
        previousSampleLow = false;
        offset = 0;
    }

    void track(Object dimension, double x, double y, double z, boolean idle, long now) {
        // Keep only the dimension key. A player or level would retain the world.
        if (this.dimension != dimension) {
            this.dimension = dimension;
            resetDetail();
        } else {
            if (dimension == null) return;
            if (idle) {
                previousSampleLow = false;
                lastMotion = now;
                return;
            }
            double dx = x - this.x;
            double dy = y - this.y;
            double dz = z - this.z;
            // Compare with the last significant position so slow travel accumulates.
            if (dx * dx + dy * dy + dz * dz < MOTION_DISTANCE_SQUARED) return;
            if (offset < 0) offset = 0;
        }
        this.x = x;
        this.y = y;
        this.z = z;
        lastMotion = now;
    }

    void sample(double fps, int fpsLimit, int heapPressure, long now) {
        if (dimension == null) return;
        double ratio = fps / FrameBudget.targetFps(fpsLimit);
        boolean stopped = now - lastMotion >= SETTLE_NANOS;
        // FrameBudget sheds background work first. Wait for two low windows
        // before changing visible detail, including during fast flight.
        if (!stopped && ratio < 0.85) {
            if (previousSampleLow) {
                if (ratio < 0.60) {
                    offset = Math.min(offset + 8, MAX_EXTRA_SIZE);
                } else if (offset < 8) {
                    offset = Math.min(offset + 4, 8);
                } else if (ratio >= 0.75 && heapPressure < 2) {
                    offset = Math.max(offset - 4, 8);
                }
                // A slider near the maximum must be able to recover immediately.
                offset = Math.min(offset, 256.0f - baseline);
            }
            previousSampleLow = true;
            return;
        }
        previousSampleLow = false;
        if (ratio < 0.85 || heapPressure > 0) offset = Math.max(offset, 0);
        if (heapPressure >= 2 || ratio < 0.75) return;
        int target = stopped || ratio >= 0.95 ? 0 : 8;
        if (stopped && ratio >= 0.95 && heapPressure == 0) target = -8;
        if (offset > target) {
            offset = Math.max(target, offset - (offset > 16 ? 8 : 4));
        }
    }

    float effective(float configured) {
        if (configured != baseline) {
            resetDetail();
            baseline = configured;
        }
        return adjustedSize();
    }

    private float adjustedSize() {
        return Math.clamp(baseline + offset, 28.0f, 256.0f);
    }

    float scale() {
        return baseline > 0 ? adjustedSize() / baseline : 1.0f;
    }
}
