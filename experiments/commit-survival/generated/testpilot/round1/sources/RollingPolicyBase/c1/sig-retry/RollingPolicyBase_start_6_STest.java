package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingPolicyBase#start()} method.
 */
public class RollingPolicyBase_start_6_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} required for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() {
            // No‑op – not needed for this test.
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // No‑op – not needed for this test.
        }

        @Override
        public FileAppender<?> getParent() {
            return null;
        }

        @Override
        public String getActiveFileName() {
            // Not needed for this test – return null.
            return null;
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a concrete RollingPolicyBase and configure it.
        TestRollingPolicy policy = new TestRollingPolicy();

        // Provide a mock Context to avoid NPEs inside ContextAwareBase.
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Supply a valid FileNamePattern – this is the only mandatory property for start().
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Act: invoke the method under test.
        policy.start();

        // Assert: the policy should be marked as started.
        assertTrue("RollingPolicyBase should be started when a valid FileNamePattern is set",
                policy.isStarted());
    }
}
