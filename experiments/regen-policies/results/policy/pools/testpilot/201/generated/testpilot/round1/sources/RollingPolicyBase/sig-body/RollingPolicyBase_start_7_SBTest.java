package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_start_7_SBTest {

    // Minimal concrete implementation of RollingPolicyBase for testing.
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // No‑op for test purposes.
        }

        // Provide a dummy parent to satisfy any internal checks (if any).
        @Override
        public void setParent(FileAppender<?> parent) {
            super.setParent(parent);
        }
    }

    @Test
    public void testStart() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Before start the policy must not be marked as started.
        assertFalse("Policy should not be started before start() is called", policy.isStarted());

        // Invoke the method under test.
        policy.start();

        // After start the internal started flag should be true.
        assertTrue("Policy should be started after start() is called", policy.isStarted());
    }
}
