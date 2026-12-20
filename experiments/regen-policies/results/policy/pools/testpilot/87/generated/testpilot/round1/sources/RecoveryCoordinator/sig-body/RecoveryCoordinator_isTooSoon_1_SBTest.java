package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link RecoveryCoordinator#isTooSoon()} method.
 * The test covers both the “too soon” (true) and “not too soon” (false) paths
 * by controlling the time returned by {@code getCurrentTime()} and the back‑off
 * coefficient returned by {@code getBackoffCoefficient()} via a concrete
 * subclass.
 */
public class RecoveryCoordinator_isTooSoon_1_SBTest {

    /**
     * A concrete {@link RecoveryCoordinator} that allows us to inject the
     * current time and back‑off coefficient.
     */
    private static class TestRecoveryCoordinator extends RecoveryCoordinator {
        private long currentTime;
        private long backoffCoefficient;

        TestRecoveryCoordinator(long startTime, long backoff) {
            this.currentTime = startTime;
            this.backoffCoefficient = backoff;
        }

        void setCurrentTime(long t) {
            this.currentTime = t;
        }

        @Override
        protected long getCurrentTime() {
            return currentTime;
        }

        @Override
        protected long getBackoffCoefficient() {
            return backoffCoefficient;
        }
    }

    /**
     * Verifies that {@code isTooSoon()} returns {@code false} when the
     * current time is after the scheduled {@code next} time, updates the
     * {@code next} field correctly, and returns {@code true} when called
     * again before that {@code next} time.
     */
    @Test
    public void testIsTooSoon() throws Exception {
        // Arrange: start at time 1 000 ms with a back‑off of 5 000 ms.
        TestRecoveryCoordinator rc = new TestRecoveryCoordinator(1_000L, 5_000L);

        // Act & Assert – first call: now > next (next == 0), should be false.
        assertFalse("First call should not be too soon", rc.isTooSoon());
        // The internal 'next' should now be 1_000 + 5_000 = 6_000.
        assertEquals(6_000L, getNextField(rc));

        // Act & Assert – second call: now (still 1_000) < next (6_000), should be true.
        assertTrue("Second call should be too soon", rc.isTooSoon());
        // 'next' must remain unchanged.
        assertEquals(6_000L, getNextField(rc));

        // Change the current time to 7_000 (after the scheduled next).
        rc.setCurrentTime(7_000L);
        // Third call: now > next, should be false and update next to 7_000 + 5_000 = 12_000.
        assertFalse("Third call should not be too soon after time advanced", rc.isTooSoon());
        assertEquals(12_000L, getNextField(rc));
    }

    /**
     * Helper that uses reflection to read the private {@code next} field of
     * {@link RecoveryCoordinator}.
     */
    private static long getNextField(RecoveryCoordinator rc) throws Exception {
        Field nextField = RecoveryCoordinator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        return (Long) nextField.get(rc);
    }
}
