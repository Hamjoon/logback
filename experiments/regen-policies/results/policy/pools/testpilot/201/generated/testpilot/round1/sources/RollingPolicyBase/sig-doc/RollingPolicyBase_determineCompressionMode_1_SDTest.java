package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code determineCompressionMode()} method of
 * {@link RollingPolicyBase}. The test creates a concrete subclass that
 * exposes the method and verifies that the {@code compressionMode} field is
 * set correctly for various file name patterns.
 */
public class RollingPolicyBase_determineCompressionMode_1_SDTest {

    /**
     * Concrete subclass of {@link RollingPolicyBase} that makes the protected
     * {@code determineCompressionMode()} method and the {@code compressionMode}
     * field accessible for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        // expose the protected method
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        // expose the protected field via a public getter
        CompressionMode getCompressionMode() {
            return this.compressionMode;
        }

        // Minimal implementations of the abstract methods
        @Override
        public boolean start() {
            // No real start‑up logic needed for this test
            return true;
        }

        @Override
        public void stop() {
            // No real shutdown logic needed for this test
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        ContextBase ctx = new ContextBase();

        // Patterns and the expected compression modes
        String[] patterns = {
                "log-%d{yyyy-MM-dd}.gz",   // GZIP
                "log-%d{yyyy-MM-dd}.zip",  // ZIP
                "log-%d{yyyy-MM-dd}.xz",   // XZ
                "log-%d{yyyy-MM-dd}.log"   // NONE
        };
        CompressionMode[] expectedModes = {
                CompressionMode.GZIP,
                CompressionMode.ZIP,
                CompressionMode.XZ,
                CompressionMode.NONE
        };

        for (int i = 0; i < patterns.length; i++) {
            FileNamePattern fnp = new FileNamePattern(patterns[i], ctx);
            TestRollingPolicy rp = new TestRollingPolicy();
            rp.setFileNamePattern(fnp);

            // invoke the method under test
            rp.invokeDetermineCompressionMode();

            // verify the result
            assertEquals("Pattern: " + patterns[i],
                    expectedModes[i],
                    rp.getCompressionMode());
        }
    }
}
