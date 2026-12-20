package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_SBDTest {

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} that exposes the
     * protected {@code determineCompressionMode()} method and the protected
     * fields needed for the test.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // expose the protected field for the test
        void setFileNamePatternStr(String pattern) {
            this.fileNamePatternStr = pattern;
        }

        // expose the protected field for verification – must be public to satisfy
        // the {@link RollingPolicy} contract
        @Override
        public CompressionMode getCompressionMode() {
            return this.compressionMode;
        }

        // expose the protected method under test
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        // -----------------------------------------------------------------
        // Implement the abstract members required by RollingPolicyBase
        // -----------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            // Not needed for this test – return a dummy value
            return null;
        }

        @Override
        public String getCurrentFileName() {
            // Not needed for this test – return a dummy value
            return null;
        }

        // abstract methods from RollingPolicyBase – no‑op implementations are sufficient
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void rollover() {
            // no‑op
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        TestRollingPolicy rp = new TestRollingPolicy();

        // case 1: .gz suffix → GZIP compression
        rp.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.gz");
        rp.invokeDetermineCompressionMode();
        assertEquals("Expected GZ compression for .gz suffix",
                CompressionMode.GZ, rp.getCompressionMode());

        // case 2: .zip suffix → ZIP compression
        rp.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.zip");
        rp.invokeDetermineCompressionMode();
        assertEquals("Expected ZIP compression for .zip suffix",
                CompressionMode.ZIP, rp.getCompressionMode());

        // case 3: no recognised suffix → no compression
        rp.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.log");
        rp.invokeDetermineCompressionMode();
        assertEquals("Expected NONE compression for unknown suffix",
                CompressionMode.NONE, rp.getCompressionMode());
    }
}
