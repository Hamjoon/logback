package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;

/**
 * Tests the protected {@code withErrors()} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The method is expected to record an error message via {@code addError}
 * and to mark the policy as not started.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_12_STest {

    /**
     * Concrete subclass that exposes {@code withErrors()} and captures the
     * error message passed to {@code addError(String)}.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        private String capturedErrorMessage;

        /** expose the protected method for testing */
        public void invokeWithErrors() {
            super.withErrors();
        }

        @Override
        public void addError(String msg) {
            // capture the message before delegating to the super implementation
            this.capturedErrorMessage = msg;
            super.addError(msg);
        }

        public String getCapturedErrorMessage() {
            return capturedErrorMessage;
        }

        // -----------------------------------------------------------------
        // Minimal implementations of abstract methods required by the base
        // class. They are not relevant for this test, so simple stubs are
        // sufficient.
        // -----------------------------------------------------------------

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // This policy is not used for triggering in the test, so always
            // return false.
            return false;
        }

        @Override
        public void start() {
            // No special start logic needed for the test.
            super.start();
        }

        @Override
        public void stop() {
            // No special stop logic needed for the test.
            super.stop();
        }
    }

    @Test
    public void testWithErrors() {
        // Arrange: create the concrete test policy
        TestPolicy policy = new TestPolicy();

        // Act: invoke the protected method via the public wrapper
        policy.invokeWithErrors();

        // Assert 1: an error message must have been recorded
        String errMsg = policy.getCapturedErrorMessage();
        assertNotNull("Error message should have been captured", errMsg);
        assertThat(errMsg, Matchers.containsString("Failed to compute next check period"));

        // Assert 2: the policy must be marked as not started after the error
        assertFalse("Policy should not be started after withErrors()", policy.isStarted());
    }
}
