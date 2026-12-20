package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_4_SBTest {

    @Test
    public void testGetCompressionMode() {
        // Create a minimal concrete instance of the abstract RollingPolicyBase
        RollingPolicyBase policy = new RollingPolicyBase() {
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
                return false;
            }

            @Override
            public void rollover() {
                // no‑op
            }
        };

        // 1. Verify the default compression mode (should be NONE)
        assertEquals("Default compression mode should be NONE",
                CompressionMode.NONE, policy.getCompressionMode());

        // 2. Change the compression mode to GZIP and verify
        policy.setCompressionMode("gzip");
        assertEquals("Compression mode should be GZIP after setting it",
                CompressionMode.GZIP, policy.getCompressionMode());

        // 3. Change the compression mode to ZIP and verify
        policy.setCompressionMode("zip");
        assertEquals("Compression mode should be ZIP after setting it",
                CompressionMode.ZIP, policy.getCompressionMode());
    }
}
