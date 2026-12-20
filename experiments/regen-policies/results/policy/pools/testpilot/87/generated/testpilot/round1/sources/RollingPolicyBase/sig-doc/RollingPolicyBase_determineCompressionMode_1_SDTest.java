package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_SDTest {

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} that exposes the
     * protected {@code determineCompressionMode()} method for testing.
     */
    private static class TestPolicy extends RollingPolicyBase {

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
        public void setParent(FileAppender<?> parent) {
            // no‑op for test
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /** Calls the protected method under test. */
        public void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        /** Exposes the resulting compression mode. */
        public CompressionMode getCompressionMode() {
            return this.compressionMode;
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        // .gz → GZIP
        TestPolicy gzPolicy = new TestPolicy();
        gzPolicy.setFileNamePattern("log-%d{yyyy-MM-dd}.gz");
        gzPolicy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZIP, gzPolicy.getCompressionMode());

        // .zip → ZIP
        TestPolicy zipPolicy = new TestPolicy();
        zipPolicy.setFileNamePattern("log-%d{yyyy-MM-dd}.zip");
        zipPolicy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, zipPolicy.getCompressionMode());

        // no recognised suffix → NONE
        TestPolicy nonePolicy = new TestPolicy();
        nonePolicy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        nonePolicy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, nonePolicy.getCompressionMode());
    }
}
