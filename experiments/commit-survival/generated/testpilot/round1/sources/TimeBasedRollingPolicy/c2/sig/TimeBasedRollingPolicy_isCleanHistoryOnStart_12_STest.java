package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isCleanHistoryOnStart_12_STest {

    @Test
    public void testIsCleanHistoryOnStart() {
        // Create a raw instance of the policy (generic type is not relevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the flag should be false
        assertFalse("Default cleanHistoryOnStart should be false", policy.isCleanHistoryOnStart());

        // Enable the flag and verify the getter reflects the change
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting it", policy.isCleanHistoryOnStart());

        // Disable the flag again and verify
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after resetting it", policy.isCleanHistoryOnStart());
    }
}
