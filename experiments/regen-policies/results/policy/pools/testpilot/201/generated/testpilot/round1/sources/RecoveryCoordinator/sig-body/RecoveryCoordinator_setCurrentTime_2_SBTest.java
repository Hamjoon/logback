package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link RecoveryCoordinator#setCurrentTime(long)}.
 */
public class RecoveryCoordinator_setCurrentTime_2_SBTest {

    @Test
    public void testSetCurrentTime() throws Exception {
        // Arrange: create a coordinator instance
        RecoveryCoordinator coordinator = new RecoveryCoordinator();

        // Act: force a specific time
        long forcedTime = 1_617_123_456_789L;
        coordinator.setCurrentTime(forcedTime);

        // Use reflection to access the private 'currentTime' field
        Field currentTimeField = RecoveryCoordinator.class.getDeclaredField("currentTime");
        currentTimeField.setAccessible(true);
        long actualTime = (Long) currentTimeField.get(coordinator);

        // Assert: the internal field must match the forced value
        assertEquals("The currentTime field should be set to the forced value",
                     forcedTime, actualTime);
    }
}
