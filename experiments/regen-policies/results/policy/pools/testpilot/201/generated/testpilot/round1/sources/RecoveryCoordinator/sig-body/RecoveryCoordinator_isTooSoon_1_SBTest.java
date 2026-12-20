package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link RecoveryCoordinator#isTooSoon()}.
 *
 * The test uses a concrete subclass that overrides the time‑related methods
 * so that the behaviour of {@code isTooSoon()} can be exercised deterministically.
 */
public class RecoveryCoordinator_isTooSoon_1_SBTest {

    /**
     * A thin concrete subclass that lets the test control the values returned by
     * {@code getCurrentTime()} and {@code getBackoffCoefficient()}.
     */
    private static class TestRecoveryCoordinator extends RecoveryCoordinator {
        private long currentTime;
        private long backoffCoefficient;

        void setCurrentTime(long currentTime) {
            this.currentTime = currentTime;
        }

        void setBackoffCoefficient(long backoffCoefficient) {
            this.backoffCoefficient = backoffCoefficient;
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
     * Verifies the contract of {@code isTooSoon()}:
     * <ul>
     *   <li>When the current time is greater than {@code next}, the method returns {@code false}
     *       and updates {@code next} to {@code now + backoff}.</li>
     *   <li>When the current time is less than or equal to {@code next}, the method returns {@code true}
     *       and leaves {@code next} unchanged.</li>
     * </ul>
     */
    @Test
    public void testIsTooSoon() throws Exception {
        TestRecoveryCoordinator rc = new TestRecoveryCoordinator();
        rc.setBackoffCoefficient(500L); // back‑off = 500 ms

        // -----------------------------------------------------------------
        // First call: now (1000) > initial next (0) → should be false and set next = 1500
        // -----------------------------------------------------------------
        rc.setCurrentTime(1000L);
        assertFalse("First call should not be too soon", rc.isTooSoon());
        assertEquals("next should be updated to now + backoff", 1500L, getNextField(rc));

        // -----------------------------------------------------------------
        // Second call: now (1200) < next (1500) → should be true, next unchanged
        // -----------------------------------------------------------------
        rc.setCurrentTime(1200L);
        assertTrue("Second call should be too soon", rc.isTooSoon());
        assertEquals("next must remain unchanged after a too‑soon call", 1500L, getNextField(rc));

        // -----------------------------------------------------------------
        // Third call: now (1600) > next (1500) → should be false and set next = 2100
        // -----------------------------------------------------------------
        rc.setCurrentTime(1600L);
        assertFalse("Third call should not be too soon", rc.isTooSoon());
        assertEquals("next should be updated again after a successful call", 2100L, getNextField(rc));
    }

    /**
     * Helper that uses reflection to read the private {@code next} field of
     * {@link RecoveryCoordinator}.
     */
    private static long getNextField(RecoveryCoordinator rc) throws Exception {
        Field nextField = RecoveryCoordinator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        return nextField.getLong(rc);
    }
}
