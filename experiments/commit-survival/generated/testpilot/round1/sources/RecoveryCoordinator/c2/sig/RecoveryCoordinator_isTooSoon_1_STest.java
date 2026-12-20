package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinator_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // Instance 1 – a recent failure should be considered "too soon"
        RecoveryCoordinator rc1 = new RecoveryCoordinator();
        rc1.setRetryInterval(1000L);               // 1 second retry interval

        // First call always returns false (first‑time flag is cleared)
        assertFalse("First call must not be considered too soon", rc1.isTooSoon());

        // Simulate a failure that happened 500 ms ago (less than the interval)
        long now = System.currentTimeMillis();
        rc1.setLastFailureTime(now - 500L);
        assertTrue("Failure 500 ms ago should be too soon (interval = 1000 ms)", rc1.isTooSoon());

        // Instance 2 – a failure that happened long enough ago should NOT be "too soon"
        RecoveryCoordinator rc2 = new RecoveryCoordinator();
        rc2.setRetryInterval(1000L);               // same interval

        // First call clears the first‑time flag
        assertFalse("First call must not be considered too soon", rc2.isTooSoon());

        // Simulate a failure that happened 1500 ms ago (more than the interval)
        rc2.setLastFailureTime(now - 1500L);
        assertFalse("Failure 1500 ms ago should NOT be too soon (interval = 1000 ms)", rc2.isTooSoon());
    }
}
