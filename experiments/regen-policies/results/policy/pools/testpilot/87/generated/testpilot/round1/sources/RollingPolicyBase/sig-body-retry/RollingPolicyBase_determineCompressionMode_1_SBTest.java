package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code determineCompressionMode()} method of
 * {@link RollingPolicyBase}. The method is exercised via a concrete subclass
 * that exposes a public wrapper.
 */
public class RollingPolicyBase_determineCompressionMode_1_SBTest {

    /**
     * Simple concrete subclass that makes the protected members of
     * {@link RollingPolicyBase} accessible for the test.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /** Expose the protected method for the test. */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        /** Helper to set the file name pattern string. */
        void setPatternString(String pattern) {
            this.fileNamePatternStr = pattern;
        }

        /** Expose the detected compression mode (must be public to satisfy the
         *  {@link RollingPolicy} contract). */
        @Override
        public CompressionMode getCompressionMode() {
            return this.compressionMode;
        }

        /** Required abstract method – not needed for this test. */
        @Override
        public String getActiveFileName() {
            return null; // dummy implementation
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        // Arrange – a RollingPolicyBase instance with a mocked Context
        TestRollingPolicy policy = new TestRollingPolicy();
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // 1. .gz suffix → GZ compression
        policy.setPatternString("logs/app-%d{yyyy-MM-dd}.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected GZ compression for .gz suffix",
                CompressionMode.GZ, policy.getCompressionMode());

        // 2. .zip suffix → ZIP compression
        policy.setPatternString("logs/app-%d{yyyy-MM-dd}.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected ZIP compression for .zip suffix",
                CompressionMode.ZIP, policy.getCompressionMode());

        // 3. No recognised suffix → NONE compression
        policy.setPatternString("logs/app-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected NO compression for unknown suffix",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
