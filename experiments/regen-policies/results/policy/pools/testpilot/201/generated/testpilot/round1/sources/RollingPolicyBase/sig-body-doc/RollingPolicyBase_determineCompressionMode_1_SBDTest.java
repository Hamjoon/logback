package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_SBDTest {

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} that exposes the
     * protected {@code determineCompressionMode()} method for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // expose the protected method
        void callDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        // abstract members of RollingPolicyBase -------------------------------------------------
        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void rollover() {
            // no‑op for the test
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        // -------------------------------------------------------------------------------
    }

    @Test
    public void testDetermineCompressionMode() {
        TestRollingPolicy policy = new TestRollingPolicy();

        // .gz  → GZIP
        policy.fileNamePatternStr = "logs/app.log.gz";
        policy.callDetermineCompressionMode();
        assertEquals("Expected GZIP compression for .gz suffix",
                CompressionMode.GZ, policy.compressionMode);

        // .zip → ZIP
        policy.fileNamePatternStr = "logs/app.log.zip";
        policy.callDetermineCompressionMode();
        assertEquals("Expected ZIP compression for .zip suffix",
                CompressionMode.ZIP, policy.compressionMode);

        // .xz  → XZ
        policy.fileNamePatternStr = "logs/app.log.xz";
        policy.callDetermineCompressionMode();
        assertEquals("Expected XZ compression for .xz suffix",
                CompressionMode.XZ, policy.compressionMode);

        // no recognised suffix → NONE
        policy.fileNamePatternStr = "logs/app.log";
        policy.callDetermineCompressionMode();
        assertEquals("Expected no compression for unknown suffix",
                CompressionMode.NONE, policy.compressionMode);
    }
}
