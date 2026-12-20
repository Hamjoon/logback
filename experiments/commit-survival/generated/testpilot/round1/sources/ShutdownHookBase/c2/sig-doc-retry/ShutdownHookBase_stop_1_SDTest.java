package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;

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

        /** Required abstract method from {@link Runnable}. */
        @Override
        public void run() {
            // No‑op for the purpose of this test.
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock that implements both Context and LifeCycle.
        Context mockContext = Mockito.mock(
                Context.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        // Act: invoke the protected stop() method via the public wrapper.
        TestShutdownHook hook = new TestShutdownHook(mockContext);
        hook.invokeStop();

        // Assert: the hook must delegate to the context's stop() exactly once.
        LifeCycle lc = (LifeCycle) mockContext;
        Mockito.verify(lc, times(1)).stop();
    }
}
