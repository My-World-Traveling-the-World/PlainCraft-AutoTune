package local.plaincraftautotune;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FrameBudgetTest {
    @Test void reactsToEitherBottleneckAndRecoversGradually() {
        FrameBudget budget = new FrameBudget();
        assertEquals(1, budget.sample(30, .2, 30));
        assertEquals(2, budget.sample(60, .65, 260));
        assertEquals(3, budget.sample(60, .81, 260));
        for (int i = 0; i < 4; i++) assertEquals(3, budget.sample(60, .2, 260));
        assertEquals(3, budget.sample(7, .2, 260));
        for (int i = 0; i < 4; i++) assertEquals(3, budget.sample(60, .2, 260));
        assertEquals(2, budget.sample(60, .2, 260));
        for (int i = 0; i < 5; i++) budget.sample(60, .2, 260);
        assertEquals(1, budget.sample(60, .2, 260));
    }

    @Test void limitsBackgroundWorkOnPauseAndClearsBudgetOnDisconnect() {
        boolean previous = FrameBudget.enabled;
        try {
            FrameBudget.enabled = true;
            FrameBudget.frame(true, false, 60);
            assertEquals("2", System.getProperty("plaincraft.autotune.framePressure"));
            FrameBudget.frame(true, true, 60);
            assertEquals("3", System.getProperty("plaincraft.autotune.framePressure"));
            FrameBudget.frame(true, false, 60);
            assertEquals("2", System.getProperty("plaincraft.autotune.framePressure"));
        } finally {
            FrameBudget.frame(false, false, 60);
            FrameBudget.enabled = previous;
        }
        assertNull(System.getProperty("plaincraft.autotune.framePressure"));
    }
}
