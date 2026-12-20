package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link RollingPolicyBase#start()}.
 */
public class RollingPolicyBase_start_6_STest {

    /**
     * Concrete implementation of {@link RollingPolicyBase} that records error messages
     * so that they can be inspected in the test.
     */
    public static class TestRollingPolicy extends RollingPolicyBase {
        private final List<String> errors = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        public List<String> getErrors() {
            return errors;
        }

        // RollingPolicyBase is abstract – provide a no‑op implementation.
        @Override
        public void rollover() {
            // no‑op for testing
        }

        // Another abstract method that must be implemented.
        @Override
        public String getActiveFileName() {
            // Not needed for the start() tests – return null.
            return null;
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. start() without a FileNamePattern – should NOT start and log an error
        // -----------------------------------------------------------------
        TestRollingPolicy policyWithoutPattern = new TestRollingPolicy();
        Context mockContext = Mockito.mock(Context.class);
        policyWithoutPattern.setContext(mockContext);
        policyWithoutPattern.start();

        assertFalse("Policy should not be started when no FileNamePattern is set",
                policyWithoutPattern.isStarted());

        // Verify that an error mentioning the file name pattern was recorded
        assertThat("An appropriate error message should be logged",
                policyWithoutPattern.getErrors(),
                Matchers.hasItem(Matchers.containsString("File name pattern")));

        // -----------------------------------------------------------------
        // 2. start() with a valid FileNamePattern – should start successfully
        // -----------------------------------------------------------------
        TestRollingPolicy policyWithPattern = new TestRollingPolicy();
        policyWithPattern.setContext(mockContext);
        // a minimal, syntactically valid pattern
        policyWithPattern.setFileNamePattern("test.log");
        policyWithPattern.start();

        assertTrue("Policy should be started when a valid FileNamePattern is set",
                policyWithPattern.isStarted());

        // No errors should have been recorded in the successful case
        assertTrue("No error messages should be logged when start succeeds",
                policyWithPattern.getErrors().isEmpty());
    }
}
