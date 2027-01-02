package local.plaincraftautotune;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VoxySubdivisionTest {
    private static final long SECOND = 1_000_000_000L;
    private final VoxySubdivision policy = new VoxySubdivision();
    private final Object dimension = new Object();

    private void moving(int seconds, int fps) {
        policy.track(dimension, seconds * 4, 0, 0, false, seconds * SECOND);
        policy.sample(fps, 60, 0, seconds * SECOND);
    }

    @Test void ignoreOneSlowWindowThenReduceDetailWithinAModestRange() {
        policy.track(dimension, 0, 0, 0, false, 0);
        moving(1, 20);
        assertEquals(72, policy.effective(72));
        moving(2, 60);
        moving(3, 45);
        assertEquals(72, policy.effective(72));
        moving(4, 45);
        assertEquals(76, policy.effective(72));
        moving(5, 45);
        moving(6, 45);
        assertEquals(80, policy.effective(72));
        moving(7, 24);
        assertEquals(88, policy.effective(72));
        moving(8, 24);
        assertEquals(96, policy.effective(72));
        moving(9, 54);
        assertEquals(88, policy.effective(72));
        moving(10, 60);
        assertEquals(84, policy.effective(72));
    }

    @Test void sustainedSevereDropsAreBoundedByTheLatestBasePlusSixty() {
        for (float baseline : new float[]{72f, 96f, 131.79999f, 36f, 250f}) {
            assertEquals(baseline, policy.effective(baseline));
            for (int second = 1; second <= 20; second++) moving(second, 20);
            float limit = Math.min(256f, baseline + 60);
            assertEquals(limit, policy.effective(baseline));
            moving(21, 60);
            assertEquals(limit - (baseline == 250f ? 4f : 8f), policy.effective(baseline), 0.0001f);
            for (int second = 22; second <= 32; second++) moving(second, 60);
            assertEquals(baseline, policy.effective(baseline));
        }
    }

    @Test void startCruiseOrEditSliderAtTheActualSettingWithoutCompounding() {
        moving(1, 20);
        moving(2, 20);
        assertEquals(80, policy.effective(72));
        policy.resetDetail();
        assertEquals(72, policy.effective(72));
        moving(3, 20);
        assertEquals(72, policy.effective(72));
        moving(4, 20);
        assertEquals(80, policy.effective(72));
        assertEquals(96, policy.effective(96));
        assertEquals(96, policy.effective(96));
        moving(5, 20);
        moving(6, 20);
        assertEquals(104, policy.effective(96));
        assertEquals(104, policy.effective(96));
    }

    @Test void respectsLimitsAndFinePlayerSettings() {
        assertEquals(250, policy.effective(250));
        moving(1, 20);
        moving(2, 20);
        assertEquals(256, policy.effective(250));
        assertEquals(36, policy.effective(36));
        moving(3, 20);
        moving(4, 20);
        assertEquals(44, policy.effective(36));
        assertEquals(28, policy.effective(28));
        policy.sample(60, 60, 0, 7 * SECOND);
        assertEquals(28, policy.effective(28));
    }

    @Test void standingStillRecoversGraduallyAndUsesTheLatestSliderValue() {
        moving(1, 20);
        moving(2, 20);
        policy.sample(46, 60, 0, 3 * SECOND);
        assertEquals(80, policy.effective(72));
        policy.sample(60, 60, 0, 4 * SECOND);
        assertEquals(76, policy.effective(72));
        policy.sample(60, 60, 0, 5 * SECOND);
        assertEquals(72, policy.effective(72));
        policy.sample(60, 60, 0, 6 * SECOND);
        assertEquals(68, policy.effective(72));
        policy.sample(60, 60, 0, 7 * SECOND);
        assertEquals(64, policy.effective(72));
        policy.track(dimension, 8, 0.03, 0, false, 8 * SECOND);
        assertEquals(64, policy.effective(72));
        policy.track(dimension, 8, 0.09, 0, false, 9 * SECOND);
        assertEquals(72, policy.effective(72));
    }

    @Test void respectsLowFpsCapsAndAvoidsExtraDetailDuringGcPressure() {
        policy.track(dimension, 0, 0, 0, false, 0);
        policy.sample(30, 30, 0, SECOND);
        assertEquals(128, policy.effective(128));
        policy.sample(30, 30, 0, 2 * SECOND);
        assertEquals(124, policy.effective(128));
        policy.sample(30, 30, 1, 3 * SECOND);
        assertEquals(128, policy.effective(128));
        policy.track(dimension, 0, 0, 8, false, 4 * SECOND);
        policy.sample(12, 30, 2, 4 * SECOND);
        policy.sample(12, 30, 2, 5 * SECOND);
        policy.sample(30, 30, 2, 7 * SECOND);
        assertEquals(136, policy.effective(128));
        policy.sample(15, 30, 0, 8 * SECOND);
        assertEquals(136, policy.effective(128));
    }

    @Test void pauseDimensionChangeAndDisconnectDoNotLeakFineOrCoarseOverrides() {
        policy.track(dimension, 8, 0, 0, false, 0);
        policy.track(dimension, 8, 0, 0, true, 100 * SECOND);
        policy.sample(60, 60, 0, 101 * SECOND);
        assertEquals(128, policy.effective(128));
        policy.sample(60, 60, 0, 102 * SECOND);
        assertEquals(124, policy.effective(128));
        Object otherDimension = new Object();
        policy.track(otherDimension, 8, 0, 0, false, 103 * SECOND);
        assertEquals(128, policy.effective(128));
        policy.sample(20, 60, 0, 104 * SECOND);
        assertEquals(128, policy.effective(128));
        policy.track(otherDimension, 10, 1, 0, false, 105 * SECOND);
        policy.sample(20, 60, 0, 105 * SECOND);
        assertEquals(136, policy.effective(128));
        policy.track(null, 0, 0, 0, false, 105 * SECOND);
        policy.sample(12, 60, 0, 106 * SECOND);
        assertEquals(128, policy.effective(128));
        assertEquals(131.79999f, policy.effective(131.79999f));
    }
}
