package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_isStarted_5_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete RollingPolicyBase implementation
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            protected void startInternal() {
                // No‑op for the test
            }

            @Override
            public void rollover() {
                // No‑op for the test
            }

            @Override
            public void setParent(FileAppender<?> parent) {
                // No‑op for the test
            }

            @Override
            public FileAppender<?> getParent() {
                return null;
            }

            @Override
            public void setFileNamePattern(String fileNamePattern) {
                // No‑op for the test
            }

            @Override
            public String getFileNamePattern() {
                return null;
            }

            @Override
            public String getActiveFileName() {
                // No‑op for the test
                return null;
            }
        };

        // Before start() the policy must report not started
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // After invoking start(), the policy must report started
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // After invoking stop(), the policy must report not started again
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
