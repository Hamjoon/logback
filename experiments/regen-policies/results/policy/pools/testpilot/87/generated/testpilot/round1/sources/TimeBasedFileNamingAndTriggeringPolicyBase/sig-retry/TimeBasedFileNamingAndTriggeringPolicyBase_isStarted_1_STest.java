package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;

/**
 * Tests the {@code isStarted()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 * The test verifies that the policy reports not started before {@code start()} is called,
 * and reports started after a proper configuration (file name pattern) and a successful
 * {@code start()} invocation.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_STest {

    /**
     * Minimal concrete implementation of the abstract base class.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "dummy";
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy";
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return "dummy";
        }

        @Override
        public void setTimeBasedFileNamingAndTriggeringPolicy(
                TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy) {
            // no‑op for the dummy implementation
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // For the purpose of this test the triggering logic is irrelevant.
            return false;
        }
    }

    @Test
    public void testIsStarted() {
        // Arrange: create a mock Context and a dummy policy instance
        Context mockContext = Mockito.mock(Context.class);
        DummyPolicy policy = new DummyPolicy();
        policy.setContext(mockContext);

        // Before any configuration/start, the policy must not be started
        assertFalse("Policy should not be started before configuration", policy.isStarted());

        // Starting without a file name pattern should leave the policy not started
        policy.start();
        assertFalse("Policy should remain not started when fileNamePattern is missing", policy.isStarted());

        // Configure a valid file name pattern and start again
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext));
        policy.start();

        // After proper configuration, the policy must report started
        assertTrue("Policy should be started after proper configuration and start()", policy.isStarted());
    }
}
