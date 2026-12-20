package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link RecoveryCoordinator#isTooSoon()}.
 * The test verifies both the “too soon” (true) and “not too soon” (false) paths,
 * and also checks that the internal {@code next} field is updated correctly.
 */
public class RecoveryCoordinator_isTooSoon_1_SBTest {

    /**
     * A concrete subclass that lets us control the time source and back‑off coefficient.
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

    @Test
    public void testIsTooSoon() throws Exception {
        TestRecoveryCoordinator rc = new TestRecoveryCoordinator();

        // initialise the coordinator
        rc.setCurrentTime(1_000L);
        rc.setBackoffCoefficient(500L);

        // -----------------------------------------------------------------
        // First call – now (1000) > next (initially 0) → should be false
        // and next should become 1500 (1000 + 500)
        // -----------------------------------------------------------------
        assertFalse("First call should not be too soon", rc.isTooSoon());

        Field nextField = RecoveryCoordinator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        long nextAfterFirst = (Long) nextField.get(rc);
        assertEquals("next should be updated to now + backoff", 1_500L, nextAfterFirst);

        // -----------------------------------------------------------------
        // Second call – now (1200) < next (1500) → should be true
        // -----------------------------------------------------------------
        rc.setCurrentTime(1_200L);
        assertTrue("Second call should be too soon", rc.isTooSoon());

        // -----------------------------------------------------------------
        // Third call – now (1600) > next (1500) → should be false again
        // and next should be updated to 2100 (1600 + 500)
        // -----------------------------------------------------------------
        rc.setCurrentTime(1_600L);
        assertFalse("Third call should not be too soon", rc.isTooSoon());

        long nextAfterThird = (Long) nextField.get(rc);
        assertEquals("next should be updated to new now + backoff", 2_100L, nextAfterThird);
    }
}
