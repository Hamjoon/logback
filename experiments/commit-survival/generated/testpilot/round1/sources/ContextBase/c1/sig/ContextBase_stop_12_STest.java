package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#stop()}.
 */
public class ContextBase_stop_12_STest {

    @Test
    public void testStop() {
        // Create a fresh context and start it so that it is in the "started" state.
        ContextBase context = new ContextBase();
        context.start();
        assertTrue("Context should be started after start()", context.isStarted());

        // Create a mock LifeCycle component and register it with the context.
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);
        // The component itself does not need to be started; the context will invoke stop() on it.
        context.addLifeCycle(mockComponent);

        // Invoke stop() on the context.
        context.stop();

        // After stop the context must report that it is no longer started.
        assertFalse("Context should not be started after stop()", context.isStarted());

        // Verify that the component's stop() method was called exactly once.
        Mockito.verify(mockComponent, Mockito.times(1)).stop();

        // Calling stop() a second time must be a no‑op (the component should not be stopped again).
        context.stop();
        Mockito.verify(mockComponent, Mockito.times(1)).stop(); // still only one invocation
    }
}
