package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBase_stop_7_SBTest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * exercise the {@code start()} / {@code stop()} lifecycle methods.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() {
            // no‑op for the test
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op for the test
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // no‑op for the test
        }

        @Override
        public String getFileNamePattern() {
            return null;
        }

        @Override
        public void setCompressionMode(CompressionMode compressionMode) {
            // no‑op for the test
        }

        @Override
        public CompressionMode getCompressionMode() {
            return null;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testStop() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // The policy should be not started initially.
        assertFalse("Policy should be stopped before start()", policy.isStarted());

        // Start the policy – this should set the internal 'started' flag to true.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke stop() – the method under test.
        policy.stop();

        // Verify that the internal flag has been cleared.
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        // Calling stop() a second time must remain safe and keep the flag false.
        policy.stop();
        assertFalse("Policy should stay stopped after a second stop()", policy.isStarted());
    }
}
