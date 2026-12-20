package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_adjustCompressionModeAndFileNamePatternStrIfNecessary_2_STest {

    /**
     * Concrete subclass that exposes the protected members of {@link RollingPolicyBase}
     * so that we can invoke {@code adjustCompressionModeAndFileNamePatternStrIfNecessary()}
     * and inspect the resulting state.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        TestRollingPolicy() {
            // RollingPolicyBase expects a Context; ContextBase is a simple implementation.
            setContext(new ContextBase());
        }

        /** Invoke the protected method under test. */
        void invokeAdjust() {
            adjustCompressionModeAndFileNamePatternStrIfNecessary();
        }

        /** Helper setters for the protected fields. */
        void setFileNamePatternStr(String pattern) {
            this.fileNamePatternStr = pattern;
        }

        void setCompressionMode(CompressionMode mode) {
            this.compressionMode = mode;
        }

        /** Helper getters for verification. */
        @Override
        public CompressionMode getCompressionMode() {
            return this.compressionMode;
        }

        String getFileNamePatternStr() {
            return this.fileNamePatternStr;
        }

        /* ----------------------------------------------------------------------
         * Minimal implementations of the abstract methods required by
         * RollingPolicyBase. They are not used by the test.
         * ---------------------------------------------------------------------- */
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void rollover() {
            // no‑op
        }
    }

    @Test
    public void testAdjustCompressionModeAndFileNamePatternStrIfNecessary() {
        TestRollingPolicy rp = new TestRollingPolicy();

        // --------------------------------------------------------------
        // 1. Pattern ends with ".gz" and compressionMode is not set.
        // --------------------------------------------------------------
        rp.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.log.gz");
        rp.setCompressionMode(null);
        rp.invokeAdjust();

        assertEquals("Compression mode should be inferred as GZ",
                CompressionMode.GZ, rp.getCompressionMode());
        assertEquals("File name pattern should have the .gz suffix stripped",
                "logs/app-%d{yyyy-MM-dd}.log", rp.getFileNamePatternStr());

        // --------------------------------------------------------------
        // 2. Pattern ends with ".zip" and compressionMode is not set.
        // --------------------------------------------------------------
        rp.setFileNamePatternStr("logs/app-%i.zip");
        rp.setCompressionMode(null);
        rp.invokeAdjust();

        assertEquals("Compression mode should be inferred as ZIP",
                CompressionMode.ZIP, rp.getCompressionMode());
        assertEquals("File name pattern should have the .zip suffix stripped",
                "logs/app-%i", rp.getFileNamePatternStr());

        // --------------------------------------------------------------
        // 3. Pattern has no compression suffix and compressionMode is not set.
        // --------------------------------------------------------------
        rp.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.log");
        rp.setCompressionMode(null);
        rp.invokeAdjust();

        assertEquals("When no suffix is present, compression mode should be NONE",
                CompressionMode.NONE, rp.getCompressionMode());
        assertEquals("File name pattern should remain unchanged",
                "logs/app-%d{yyyy-MM-dd}.log", rp.getFileNamePatternStr());
    }
}
