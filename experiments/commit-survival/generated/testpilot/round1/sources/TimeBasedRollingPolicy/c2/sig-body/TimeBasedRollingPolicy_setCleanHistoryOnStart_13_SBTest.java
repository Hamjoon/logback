package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_SBTest {

    @Test
    public void testSetCleanHistoryOnStart() {
        // Create a policy instance (generic type is not relevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify default value (should be false)
        assertFalse("Default cleanHistoryOnStart should be false", policy.isCleanHistoryOnStart());

        // Set to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting true", policy.isCleanHistoryOnStart());

        // Set back to false and verify
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setting false", policy.isCleanHistoryOnStart());
    }
}
