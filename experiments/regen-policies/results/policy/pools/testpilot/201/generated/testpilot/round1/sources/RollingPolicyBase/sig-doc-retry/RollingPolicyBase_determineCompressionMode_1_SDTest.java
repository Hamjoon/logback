package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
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
     * {@code determineCompressionMode()} method accessible for testing.
     * Only the abstract methods required by {@link RollingPolicyBase} are
     * implemented with minimal (no‑op) behaviour.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /** expose the protected method */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        // -----------------------------------------------------------------
        // Implement the abstract members required by RollingPolicyBase.
        // -----------------------------------------------------------------

        @Override
        public void start() {
            // No real start‑up logic needed for this test
        }

        @Override
        public void stop() {
            // No real shutdown logic needed for this test
        }

        @Override
        public String getActiveFileName() {
            // Not used in this test
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            // Not used in this test
            return null;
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
            TestRollingPolicy rp = new TestRollingPolicy();

            // RollingPolicyBase expects a pattern string, not a FileNamePattern
            rp.setFileNamePattern(patterns[i]);

            // invoke the method under test
            rp.invokeDetermineCompressionMode();

            // verify the result using the public getter defined in RollingPolicyBase
            assertEquals("Pattern: " + patterns[i],
                    expectedModes[i],
                    rp.getCompressionMode());
        }
    }
}
