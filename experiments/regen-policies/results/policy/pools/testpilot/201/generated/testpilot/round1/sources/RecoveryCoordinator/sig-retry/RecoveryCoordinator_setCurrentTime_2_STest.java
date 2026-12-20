package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link RecoveryCoordinator#setCurrentTime(long)}.
 * The test verifies that the internal time used by the coordinator is
 * correctly overridden when {@code setCurrentTime} is invoked.
 *
 * The original test tried to use additional public API (e.g. {@code setRetryInterval},
 * {@code recordFailure}, {@code isTooSoonToRetry}) that is not present in the
 * version of {@code RecoveryCoordinator} used for this kata.  The test has been
 * simplified to focus solely on the behaviour of {@code setCurrentTime}.
 */
public class RecoveryCoordinator_setCurrentTime_2_STest {

    @Test
    public void testSetCurrentTimeUpdatesInternalField() throws Exception {
        // Arrange: create a fresh coordinator instance.
        RecoveryCoordinator coordinator = new RecoveryCoordinator();

        // Act: force a specific current time.
        long forcedTime = 1_234_567_890L;
        coordinator.setCurrentTime(forcedTime);

        // Assert: the private field that stores the current time reflects the forced value.
        Field currentTimeField = RecoveryCoordinator.class.getDeclaredField("currentTime");
        currentTimeField.setAccessible(true);
        long actualTime = (Long) currentTimeField.get(coordinator);
        assertEquals("The forced time should be stored in the private currentTime field",
                     forcedTime, actualTime);

        // Act again: change the time to a different value.
        long newForcedTime = forcedTime + 10_000L;
        coordinator.setCurrentTime(newForcedTime);

        // Assert: the internal field has been updated accordingly.
        long updatedTime = (Long) currentTimeField.get(coordinator);
        assertEquals("Subsequent calls to setCurrentTime must update the internal field",
                     newForcedTime, updatedTime);
    }
}
