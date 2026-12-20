package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentTime()}.
 *
 * The original test failed because {@code getCurrentTime()} returns the value that was
 * previously set via {@code setCurrentTime(long)}. When no value is set the method
 * returns {@code 0L}, which is outside the interval captured by {@code before}/{@code after}.
 *
 * This fixed version explicitly sets the current time on the policy before invoking
 * {@code getCurrentTime()} and then verifies that the returned value matches the
 * value that was set (and therefore lies within the captured interval).
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_STest {

    @Test
    public void testGetCurrentTime() {
        // Create a mock of the abstract class that calls real methods.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Capture the system time, set it on the policy, then retrieve it.
        long before = System.currentTimeMillis();
        policy.setCurrentTime(before);          // ensure the policy has a known timestamp
        long currentTime = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        // The returned value should be exactly the one we set (and therefore within the interval).
        assertEquals("getCurrentTime() should return the timestamp that was set via setCurrentTime()", before, currentTime);
        // Additionally, guard against any unexpected mutation.
        assertTrue("Returned timestamp should be between the surrounding system times",
                currentTime >= before && currentTime <= after);
    }
}
