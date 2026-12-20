package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#stop()}.
 */
public class RollingPolicyBase_stop_7_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and exercise the {@code stop()} method.
     */
    private static class MinimalRollingPolicy extends RollingPolicyBase {

        // Required abstract methods – provide no‑op implementations.
        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a concrete RollingPolicyBase instance and a mock parent appender.
        MinimalRollingPolicy policy = new MinimalRollingPolicy();
        FileAppender<?> mockAppender = Mockito.mock(FileAppender.class);
        ContextBase context = new ContextBase();

        // Wire the policy with a context and a parent appender.
        policy.setContext(context);
        policy.setParent(mockAppender);

        // Act: start the policy (so that it is in the "started" state) and then stop it.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        policy.stop();

        // Assert: after stop() the policy must report not started.
        assertFalse("Policy should not be started after stop()", policy.isStarted());

        // Additionally, verify that stop() does not affect the parent appender reference.
        // (The contract of RollingPolicyBase does not clear the parent on stop.)
        assertThat(policy.getParent(), is(mockAppender));
    }
}
