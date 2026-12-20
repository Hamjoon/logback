package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RollingPolicyBase_isStarted_5_STest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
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
        public void setFileNamePattern(FileNamePattern fileNamePattern) {
            // no‑op
        }

        @Override
        public FileNamePattern getFileNamePattern() {
            return null;
        }

        @Override
        public void setCompressionMode(CompressionMode compressionMode) {
            // no‑op
        }

        @Override
        public CompressionMode getCompressionMode() {
            return null;
        }
    }

    @Test
    public void testIsStarted() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Initially the policy should not be started
        assertThat("Policy should be not started initially", policy.isStarted(), is(false));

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
