package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link RecoveryCoordinator#setCurrentTime(long)}.
 */
public class RecoveryCoordinator_setCurrentTime_2_STest {

    @Test
    public void testSetCurrentTime() throws Exception {
        // Create a coordinator and configure a short retry interval
        RecoveryCoordinator rc = new RecoveryCoordinator();
        rc.setRetryInterval(1000L); // 1 second

        // Put the coordinator into error state – this records the current time as lastErrorTime
        rc.setErrorState(true);

        // Retrieve the private field that stores the time of the last error
        long lastErrorTime = (Long) getPrivateField(rc, "lastErrorTime");

        // 1) Force the current time to a point *before* the retry interval has elapsed
        rc.setCurrentTime(lastErrorTime + 500L); // 0.5 seconds later
        assertTrue("Should be too soon to retry when forced time is within the retry interval",
                rc.isTooSoonToRetry());

        // 2) Force the current time to a point *after* the retry interval has elapsed
        rc.setCurrentTime(lastErrorTime + 1500L); // 1.5 seconds later
        assertFalse("Should not be too soon to retry when forced time exceeds the retry interval",
                rc.isTooSoonToRetry());
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
