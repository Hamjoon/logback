package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class RecoveryCoordinator_setCurrentTime_2_SBTest {

    @Test
    public void testSetCurrentTime() throws Exception {
        // Arrange
        RecoveryCoordinator coordinator = new RecoveryCoordinator();
        Field currentTimeField = RecoveryCoordinator.class.getDeclaredField("currentTime");
        currentTimeField.setAccessible(true);

        // Act & Assert – first value
        long firstTime = 123_456_789L;
        coordinator.setCurrentTime(firstTime);
        long storedFirst = (Long) currentTimeField.get(coordinator);
        assertEquals("currentTime should be set to the first forced value", firstTime, storedFirst);

        // Act & Assert – second value
        long secondTime = 987_654_321L;
        coordinator.setCurrentTime(secondTime);
        long storedSecond = (Long) currentTimeField.get(coordinator);
        assertEquals("currentTime should be updated to the second forced value", secondTime, storedSecond);
    }
}
