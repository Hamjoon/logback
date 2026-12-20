package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_isStarted_5_SBTest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // No‑op for testing purposes.
        }

        @Override
        public String getActiveFileName() {
            // Return a dummy value; the test does not depend on it.
            return null;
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
