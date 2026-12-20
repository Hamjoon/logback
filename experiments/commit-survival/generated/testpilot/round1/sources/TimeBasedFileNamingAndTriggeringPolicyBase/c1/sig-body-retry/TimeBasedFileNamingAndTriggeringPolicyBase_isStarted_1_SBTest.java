package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code isStarted()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract base class.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
                    @Override
                    public boolean isTriggeringEvent(File activeFile, Object event) {
                        // No triggering logic needed for this test.
                        return false;
                    }

                    @Override
                    public void rollover() {
                        // No rollover logic needed for this test.
                    }

                    @Override
                    public String getActiveFileName() {
                        // Not used in this test.
                        return null;
                    }
                };

        // Before any configuration/start, the policy must report not started.
        assertFalse("Policy should not be started before configuration", policy.isStarted());

        // Provide the minimal required configuration.
        // The base class expects a FileNamePattern, not a raw String.
        policy.setFileNamePattern(new FileNamePattern("test-%d{yyyy-MM-dd}.log", null));
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Start the policy – this should set the internal 'started' flag to true.
        policy.start();

        // After a successful start, isStarted() must return true.
        assertTrue("Policy should be started after successful start()", policy.isStarted());
    }
}
