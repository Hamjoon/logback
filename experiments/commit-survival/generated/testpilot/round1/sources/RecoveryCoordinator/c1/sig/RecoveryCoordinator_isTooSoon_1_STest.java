package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinator_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // Arrange: create a coordinator with a retry interval of 1 second (1000 ms)
        RecoveryCoordinator coordinator = new RecoveryCoordinator();
        coordinator.setRetryInterval(1000);

        // Act & Assert: when the last failure was 500 ms ago, it is too soon to retry
        long now = System.currentTimeMillis();
        coordinator.setLastFailureTime(now - 500);
        assertTrue("Expected isTooSoon() to be true when only 500 ms have passed", coordinator.isTooSoon());

        // Act & Assert: when the last failure was 1500 ms ago, it is NOT too soon to retry
        coordinator.setLastFailureTime(System.currentTimeMillis() - 1500);
        assertFalse("Expected isTooSoon() to be false when more than 1000 ms have passed", coordinator.isTooSoon());
    }
}
