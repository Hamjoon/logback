package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#setCleanHistoryOnStart(boolean)}.
 */
public class TimeBasedRollingPolicy_setCleanHistoryOnStart_14_SDTest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a policy instance (the generic type is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Access the private field that stores the flag
        Field cleanHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);

        // Verify the default value (should be false as per Javadoc)
        assertFalse("Default cleanHistoryOnStart should be false",
                (Boolean) cleanHistoryField.get(policy));

        // Set the flag to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setter call",
                (Boolean) cleanHistoryField.get(policy));

        // Set the flag back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after second setter call",
                (Boolean) cleanHistoryField.get(policy));
    }
}
