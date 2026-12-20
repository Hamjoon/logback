package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected method
 * {@link RollingPolicyBase#adjustCompressionModeAndFileNamePatternStrIfNecessary()}
 * when the XZ compression library is not available.
 */
public class RollingPolicyBase_adjustCompressionModeAndFileNamePatternStrIfNecessary_2_SBDTest {

    /**
     * Concrete subclass that exposes the protected method and allows us to
     * control the outcome of {@code isClassLoadable}.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        TestRollingPolicy() {
            // initialise with XZ compression and a pattern ending in .xz
            this.compressionMode = CompressionMode.XZ;
            this.fileNamePatternStr = "log-%d{yyyy-MM-dd}.%i" + CompressionMode.XZ_SUFFIX;
        }

        /** expose the protected method for the test */
        void exposeAdjust() {
            super.adjustCompressionModeAndFileNamePatternStrIfNecessary();
        }

        /** getters for verification */
        CompressionMode getCompressionMode() {
            return this.compressionMode;
        }

        String getFileNamePatternStr() {
            return this.fileNamePatternStr;
        }

        /** force the XZ library to be reported as missing */
        @Override
        protected boolean isClassLoadable(String className, ch.qos.logback.core.Context context) {
            // regardless of the actual classpath, pretend the XZ class cannot be loaded
            return false;
        }
    }

    @Test
    public void testAdjustCompressionModeAndFileNamePatternStrIfNecessary() {
        // arrange
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setContext(new ContextBase()); // required for status handling

        // act
        rp.exposeAdjust();

        // assert compression mode has been switched to GZ
        assertEquals("Compression mode should fall back to GZ", CompressionMode.GZ, rp.getCompressionMode());

        // assert the file name pattern suffix has been changed from .xz to .gz
        assertThat("File name pattern should end with .gz after fallback",
                rp.getFileNamePatternStr(), Matchers.endsWith(CompressionMode.GZ_SUFFIX));

        // assert a warning was logged about the missing XZ library
        StatusManager sm = rp.getStatusManager();
        assertNotNull("StatusManager should be present", sm);
        boolean warningFound = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("XZ library missing"));
        assertTrue("A warning about missing XZ library should have been added", warningFound);
    }
}
