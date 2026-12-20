package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 * The method should clear the internal {@code started} flag.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_SBTest {

    @Test
    public void testStop() {
        // Create a mock that calls real methods for the abstract base class.
        // Abstract methods are not needed for this test, so the default (null) stubs are fine.
        TimeBasedFileNamingAndTriggeringPolicyBase policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Initially the policy must not be started.
        assertFalse("Policy should not be started initially", policy.isStarted());

        // Start the policy – this sets the internal 'started' flag to true.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke the method under test.
        policy.stop();

        // After stop() the 'started' flag must be cleared.
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
