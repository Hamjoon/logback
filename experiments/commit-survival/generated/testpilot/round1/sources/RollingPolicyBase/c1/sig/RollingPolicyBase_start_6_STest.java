package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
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
    }

    @Test
    public void testStart() {
        // Arrange: create a concrete RollingPolicyBase and configure it.
        TestRollingPolicy policy = new TestRollingPolicy();

        // Provide a mock Context to avoid NPEs inside ContextAwareBase.
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Supply a valid FileNamePattern – this is the only mandatory property for start().
        policy.setFileNamePattern(new FileNamePattern("test-%d{yyyy-MM-dd}.log", null));

        // Act: invoke the method under test.
        policy.start();

        // Assert: the policy should be marked as started.
        assertTrue("RollingPolicyBase should be started when a valid FileNamePattern is set", policy.isStarted());

        // Additionally verify that no error was reported to the context's StatusManager.
        // The ContextAwareBase adds errors via its internal StatusManager, which we can
        // obtain from the mock Context. We simply ensure that addError was never called.
        Mockito.verify(mockContext, Mockito.never()).addError(Mockito.anyString());
    }
}
