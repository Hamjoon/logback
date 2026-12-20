package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBase_determineCompressionMode_1_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code determineCompressionMode()}
     * method and provides minimal implementations of the abstract methods required by
     * {@link RollingPolicyBase}.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /** Expose the protected method for the test. */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        /* --------------------------------------------------------------------- */
        /*  Implement the abstract methods required by RollingPolicyBase.        */
        /* --------------------------------------------------------------------- */

        @Override
        public String getActiveFileName() {
            // Not needed for this test – return a dummy value.
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            // Not needed for this test – return a dummy value.
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            // Not needed for this test – return a dummy value.
            return null;
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        ContextBase context = new ContextBase();
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setContext(context);

        // ---- GZIP case ----
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals("Compression mode should be GZ for .gz pattern",
                CompressionMode.GZ, policy.getCompressionMode());

        // ---- ZIP case ----
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals("Compression mode should be ZIP for .zip pattern",
                CompressionMode.ZIP, policy.getCompressionMode());

        // ---- No compression case ----
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();
        assertEquals("Compression mode should be NONE when pattern has no compression suffix",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
