package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinator_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // Arrange: create a coordinator with a 1‑second retry interval
        RecoveryCoordinator coordinator = new RecoveryCoordinator();
        coordinator.setRetryInterval(1000L); // 1 second

        // Capture a stable "now" reference to minimise timing noise
        long now = System.currentTimeMillis();

        // Case 1: last attempt was only 500 ms ago → should be "too soon"
        coordinator.setLastAttempt(now - 500L);
        assertTrue("Expected isTooSoon() to be true when the last attempt was 500 ms ago",
                coordinator.isTooSoon());

        // Case 2: last attempt was 1500 ms ago → should NOT be "too soon"
        coordinator.setLastAttempt(now - 1500L);
        assertFalse("Expected isTooSoon() to be false when the last attempt was 1500 ms ago",
                coordinator.isTooSoon());
    }
}
