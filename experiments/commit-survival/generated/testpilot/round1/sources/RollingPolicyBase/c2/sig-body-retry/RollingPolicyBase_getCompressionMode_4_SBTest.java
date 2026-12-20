package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_4_SBTest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
    private static class TestRollingPolicy extends RollingPolicyBase {
        // LifeCycle methods
        public void start() {
            // no‑op
        }

        public void stop() {
            // no‑op
        }

        public boolean isStarted() {
            return true;
        }

        // RollingPolicy methods
        public void rollover() {
            // no‑op
        }

        public String getActiveFileName() {
            return null;
        }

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
        policy.setCompressionMode(CompressionMode.GZ);
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());

        // Change to ZIP and verify
        policy.setCompressionMode(CompressionMode.ZIP);
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());
    }
}
