package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_4_SBTest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op for test
        }

        @Override
        public void setFileNamePattern(FileNamePattern fileNamePattern) {
            // no‑op for test
        }

        @Override
        public FileNamePattern getFileNamePattern() {
            return null;
        }
    }

    @Test
    public void testGetCompressionMode() {
        TestRollingPolicy policy = new TestRollingPolicy();

        // By default the compression mode should be NONE
        assertEquals("Default compression mode should be NONE",
                CompressionMode.NONE, policy.getCompressionMode());

        // Set a known compression mode using the public setter (string based)
        policy.setCompressionMode("GZ");
        assertEquals("Compression mode should be GZ after setting it",
                CompressionMode.GZ, policy.getCompressionMode());

        // Change to another mode and verify
        policy.setCompressionMode("ZIP");
        assertEquals("Compression mode should be ZIP after setting it",
                CompressionMode.ZIP, policy.getCompressionMode());
    }
}
