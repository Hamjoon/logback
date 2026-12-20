package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_4_SBTest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
    private static class TestRollingPolicy extends RollingPolicyBase {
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
        public void rollover() {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }
    }

    @Test
    public void testGetCompressionMode() {
        TestRollingPolicy policy = new TestRollingPolicy();

        // Default compression mode should be NONE
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());

        // Change to GZIP and verify
        policy.setCompressionMode("gzip");
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());

        // Change to ZIP and verify
        policy.setCompressionMode("zip");
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());
    }
}
