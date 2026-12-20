package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link RecoveryCoordinator#isTooSoon()} method.
 */
public class RecoveryCoordinator_isTooSoon_1_SBTest {

    /**
     * A concrete {@link RecoveryCoordinator} that allows us to control the
     * values returned by {@code getCurrentTime()} and {@code getBackoffCoefficient()}.
     */
    private static class TestRecoveryCoordinator extends RecoveryCoordinator {
        private long currentTime;
        private long backoffCoefficient;

        @Override
        protected long getCurrentTime() {
            return currentTime;
        }

        @Override
        protected long getBackoffCoefficient() {
            return backoffCoefficient;
        }

        void setCurrentTime(long time) {
            this.currentTime = time;
        }

        void setBackoffCoefficient(long backoff) {
            this.backoffCoefficient = backoff;
        }
    }

    @Test
    public void testIsTooSoon() {
        TestRecoveryCoordinator rc = new TestRecoveryCoordinator();

        // Configure deterministic back‑off.
        rc.setBackoffCoefficient(1_000L); // 1 second back‑off

        // First call: now (5 000) > initial next (0) → should return false and set next = 6 000.
        rc.setCurrentTime(5_000L);
        boolean first = rc.isTooSoon();
        assertFalse("First call should not be too soon", first);

        // Second call: now (5 500) < next (6 000) → should return true.
        rc.setCurrentTime(5_500L);
        boolean second = rc.isTooSoon();
        assertTrue("Second call should be too soon", second);

        // Third call: now (7 000) > next (6 000) → should return false and update next to 8 000.
        rc.setCurrentTime(7_000L);
        boolean third = rc.isTooSoon();
        assertFalse("Third call should not be too soon", third);
    }
}
