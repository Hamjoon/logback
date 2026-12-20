package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Test that {@link TimeBasedFileNamingAndTriggeringPolicyBase#stop()} correctly
 * clears the internal {@code started} flag.
 */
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

        /**
         * The abstract method in {@link TriggeringPolicy} expects a second argument
         * of type {@code Object}.  For the purpose of this test we simply ignore it.
         */
        @Override
        public boolean isTriggeringEvent(File activeFile, Object now) {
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
