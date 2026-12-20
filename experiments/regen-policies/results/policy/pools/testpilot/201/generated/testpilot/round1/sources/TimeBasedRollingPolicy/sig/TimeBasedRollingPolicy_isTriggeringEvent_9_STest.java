package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_STest {

    @Test
    public void testIsTriggeringEvent() {
        // Create a TimeBasedRollingPolicy instance with a generic type (Object is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // According to the implementation, a null activeFile should never trigger a rollover.
        boolean result = policy.isTriggeringEvent(null, null);

        // Verify that the method returns false for a null activeFile.
        assertFalse("isTriggeringEvent should return false when activeFile is null", result);
    }
}
