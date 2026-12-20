package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingPolicyBase#start()} method.
 */
public class RollingPolicyBase_start_6_SBTest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and invoke {@code start()}.
     */
    private static class MinimalRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public String getActiveFileName() {
            return null; // not used in this test
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a concrete instance and a mock Context
        MinimalRollingPolicy policy = new MinimalRollingPolicy();
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Pre‑condition: the policy must not be started yet
        assertFalse("Policy should be not started before start()", policy.isStarted());

        // Act: invoke the method under test
        policy.start();

        // Assert: the internal started flag is set and the LifeCycle view reports started
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Additional sanity check: calling start() again does not unset the flag
        policy.start();
        assertTrue("Policy should remain started after a second start()", policy.isStarted());
    }
}
