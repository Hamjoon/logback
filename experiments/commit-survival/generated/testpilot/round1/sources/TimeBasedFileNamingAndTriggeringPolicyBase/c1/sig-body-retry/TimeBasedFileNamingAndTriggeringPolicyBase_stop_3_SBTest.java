package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 * The method should clear the internal {@code started} flag.
 *
 * The original test failed because {@link TimeBasedFileNamingAndTriggeringPolicyBase#start()}
 * expects a non‑null {@code fileNamePattern}.  We therefore provide a minimal
 * {@link Context} and a valid {@link FileNamePattern} before invoking {@code start()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_SBTest {

    @Test
    public void testStop() {
        // Create a mock that calls real methods for the abstract base class.
        // Abstract methods are not needed for this test, so the default (null) stubs are fine.
        TimeBasedFileNamingAndTriggeringPolicyBase policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Provide the required context and file name pattern so that start() does not NPE.
        Context context = new ContextBase();
        policy.setContext(context);
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context));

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
