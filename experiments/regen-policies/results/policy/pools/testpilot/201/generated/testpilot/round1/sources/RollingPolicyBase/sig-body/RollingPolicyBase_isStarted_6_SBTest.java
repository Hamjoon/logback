package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#isStarted()}.
 */
public class RollingPolicyBase_isStarted_6_SBTest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} required for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // No‑op for test
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testIsStarted() {
        // Arrange: create the policy and verify the initial state.
        TestRollingPolicy policy = new TestRollingPolicy();
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // Provide the required context and parent appender.
        policy.setContext(new ContextBase());
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        policy.setParent(mockAppender);

        // Act: start the policy.
        policy.start();

        // Assert: the policy reports it has been started.
        assertTrue("Policy should be started after start()", policy.isStarted());
    }
}
