package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#setCleanHistoryOnStart(boolean)}.
 */
public class TimeBasedRollingPolicy_setCleanHistoryOnStart_14_SBTest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a policy instance (type parameter is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Use reflection to access the private field that stores the flag
        Field cleanHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);

        // Default value should be false (as per Logback's source)
        assertFalse("Default cleanHistoryOnStart should be false",
                (boolean) cleanHistoryField.get(policy));

        // Set to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setter",
                (boolean) cleanHistoryField.get(policy));

        // Set back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setter",
                (boolean) cleanHistoryField.get(policy));
    }
}
