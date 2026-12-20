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

        // Act & Assert 1: set a positive timestamp
        long firstTimestamp = 1_620_000_000_000L; // arbitrary epoch millis
        coordinator.setCurrentTime(firstTimestamp);
        Field currentTimeField = RecoveryCoordinator.class.getDeclaredField("currentTime");
        currentTimeField.setAccessible(true);
        long storedFirst = (Long) currentTimeField.get(coordinator);
        assertEquals("currentTime should be updated to the first forced value", firstTimestamp, storedFirst);

        // Act & Assert 2: set a different timestamp (including a negative value)
        long secondTimestamp = -42L;
        coordinator.setCurrentTime(secondTimestamp);
        long storedSecond = (Long) currentTimeField.get(coordinator);
        assertEquals("currentTime should be updated to the second forced value", secondTimestamp, storedSecond);
    }
}
