package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test that {@link RollingPolicyBase#determineCompressionMode()} correctly
 * sets the {@link RollingPolicyBase#compressionMode} based on the suffix of the
 * {@link FileNamePattern}.
 *
 * The original test failed because it tried to extend a generic version of
 * {@code RollingPolicyBase} that does not exist in the current Logback version.
 * This fixed version extends the non‑generic {@code RollingPolicyBase},
 * implements the required abstract methods, and exposes the protected
 * {@code determineCompressionMode()} method and {@code compressionMode}
 * field for verification.
 */
public class RollingPolicyBase_determineCompressionMode_1_STest {

    /**
     * Concrete subclass that simply forwards the abstract methods of
     * {@link RollingPolicyBase}.  It also provides public accessors for the
     * protected members we want to test.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void start() {
            // no‑op for the purpose of this test
        }

        @Override
        public void stop() {
            // no‑op for the purpose of this test
        }

        @Override
        public void rollover() {
            // no‑op for the purpose of this test
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op for the purpose of this test
        }

        @Override
        public FileAppender<?> getParent() {
            return null;
        }

        /** expose the protected method so the test can invoke it */
        public void callDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        /** expose the protected field for verification */
        public CompressionMode getCompressionMode() {
            return this.compressionMode;
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        ContextBase context = new ContextBase();
        TestRollingPolicy policy = new TestRollingPolicy();

        // give the policy a context – required for the FileNamePattern constructor
        policy.setContext(context);

        // .gz suffix → GZ
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.gz", context));
        policy.callDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());

        // .zip suffix → ZIP
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.zip", context));
        policy.callDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());

        // no compression suffix → NONE
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.log", context));
        policy.callDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }
}
