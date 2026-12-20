package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code determineCompressionMode}
     * method and captures the {@code addInfo} messages for verification.
     */
    static class TestPolicy extends RollingPolicyBase<Object> {
        // captured info message
        String lastInfo;

        @Override
        public void addInfo(String msg) {
            // store the message instead of delegating to the real status manager
            this.lastInfo = msg;
        }

        /** expose the protected method for the test */
        void exposeDetermineCompressionMode() {
            super.determineCompressionMode();
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        TestPolicy policy = new TestPolicy();

        // ---- GZ compression ----
        policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.gz";
        policy.exposeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.compressionMode);
        assertEquals("Will use gz compression", policy.lastInfo);

        // ---- ZIP compression ----
        policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.zip";
        policy.exposeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, policy.compressionMode);
        assertEquals("Will use zip compression", policy.lastInfo);

        // ---- XZ compression ----
        policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.xz";
        policy.exposeDetermineCompressionMode();
        assertEquals(CompressionMode.XZ, policy.compressionMode);
        assertEquals("Will use xz compression", policy.lastInfo);

        // ---- No compression ----
        policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.log";
        policy.exposeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.compressionMode);
        assertEquals("No compression will be used", policy.lastInfo);
    }
}
