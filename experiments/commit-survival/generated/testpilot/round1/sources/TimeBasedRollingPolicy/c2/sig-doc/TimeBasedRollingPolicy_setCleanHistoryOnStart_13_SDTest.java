package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_SDTest {

    @Test
    public void testSetCleanHistoryOnStart() {
        // Create a fresh instance of the rolling policy.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the flag should be false (as documented).
        assertFalse("cleanHistoryOnStart should be false by default", policy.isCleanHistoryOnStart());

        // Set the flag to true and verify the getter reflects the change.
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting to true", policy.isCleanHistoryOnStart());

        // Set the flag back to false and verify again.
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setting to false", policy.isCleanHistoryOnStart());
    }
}
