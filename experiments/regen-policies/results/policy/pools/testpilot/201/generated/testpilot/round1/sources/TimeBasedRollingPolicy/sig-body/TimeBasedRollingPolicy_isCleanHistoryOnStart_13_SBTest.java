package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isCleanHistoryOnStart_13_SBTest {

    @Test
    public void testIsCleanHistoryOnStart() {
        // Create a TimeBasedRollingPolicy instance (generic type can be Object for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (should be false according to Logback's default)
        assertFalse("Default cleanHistoryOnStart should be false", policy.isCleanHistoryOnStart());

        // Set the flag to true and verify the getter reflects the change
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting it to true", policy.isCleanHistoryOnStart());

        // Set the flag back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setting it to false", policy.isCleanHistoryOnStart());
    }
}
