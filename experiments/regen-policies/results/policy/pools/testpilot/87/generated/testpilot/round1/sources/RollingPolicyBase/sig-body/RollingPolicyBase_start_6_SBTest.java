package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_start_6_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete RollingPolicyBase implementation.
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void rollover() {
                // no‑op for the test
            }

            @Override
            public String getActiveFileName() {
                // return a dummy file name; not used by start()
                return "dummy.log";
            }

            // The default implementation of setParent from RollingPolicyBase is sufficient,
            // but we provide a no‑op override to keep the compiler happy if needed.
            @Override
            public void setParent(FileAppender<?> parent) {
                super.setParent(parent);
            }
        };

        // Before start() the policy must not be marked as started.
        assertFalse("Policy should not be started before start() is called", policy.isStarted());

        // Invoke the method under test.
        policy.start();

        // After start() the internal 'started' flag should be true.
        assertTrue("Policy should be started after start() is called", policy.isStarted());
    }
}
