package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link RecoveryCoordinator#setCurrentTime(long)}.
 * The test verifies that the internal time used by the coordinator is
 * correctly overridden when {@code setCurrentTime} is invoked.
 */
public class RecoveryCoordinator_setCurrentTime_2_STest {

    @Test
    public void testSetCurrentTime() throws Exception {
        // Arrange: create a fresh coordinator instance.
        RecoveryCoordinator coordinator = new RecoveryCoordinator();

        // Act: force a specific current time.
        long forcedTime = 1_234_567_890L;
        coordinator.setCurrentTime(forcedTime);

        // Assert 1: the private field that stores the current time reflects the forced value.
        Field currentTimeField = RecoveryCoordinator.class.getDeclaredField("currentTime");
        currentTimeField.setAccessible(true);
        long actualTime = (Long) currentTimeField.get(coordinator);
        assertEquals("The forced time should be stored in the private currentTime field",
                     forcedTime, actualTime);

        // Assert 2: the overridden time influences the coordinator's logic.
        // Simulate a failure and then check that isTooSoonToRetry uses the forced time.
        coordinator.setRetryInterval(10_000L); // 10 seconds retry interval
        coordinator.recordFailure();          // records lastFailureTime = forcedTime

        // Move the forced time forward by less than the retry interval.
        coordinator.setCurrentTime(forcedTime + 5_000L);
        assertTrue("Should be too soon to retry (5s < 10s interval)",
                   coordinator.isTooSoonToRetry());

        // Move the forced time forward beyond the retry interval.
        coordinator.setCurrentTime(forcedTime + 15_000L);
        assertFalse("Should no longer be too soon to retry (15s > 10s interval)",
                    coordinator.isTooSoonToRetry());
    }
}
