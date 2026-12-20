package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 * The method is exercised via a concrete subclass that exposes it as a public method.
 */
public class ShutdownHookBase_stop_1_STest {

    /**
     * Verifies that {@code ShutdownHookBase.stop()} delegates to {@code LifeCycle.stop()}
     * on the underlying {@link Context} exactly once.
     */
    @Test
    public void testStop() {
        // Arrange: create a mock Context that also implements LifeCycle
        Context mockContext = Mockito.mock(
                Context.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        // concrete subclass that exposes the protected stop() and implements run()
        class TestHook extends ShutdownHookBase {
            TestHook(Context ctx) {
                setContext(ctx);
            }

            // expose the protected stop() for testing
            void invokeStop() {
                super.stop();
            }

            // required by ShutdownHookBase (implements Runnable)
            @Override
            public void run() {
                // no‑op for this test
            }
        }

        TestHook hook = new TestHook(mockContext);

        // Act: call the exposed stop method
        hook.invokeStop();

        // Assert: the LifeCycle.stop() method must have been called exactly once
        Mockito.verify((LifeCycle) mockContext, Mockito.times(1)).stop();
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
