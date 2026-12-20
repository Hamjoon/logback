package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_SBTest {

    /**
     * Minimal concrete implementation of the abstract
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase} so that we can
     * exercise the {@code isStarted()} method.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void setFileNamePattern(String pattern) {
            // No‑op for the test
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null; // Not needed for this test
        }

        @Override
        public void rollover() {
            // No‑op for the test
        }

        @Override
        public boolean isTriggeringEvent(Object event) {
            return false; // Not needed for this test
        }

        // The default implementations of start()/stop() in ContextAwareBase
        // correctly manage the {@code started} flag, so we simply expose them.
        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        // ContextAwareBase already implements setContext, no need to override.
    }

    @Test
    public void testIsStarted() {
        TestPolicy policy = new TestPolicy();

        // Initially the policy has not been started.
        assertFalse("Policy should not be started before start() is called", policy.isStarted());

        // Starting the policy should flip the internal flag.
        policy.start();
        assertTrue("Policy should be started after start() is called", policy.isStarted());

        // Stopping the policy should reset the flag.
        policy.stop();
        assertFalse("Policy should not be started after stop() is called", policy.isStarted());
    }
}
