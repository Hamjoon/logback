package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link RollingPolicyBase#determineCompressionMode()}.
 *
 * The original test failed because {@code RollingPolicyBase} is not generic,
 * and the subclass did not implement the abstract methods required by the
 * base class.  This version provides a concrete subclass that implements the
 * minimal abstract contract, exposes the protected method, and captures the
 * {@code addInfo} messages for verification.
 */
public class RollingPolicyBase_determineCompressionMode_1_SBTest {

    /**
     * Simple concrete subclass that:
     * <ul>
     *   <li>exposes the protected {@code determineCompressionMode} method,</li>
     *   <li>captures the {@code addInfo} messages,</li>
     *   <li>provides no‑op implementations of the abstract methods required by
     *       {@link RollingPolicyBase}.</li>
     * </ul>
     */
    static class TestPolicy extends RollingPolicyBase {

        /** Captured info message from {@code addInfo}. */
        String lastInfo;

        /** No‑op implementation of the abstract {@code start} method. */
        @Override
        public void start() {
            // nothing to initialise for this test
        }

        /** No‑op implementation of the abstract {@code stop} method. */
        @Override
        public void stop() {
            // nothing to clean up for this test
        }

        /** Required abstract method – not used in this test. */
        @Override
        public String getActiveFileName() {
            return null;
        }

        /** Required abstract method – not used in this test. */
        @Override
        public FileNamePattern getCurrentPeriodsFileNamePattern() {
            return null;
        }

        /** Capture info messages instead of delegating to the real status manager. */
        @Override
        public void addInfo(String msg) {
            this.lastInfo = msg;
        }

        /** Expose the protected method for the test. */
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
