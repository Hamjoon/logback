package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 */
public class ShutdownHookBase_stop_1_STest {

    /**
     * Concrete subclass that exposes the protected {@code stop()} method for testing.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        @Override
        public void run() {
            // No‑op implementation – the test does not need actual run logic.
        }

        void invokeStop() {
            super.stop();
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange: create a mock Context that also implements LifeCycle and a hook instance
        Context mockContext = mock(Context.class,
                withSettings().extraInterfaces(LifeCycle.class));
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(mockContext);

        // Force the internal running flag to true so that stop() will act.
        Field runningField = ShutdownHookBase.class.getDeclaredField("isRunning");
        runningField.setAccessible(true);
        runningField.setBoolean(hook, true);

        // Act: invoke the protected stop() method via the public wrapper
        hook.invokeStop();

        // Assert: the LifeCycle's stop() method must have been called exactly once
        verify((LifeCycle) mockContext, times(1)).stop();

        // Also assert that the internal running flag has been cleared
        assertFalse("Hook should no longer be marked as running after stop()",
                runningField.getBoolean(hook));
    }
}
