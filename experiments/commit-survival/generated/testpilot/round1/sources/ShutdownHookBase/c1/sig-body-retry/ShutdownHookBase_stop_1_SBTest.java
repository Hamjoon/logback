package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 * The test creates a concrete subclass that exposes the method, injects a
 * mocked {@link ContextBase}, invokes {@code stop()}, and verifies that the
 * underlying {@code ContextBase.stop()} is called exactly once.
 */
public class ShutdownHookBase_stop_1_SBTest {

    /**
     * Concrete subclass that makes {@code stop()} publicly accessible.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        TestShutdownHook(Context ctx) {
            setContext(ctx);
        }

        /** Expose the protected {@code stop()} for testing. */
        void invokeStop() {
            super.stop();
        }

        /** Required implementation of the abstract {@code run()} method. */
        @Override
        public void run() {
            // No operation needed for this test.
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock ContextBase and the test hook instance.
        ContextBase mockContext = Mockito.mock(ContextBase.class);
        TestShutdownHook hook = new TestShutdownHook(mockContext);

        // Act: invoke the protected stop() method via the public wrapper.
        hook.invokeStop();

        // Assert: verify that the mock context's stop() method was called exactly once.
        Mockito.verify(mockContext, Mockito.times(1)).stop();
    }
}
