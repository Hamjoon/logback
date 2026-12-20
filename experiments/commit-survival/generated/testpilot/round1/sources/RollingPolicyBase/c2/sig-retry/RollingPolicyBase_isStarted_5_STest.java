package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Fixed test for {@link RollingPolicyBase#isStarted()}.
 *
 * The original test failed because the signatures of the abstract methods in
 * {@link RollingPolicyBase} were incorrect (they use {@code String} for the
 * file‑name pattern, not {@code FileNamePattern}).  The dummy implementation
 * below now matches the real API and the test sets a minimal required
 * {@code fileNamePattern} so that {@code start()} can succeed.
 */
public class RollingPolicyBase_isStarted_5_STest {

    /** Minimal concrete implementation of the abstract {@link RollingPolicyBase}. */
    private static class DummyRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op
        }

        @Override
        public FileAppender<?> getParent() {
            return null;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // store the pattern so that start() can succeed
            super.setFileNamePattern(fileNamePattern);
        }

        @Override
        public String getFileNamePattern() {
            return super.getFileNamePattern();
        }

        @Override
        public void setCompressionMode(CompressionMode compressionMode) {
            super.setCompressionMode(compressionMode);
        }

        @Override
        public CompressionMode getCompressionMode() {
            return super.getCompressionMode();
        }
    }

    @Test
    public void testIsStarted() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Initially the policy should not be started
        assertThat("Policy should be not started initially", policy.isStarted(), is(false));

        // RollingPolicyBase requires a file name pattern before it can start
        policy.setFileNamePattern("dummy-%d{yyyy-MM-dd}.log");

        // After start() it must report started
        policy.start();
        assertThat("Policy should be started after start()", policy.isStarted(), is(true));

        // Calling start() again must keep it started
        policy.start();
        assertThat("Policy should remain started after a second start()", policy.isStarted(), is(true));

        // After stop() it must report not started
        policy.stop();
        assertThat("Policy should not be started after stop()", policy.isStarted(), is(false));
    }
}
