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
        // RollingPolicyBase is abstract; we need to implement the abstract method(s).
        @Override
        public String getActiveFileName() {
            // For the purpose of this test the active file name is irrelevant.
            return null;
        }

        // expose the protected field for setting the pattern
        void setFileNamePatternStr(String pattern) {
            this.fileNamePatternStr = pattern;
        }

        // invoke the method under test
        void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }

        // No need to override getCompressionMode(); the public method from RollingPolicyBase
        // already returns the protected field `compressionMode`.
    }

    @Test
    public void testDetermineCompressionMode() {
        TestRollingPolicy policy = new TestRollingPolicy();

        // case 1: .gz suffix → GZ compression
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected GZ compression for .gz suffix",
                CompressionMode.GZ, policy.getCompressionMode());

        // case 2: .zip suffix → ZIP compression
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected ZIP compression for .zip suffix",
                CompressionMode.ZIP, policy.getCompressionMode());

        // case 3: no known suffix → NONE compression
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected NO compression for unknown suffix",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
