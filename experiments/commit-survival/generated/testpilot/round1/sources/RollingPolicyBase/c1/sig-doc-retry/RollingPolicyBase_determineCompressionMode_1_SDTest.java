package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code determineCompressionMode()} method of
 * {@link RollingPolicyBase}. The test verifies that the compression mode is
 * correctly derived from the {@code FileNamePattern} suffix (".gz", ".zip"
 * or none).
 */
public class RollingPolicyBase_determineCompressionMode_1_SDTest {

    /**
     * A concrete subclass that exposes the protected behaviour of
     * {@link RollingPolicyBase} for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        private FileAppender<?> parent;

        /** expose the protected method */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            this.parent = parent;
        }

        @Override
        public FileAppender<?> getParent() {
            return this.parent;
        }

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

        /**
         * Required abstract method from {@link RollingPolicy}.
         * For the purpose of this test the active file name is irrelevant,
         * so we simply return {@code null}.
         */
        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        // arrange
        TestRollingPolicy policy = new TestRollingPolicy();
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // 1. .gz suffix → GZIP compression
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected GZIP compression for .gz suffix",
                CompressionMode.GZ, policy.getCompressionMode());

        // 2. .zip suffix → ZIP compression
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected ZIP compression for .zip suffix",
                CompressionMode.ZIP, policy.getCompressionMode());

        // 3. no recognised suffix → no compression
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();
        assertEquals("Expected no compression for unknown suffix",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
