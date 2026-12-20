package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_stop_8_STest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for testing
        }

        // The abstract methods from RollingPolicy that are not implemented in
        // RollingPolicyBase need trivial implementations for the test.
        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op
        }

        @Override
        public FileAppender<?> getParent() {
            return null;
        }

        @Override
        public void setFileNamePattern(FileNamePattern fileNamePattern) {
            // no‑op
        }

        @Override
        public FileNamePattern getFileNamePattern() {
            return null;
        }

        @Override
        public void setCompressionMode(CompressionMode compressionMode) {
            // no‑op
        }

        @Override
        public CompressionMode getCompressionMode() {
            return null;
        }
    }

    @Test
    public void testStop() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Ensure the policy can be started – start() should set the internal
        // started flag to true.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke stop() – the method under test.
        policy.stop();

        // After stop() the policy must report that it is no longer started.
        assertFalse("Policy should not be started after stop()", policy.isStarted());

        // Calling stop() again must be safe and leave the state unchanged.
        policy.stop();
        assertFalse("Policy should remain not started after a second stop()", policy.isStarted());
    }
}
