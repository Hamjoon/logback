package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_adjustCompressionModeAndFileNamePatternStrIfNecessary_2_SBTest {

    /**
     * Concrete subclass that exposes the protected method and forces the XZ library
     * to be reported as unavailable.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        TestRollingPolicy() {
            // Provide a minimal context required by the base class.
            setContext(new ContextBase());
        }

        @Override
        protected boolean isClassLoadable(String className,
                                          ch.qos.logback.core.spi.ContextAware contextAware) {
            // Simulate a missing XZ library.
            if ("org.tukaani.xz.XZOutputStream".equals(className)) {
                return false;
            }
            // Defer to the default implementation for any other class.
            return super.isClassLoadable(className, contextAware);
        }

        /** Expose the protected method for the test. */
        void invokeAdjustCompressionModeAndFileNamePatternStrIfNecessary() {
            super.adjustCompressionModeAndFileNamePatternStrIfNecessary();
        }
    }

    @Test
    public void testAdjustCompressionModeAndFileNamePatternStrIfNecessary() {
        // Arrange: create a policy that thinks it should use XZ compression.
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.compressionMode = CompressionMode.XZ;
        policy.fileNamePatternStr = "log-%d{yyyy-MM-dd}.%i.xz";

        // Act: invoke the method under test.
        policy.invokeAdjustCompressionModeAndFileNamePatternStrIfNecessary();

        // Assert: the policy should have fallen back to GZ compression and
        // the file name pattern suffix should have been replaced accordingly.
        assertEquals("Compression mode should have been downgraded to GZ",
                     CompressionMode.GZ, policy.compressionMode);
        assertEquals("File name pattern suffix should be changed from .xz to .gz",
                     "log-%d{yyyy-MM-dd}.%i.gz", policy.fileNamePatternStr);
    }
}
