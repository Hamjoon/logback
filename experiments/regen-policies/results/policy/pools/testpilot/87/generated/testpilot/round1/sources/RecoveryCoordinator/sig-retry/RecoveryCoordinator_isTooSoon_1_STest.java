package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link RecoveryCoordinator#isTooSoon()} logic.
 *
 * The original test used non‑existent setter methods.  This version
 * manipulates the internal state via reflection, which works with all
 * current Logback versions regardless of the presence of public setters.
 */
public class RecoveryCoordinator_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() throws Exception {
        // Arrange
        RecoveryCoordinator rc = new RecoveryCoordinator();

        // set the retry interval to 1 second (1000 ms)
        setLongField(rc, "retryInterval", 1000L);

        long now = System.currentTimeMillis();

        // Act & Assert – case 1: the last failure was only 500 ms ago → too soon
        setLongField(rc, "lastFailure", now - 500L);
        assertTrue(
                "isTooSoon() should return true when the elapsed time is less than the retry interval",
                rc.isTooSoon()
        );

        // Act & Assert – case 2: the last failure was 1500 ms ago → not too soon
        setLongField(rc, "lastFailure", now - 1500L);
        assertFalse(
                "isTooSoon() should return false when the elapsed time exceeds the retry interval",
                rc.isTooSoon()
        );
    }

    /**
     * Utility method to set a private {@code long} field via reflection.
     *
     * @param target the object whose field should be modified
     * @param fieldName the name of the field
     * @param value the value to assign
     * @throws Exception if the field cannot be accessed or does not exist
     */
    private static void setLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }
}
