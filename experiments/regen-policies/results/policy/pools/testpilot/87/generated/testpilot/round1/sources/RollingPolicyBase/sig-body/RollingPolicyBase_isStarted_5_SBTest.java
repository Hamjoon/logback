package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_isStarted_5_SBTest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void start() {
            // Directly set the protected 'started' flag to true.
            this.started = true;
        }

        @Override
        public void stop() {
            // Directly clear the protected 'started' flag.
            this.started = false;
        }

        @Override
        public void rollover() {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testIsStarted() {
        TestRollingPolicy policy = new TestRollingPolicy();

        // Initially the policy should not be started.
        assertFalse("Policy should be not started before start() is called", policy.isStarted());

        // After invoking start(), the policy should report as started.
        policy.start();
        assertTrue("Policy should be started after start() is called", policy.isStarted());

        // After invoking stop(), the policy should report as not started again.
        policy.stop();
        assertFalse("Policy should be not started after stop() is called", policy.isStarted());
    }
}
