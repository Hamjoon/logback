package ch.qos.logback.core.hook;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Test that {@link ShutdownHookBase#stop()} correctly delegates to the
 * {@link ch.qos.logback.core.Context} implementation's {@code stop()} method.
 */
public class ShutdownHookBase_stop_1_SDTest {

    /**
     * Subclass that makes the protected {@code stop()} method visible for testing
     * and provides a no‑op implementation of the abstract {@code run()} method.
     */
    static class TestHook extends ShutdownHookBase {
        @Override
        public void run() {
            // No‑op – the test only cares about the stop() behaviour.
        }

        void invokeStop() {
            super.stop();
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock ContextBase (which implements Context and has stop())
        ContextBase mockContext = Mockito.mock(ContextBase.class);
        TestHook hook = new TestHook();
        hook.setContext(mockContext);

        // Act: invoke the protected stop() method via the subclass
        hook.invokeStop();

        // Assert: verify that the context's stop() method was called exactly once
        Mockito.verify(mockContext, Mockito.times(1)).stop();
    }
}
