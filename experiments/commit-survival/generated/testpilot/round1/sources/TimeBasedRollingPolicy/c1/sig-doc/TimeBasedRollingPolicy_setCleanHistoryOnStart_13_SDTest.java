package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_SDTest {

    @Test
    public void testSetCleanHistoryOnStart() {
        // Create a TimeBasedRollingPolicy instance (generic type is not relevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the flag should be false
        assertFalse("Default cleanHistoryOnStart should be false", policy.isCleanHistoryOnStart());

        // Set to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting true", policy.isCleanHistoryOnStart());

        // Set back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setting false", policy.isCleanHistoryOnStart());
    }
}
