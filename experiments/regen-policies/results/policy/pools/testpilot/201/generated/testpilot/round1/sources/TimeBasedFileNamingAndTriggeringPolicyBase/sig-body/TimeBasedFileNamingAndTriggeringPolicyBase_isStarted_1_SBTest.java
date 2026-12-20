package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_SBTest {

    /**
     * Verify that {@code isStarted()} returns {@code false} before the policy is started
     * and {@code true} after a successful {@code start()} invocation.
     */
    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract base class.
        DummyPolicy policy = new DummyPolicy();

        // Initially the policy must not be started.
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // Provide the minimal required configuration.
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt"); // a valid pattern

        // Start the policy.
        policy.start();

        // After start() the policy must report started.
        assertTrue("Policy should be started after successful start()", policy.isStarted());

        // Stop the policy and verify the flag is cleared.
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }

    /**
     * Minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * required for the test. All abstract methods are stubbed with no‑op or dummy
     * implementations because the test only exercises the lifecycle methods.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public boolean isTriggeringEvent(Object event) {
            // No triggering logic needed for this test.
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "dummy.log";
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy.log";
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return "dummy.log";
        }

        @Override
        public void rollover() {
            // No rollover logic needed for this test.
        }
    }
}
