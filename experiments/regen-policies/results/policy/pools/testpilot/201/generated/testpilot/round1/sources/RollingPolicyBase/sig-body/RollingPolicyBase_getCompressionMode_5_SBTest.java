package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_5_SBTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} that
     * exposes a public setter for the protected {@code compressionMode}
     * field so that we can manipulate it in the test.
     */
    private static class TestRollingPolicy extends RollingPolicyBase<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public void setParent(FileAppender<Object> parent) {
            // no‑op for test
        }

        @Override
        public FileAppender<Object> getParent() {
            return null;
        }

        /** Expose the protected field for test purposes. */
        public void setCompressionModePublic(CompressionMode mode) {
            this.compressionMode = mode;
        }
    }

    @Test
    public void testGetCompressionMode() {
        TestRollingPolicy policy = new TestRollingPolicy();

        // By default the compression mode should be NONE.
        assertEquals("Default compression mode should be NONE",
                CompressionMode.NONE, policy.getCompressionMode());

        // Change the compression mode to GZIP and verify the getter reflects it.
        policy.setCompressionModePublic(CompressionMode.GZ);
        assertEquals("Compression mode should be GZ after setting it",
                CompressionMode.GZ, policy.getCompressionMode());

        // Change the compression mode to ZIP and verify again.
        policy.setCompressionModePublic(CompressionMode.ZIP);
        assertEquals("Compression mode should be ZIP after setting it",
                CompressionMode.ZIP, policy.getCompressionMode());
    }
}
