package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link ShutdownHookBase#stop()}.
 */
public class ShutdownHookBase_stop_1_SDTest {

    /**
     * A concrete subclass that exposes the protected {@code stop()} method for testing.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        TestShutdownHook(Context ctx) {
            setContext(ctx);
        }

        /** Calls the protected {@code stop()} implementation. */
        void invokeStop() {
            super.stop();
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock Context and a hook instance bound to it.
        Context mockContext = Mockito.mock(Context.class);
        TestShutdownHook hook = new TestShutdownHook(mockContext);

        // Act: invoke the protected stop() method via the public wrapper.
        hook.invokeStop();

        // Assert: the hook must delegate to the context's stop() exactly once.
        Mockito.verify(mockContext, Mockito.times(1)).stop();
    }
}
