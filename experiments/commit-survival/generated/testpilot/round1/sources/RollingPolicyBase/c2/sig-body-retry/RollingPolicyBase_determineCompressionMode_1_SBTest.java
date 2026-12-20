package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_SBTest {

    /**
     * Simple concrete subclass that exposes the protected members of {@link RollingPolicyBase}
     * needed for the test.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /** Required abstract method from {@link RollingPolicy}. Not used in this test. */
        @Override
        public String getActiveFileName() {
            return null;
        }

        /** Helper to set the raw pattern string (bypassing the usual validation). */
        void setFileNamePatternStr(String pattern) {
            this.fileNamePatternStr = pattern;
        }

        /** Invoke the protected {@code determineCompressionMode} method. */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        TestRollingPolicy policy = new TestRollingPolicy();

        // 1. .gz suffix → GZ compression
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected GZ compression for .gz suffix",
                CompressionMode.GZ, policy.getCompressionMode());

        // 2. .zip suffix → ZIP compression
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.log.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected ZIP compression for .zip suffix",
                CompressionMode.ZIP, policy.getCompressionMode());

        // 3. No known suffix → NONE compression
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected NO compression for unknown suffix",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
