package local.plaincraftautotune;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FrameBudgetTest {
    @Test void smallHeapsDrainWritesEarlierAndReleaseWorkersAfterCollection() {
        assertEquals(93, HeapBudget.stopPercent(8L << 30));
        assertEquals(94, HeapBudget.stopPercent(10L << 30));
        assertEquals(95, HeapBudget.stopPercent(12L << 30));
        assertEquals(96, HeapBudget.stopPercent(16L << 30));
        assertEquals(768, PlainCraftAutoTuneSafetyGuard.chunkDataCacheSoftLimit(2176, 8192));
        assertEquals(1024, PlainCraftAutoTuneSafetyGuard.chunkDataCacheSoftLimit(2176, 10240));
        assertEquals(1536, PlainCraftAutoTuneSafetyGuard.chunkDataCacheSoftLimit(2176, 16384));
        HeapBudget budget = new HeapBudget();
        assertEquals(3, budget.sample(1, .97, .70, .04, false));
        assertEquals(3, budget.sample(2, .82, .70, .04, false));
        assertEquals(3, budget.sample(3, .82, .80, .04, true));
        assertEquals(2, budget.sample(4, .78, .70, .04, true));
    }

    @Test void repeatedLongFramesYieldBrieflyEvenWhenAverageFpsIsHigh() {
        var budget = new FrameBudget();
        long ms = 1_000_000L;
        assertEquals(2, budget.measure(true, false, 60, ms));
        assertEquals(2, budget.measure(true, false, 60, 34 * ms));
        for (int i = 44; i < 104; i += 10) assertEquals(2, budget.measure(true, false, 60, i * ms));
        assertEquals(3, budget.measure(true, false, 60, 124 * ms));
        for (int i = 134; i < 624; i += 10) assertEquals(3, budget.measure(true, false, 60, i * ms));
        assertEquals(2, budget.measure(true, false, 60, 624 * ms));
        budget.measure(true, true, 60, 650 * ms);
        assertEquals(2, budget.measure(true, false, 60, 690 * ms));
        assertEquals(2, budget.measure(true, false, 60, 720 * ms));
        assertEquals(0, budget.measure(false, false, 60, 730 * ms));
        for (int i = 1; i < 18; i++) assertEquals(2, budget.measure(true, false, 30, 34 * i * ms));
    }

    @Test void theShortWindowShedsBackgroundWorkWithoutDefeatingTheFpsLimit() {
        FrameBudget budget = new FrameBudget();
        assertEquals(1, budget.sample(60, .2, .5, 60));
        assertEquals(1, budget.reactToBurst(7, 250_000_000L, 30));
        assertEquals(2, budget.reactToBurst(10, 250_000_000L, 60));
        assertEquals(3, budget.reactToBurst(6, 250_000_000L, 60));
        assertEquals(3, budget.reactToBurst(16, 250_000_000L, 60));
        assertEquals(3, budget.sample(60, .2, .5, 60));
    }

    @Test void afterCollectionPercentIsLimitedToOneSession() {
        HeapBudget budget = new HeapBudget();
        try {
            budget.publishRetained(81);
            assertEquals("81", System.getProperty(HeapBudget.AFTER_GC));
            budget.publishRetained(86);
            assertEquals("86", System.getProperty(HeapBudget.AFTER_GC));
        } finally {
            budget.update(false, 1L);
        }
        assertNull(System.getProperty(HeapBudget.AFTER_GC));
    }

    @Test void reactsToEitherBottleneckAndRecoversGradually() {
        FrameBudget budget = new FrameBudget();
        assertEquals(1, budget.sample(30, .2, -1, 30));
        assertEquals(2, budget.sample(60, .65, .7, 260));
        assertEquals(3, budget.sample(60, .81, .82, 260));
        for (int i = 0; i < 4; i++) assertEquals(3, budget.sample(60, .2, .4, 260));
        assertEquals(3, budget.sample(7, .2, .4, 260));
        for (int i = 0; i < 4; i++) assertEquals(3, budget.sample(60, .2, .4, 260));
        assertEquals(2, budget.sample(60, .2, .4, 260));
        for (int i = 0; i < 5; i++) budget.sample(60, .2, .4, 260);
        assertEquals(1, budget.sample(60, .2, .4, 260));
        assertEquals(2, budget.sample(60, .42, .87, 260));
        assertEquals(3, budget.sample(53, .65, .97, 260));
    }

    @Test void reactsToRetainedHeapAndPausesWithoutOscillatingWithEden() {
        HeapBudget budget = new HeapBudget();
        long second = 1_000_000_000L;
        assertEquals(0, budget.sample(1, .62, .35, .20));
        assertEquals(0, budget.sample(second, .90, .61, .01));
        assertEquals(1, budget.sample(2 * second, .84, .71, .01));
        assertEquals(2, budget.sample(3 * second, .89, .79, .02));
        assertEquals(3, budget.sample(4 * second, .91, .87, .05));
        assertEquals(3, budget.sample(5 * second, .67, .61, .18));
        assertEquals(3, budget.sample(6 * second, .62, .61, .01));
        assertEquals(2, budget.sample(9 * second, .68, .61, .01));
        assertEquals(1, budget.sample(12 * second, .66, .61, .01));
        assertEquals(0, budget.sample(15 * second, .82, .61, .01));
        assertEquals(3, budget.sample(16 * second, .97, .64, .02));
        assertEquals(0, budget.update(false, 17 * second));
        assertEquals(0, budget.sample(18 * second, .62, .60, .01));
    }

    @Test void limitsBackgroundWorkOnPauseAndClearsBudgetOnDisconnect() {
        boolean previous = FrameBudget.enabled;
        try {
            FrameBudget.enabled = false;
            FrameBudget.frame(false, true, false, 60);
            assertNull(System.getProperty("plaincraft.autotune.framePressure"));
            assertTrue(Integer.getInteger(HeapBudget.PROPERTY, -1) >= 0);
            FrameBudget.frame(true, true, true, 60);
            assertNull(System.getProperty("plaincraft.autotune.framePressure"));
            assertTrue(Integer.getInteger(HeapBudget.PROPERTY, -1) >= 0);
            FrameBudget.enabled = true;
            FrameBudget.frame(true, true, false, 60);
            assertEquals("2", System.getProperty("plaincraft.autotune.framePressure"));
            assertTrue(Integer.getInteger(HeapBudget.PROPERTY, -1) >= 0);
            FrameBudget.frame(true, true, true, 60);
            assertEquals("3", System.getProperty("plaincraft.autotune.framePressure"));
            FrameBudget.frame(true, false, false, 60);
            assertEquals("2", System.getProperty("plaincraft.autotune.framePressure"));
            FrameBudget.frame(false, true, false, 60);
            assertNull(System.getProperty("plaincraft.autotune.framePressure"));
            assertTrue(Integer.getInteger(HeapBudget.PROPERTY, -1) >= 0);
        } finally {
            FrameBudget.frame(false, false, false, 60);
            FrameBudget.enabled = previous;
        }
        assertNull(System.getProperty("plaincraft.autotune.framePressure"));
        assertNull(System.getProperty(HeapBudget.PROPERTY));
    }
}
