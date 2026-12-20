package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentTime()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_STest {

    @Test
    public void testGetCurrentTime() {
        // Create a mock that calls real methods (the class is abstract, but the method under test is concrete)
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>) Mockito.mock(
                        TimeBasedFileNamingAndTriggeringPolicyBase.class,
                        Mockito.CALLS_REAL_METHODS);

        // Capture system time before and after the call
        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        // The value returned by getCurrentTime() should be within the bounds of the two system reads
        assertTrue("Current time should be >= time before call", current >= before);
        assertTrue("Current time should be <= time after call", current <= after);
    }
}
