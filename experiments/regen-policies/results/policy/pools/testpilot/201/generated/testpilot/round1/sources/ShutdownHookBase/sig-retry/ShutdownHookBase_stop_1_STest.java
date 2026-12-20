package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 * The test creates a concrete anonymous subclass, injects a mocked {@link Context}
 * (which also implements {@link LifeCycle}), invokes {@code stop()}, and verifies that
 * the context's {@code stop()} method is called exactly once, even if {@code stop()}
 * is invoked multiple times.
 */
public class ShutdownHookBase_stop_1_STest {

    @Test
    public void testStop() {
        // Arrange: create a mock Context that also implements LifeCycle
        Context mockContext = Mockito.mock(
                Context.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        // Create a concrete anonymous subclass of the abstract ShutdownHookBase
        ShutdownHookBase hook = new ShutdownHookBase() {
            @Override
            public void run() {
                // No‑op implementation for the abstract run method
            }
        };
        hook.setContext(mockContext);

        // Act: call stop() the first time
        hook.stop();

        // Assert: verify that the LifeCycle#stop() method was invoked exactly once
        Mockito.verify((LifeCycle) mockContext, Mockito.times(1)).stop();

        // Act: call stop() a second time (should be idempotent)
        hook.stop();

        // Assert: verify that the LifeCycle#stop() method was still invoked only once
        Mockito.verify((LifeCycle) mockContext, Mockito.times(1)).stop();
    }
}
