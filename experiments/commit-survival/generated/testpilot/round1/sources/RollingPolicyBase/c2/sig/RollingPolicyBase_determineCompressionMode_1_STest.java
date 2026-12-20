package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_STest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} that simply
     * exposes the protected {@code determineCompressionMode()} method for testing.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase<Object> {

        // expose the protected method
        void exposeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        // -----------------------------------------------------------------
        // Stub implementations of the abstract members required by the base
        // class. They are not used by the test.
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public boolean isTriggeringEvent(Object eventObject) {
            return false;
        }

        @Override
        public void rollover() throws RolloverFailure {
            // no‑op
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        // -------------------------------------------------------------
        // 1) Pattern ending with ".gz" → CompressionMode.GZ expected
        // -------------------------------------------------------------
        ContextBase ctx = new ContextBase();
        DummyRollingPolicy gzPolicy = new DummyRollingPolicy();
        gzPolicy.setContext(ctx);
        gzPolicy.setFileNamePattern(new FileNamePattern("logs/app-%d{yyyy-MM-dd}.gz", ctx));
        gzPolicy.exposeDetermineCompressionMode();
        assertEquals("Compression mode should be GZ for pattern ending with .gz",
                CompressionMode.GZ, gzPolicy.getCompressionMode());

        // -------------------------------------------------------------
        // 2) Pattern without compression suffix → CompressionMode.NONE expected
        // -------------------------------------------------------------
        DummyRollingPolicy nonePolicy = new DummyRollingPolicy();
        nonePolicy.setContext(ctx);
        nonePolicy.setFileNamePattern(new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log", ctx));
        nonePolicy.exposeDetermineCompressionMode();
        assertEquals("Compression mode should be NONE for pattern without compression suffix",
                CompressionMode.NONE, nonePolicy.getCompressionMode());
    }
}
