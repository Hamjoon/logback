package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_SBTest {

    /**
     * Minimal concrete implementation of the abstract
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase} so that we can
     * instantiate it and exercise the {@code stop()} method.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase {

        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy";
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "dummy";
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return "dummy";
        }

        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, long now) {
            return false;
        }

        /** Expose the protected {@code started} flag for assertions. */
        public boolean isStarted() {
            return this.started;
        }
    }

    @Test
    public void testStop() {
        ConcretePolicy policy = new ConcretePolicy();

        // Simulate a started state (normally set by start()).
        policy.started = true;
        assertTrue("Policy should be started before stop()", policy.isStarted());

        // Call the method under test.
        policy.stop();

        // Verify that the internal started flag has been cleared.
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
