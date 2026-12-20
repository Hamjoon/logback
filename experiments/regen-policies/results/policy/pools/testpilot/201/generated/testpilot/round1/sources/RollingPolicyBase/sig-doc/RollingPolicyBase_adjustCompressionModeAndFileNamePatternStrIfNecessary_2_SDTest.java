package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the behaviour of {@link RollingPolicyBase#adjustCompressionModeAndFileNamePatternStrIfNecessary()}
 * when XZ compression is requested but the XZ library is not present.
 */
public class RollingPolicyBase_adjustCompressionModeAndFileNamePatternStrIfNecessary_2_SDTest {

    /**
     * A minimal concrete subclass that exposes the protected adjustment method.
     */
    private static class TestRollingPolicy extends RollingPolicyBase<Object> {

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void start() {
            // No‑op – we only need the object to be initialised for the test.
        }

        @Override
        public void stop() {
            // No‑op.
        }

        /** Calls the protected method under test. */
        void invokeAdjust() {
            adjustCompressionModeAndFileNamePatternStrIfNecessary();
        }
    }

    @Test
    public void testAdjustCompressionModeAndFileNamePatternStrIfNecessary() {
        // Arrange: create a policy that requests XZ compression and uses a .xz pattern.
        ContextBase context = new ContextBase();
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setContext(context);
        policy.setCompressionMode(CompressionMode.XZ);
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.log.xz", context));

        // Act: invoke the adjustment logic.
        policy.invokeAdjust();

        // Assert: compression mode should have fallen back to GZ.
        assertEquals("Compression mode should be downgraded to GZ when XZ is unavailable",
                CompressionMode.GZ, policy.getCompressionMode());

        // The file name pattern string should now end with ".gz" instead of ".xz".
        String adjustedPattern = policy.getFileNamePatternStr();
        assertThat("File name pattern should be rewritten to use .gz suffix",
                adjustedPattern, Matchers.endsWith(".gz"));
    }
}
