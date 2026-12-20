package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#setCleanHistoryOnStart(boolean)}.
 */
public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_STest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a policy instance (type parameter is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Access the private field that stores the flag
        Field cleanHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);

        // Verify the default value (should be false)
        assertFalse("Default cleanHistoryOnStart should be false", (Boolean) cleanHistoryField.get(policy));

        // Set to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setter", (Boolean) cleanHistoryField.get(policy));

        // Set back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setter", (Boolean) cleanHistoryField.get(policy));
    }
}
