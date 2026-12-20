package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_4_STest {

    @Test
    public void testGetCompressionMode() {
        // Create a minimal concrete instance of the abstract RollingPolicyBase.
        // We implement the required abstract methods and expose the protected
        // setCompressionMode(String) method as public so the test can invoke it.
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public String getActiveFileName() {
                // Not needed for this test – return a dummy value.
                return null;
            }

            @Override
            public void rollover() {
                // No‑op for testing.
            }

            // Expose the protected setter with public visibility.
            @Override
            public void setCompressionMode(String compressionMode) {
                super.setCompressionMode(compressionMode);
            }
        };

        // 1. Verify the default compression mode is NONE.
        assertEquals("Default compression mode should be NONE",
                CompressionMode.NONE, policy.getCompressionMode());

        // 2. Set compression mode to GZIP and verify.
        policy.setCompressionMode("gzip");
        assertEquals("Compression mode should be GZ after setting 'gzip'",
                CompressionMode.GZ, policy.getCompressionMode());

        // 3. Set compression mode to ZIP and verify.
        policy.setCompressionMode("zip");
        assertEquals("Compression mode should be ZIP after setting 'zip'",
                CompressionMode.ZIP, policy.getCompressionMode());

        // 4. Set compression mode back to NONE (case‑insensitive) and verify.
        policy.setCompressionMode("NONE");
        assertEquals("Compression mode should be NONE after setting 'NONE'",
                CompressionMode.NONE, policy.getCompressionMode());
    }
}
