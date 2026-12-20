package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_4_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link RollingPolicyBase}
     * that provides the required abstract method implementations.
     */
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

        /**
         * In the version of Logback used for the kata the abstract method
         * {@code getFileNamePattern()} returns a {@code String}.  We therefore
         * implement it with the matching signature.
         */
        @Override
        public String getFileNamePattern() {
            return null;
        }

        /**
         * {@code RollingPolicyBase} also declares {@code getActiveFileName()} as
         * abstract.  Returning {@code null} is sufficient for the purpose of this
         * test.
         */
        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testGetCompressionMode() {
        TestRollingPolicy policy = new TestRollingPolicy();

        // By default the compression mode should be NONE
        assertEquals("Default compression mode should be NONE",
                CompressionMode.NONE, policy.getCompressionMode());

        // Set a known compression mode using the enum‑based setter (available in all
        // supported Logback versions)
        policy.setCompressionMode(CompressionMode.GZ);
        assertEquals("Compression mode should be GZ after setting it",
                CompressionMode.GZ, policy.getCompressionMode());

        // Change to another mode and verify
        policy.setCompressionMode(CompressionMode.ZIP);
        assertEquals("Compression mode should be ZIP after setting it",
                CompressionMode.ZIP, policy.getCompressionMode());
    }
}
