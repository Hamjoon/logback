package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Unit test for {@link RecoveryCoordinator#setCurrentTime(long)}.
 * The test verifies that the private {@code currentTime} field is updated
 * to the value supplied to {@code setCurrentTime}.
 */
public class RecoveryCoordinator_setCurrentTime_2_SBTest {

    @Test
    public void testSetCurrentTime() throws Exception {
        // Arrange: create a fresh coordinator instance
        RecoveryCoordinator coordinator = new RecoveryCoordinator();

        // Act: force a specific time value
        long forcedTime = 1_617_123_456_789L;
        coordinator.setCurrentTime(forcedTime);

        // Use reflection to read the private 'currentTime' field
        Field currentTimeField = RecoveryCoordinator.class.getDeclaredField("currentTime");
        currentTimeField.setAccessible(true);
        long actualTime = (Long) currentTimeField.get(coordinator);

        // Assert: the field must contain the forced value
        assertEquals("currentTime should be set to the forced value", forcedTime, actualTime);
    }
}
