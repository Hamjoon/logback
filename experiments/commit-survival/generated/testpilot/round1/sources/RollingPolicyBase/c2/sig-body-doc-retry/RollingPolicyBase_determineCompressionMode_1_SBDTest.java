package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_SBDTest {

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} that exposes the
     * protected {@code determineCompressionMode()} method for testing.
     */
    private static class TestPolicy extends RollingPolicyBase {

        // expose the protected method
        void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }

        // expose the resulting compression mode (must be public to satisfy the
        // abstract method contract in {@link RollingPolicyBase})
        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        // -----------------------------------------------------------------
        // Stub implementations of abstract members required by RollingPolicyBase
        // -----------------------------------------------------------------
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
        public FileAppender<?> getParent() {
            return null;
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // the test manipulates the protected field directly, so we do nothing here
        }

        @Override
        public String getFileNamePattern() {
            // return the pattern string that the test sets directly
            return fileNamePatternStr;
        }

        @Override
        public String getActiveFileName() {
            // not needed for this test
            return null;
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        TestPolicy policy = new TestPolicy();

        // 1. .gz suffix → GZIP compression
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.gz";
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());

        // 2. .zip suffix → ZIP compression
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.zip";
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());

        // 3. No recognized suffix → no compression
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log";
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }
}
