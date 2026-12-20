package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextListener;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Test for {@link ContextBase#stop()}.
 *
 * This version uses the public API that is available in the current Logback
 * version: {@code ContextBase} allows registration of {@link ContextListener}
 * instances via {@code addListener}.  When the context is stopped it notifies
 * each registered listener by invoking {@code onStop(Context)}.
 */
public class ContextBase_stop_13_STest {

    @Test
    public void testStop() {
        // Arrange: create a context and a mock listener
        ContextBase context = new ContextBase();

        ContextListener mockListener = Mockito.mock(ContextListener.class);

        // Register the listener with the context
        context.addListener(mockListener);

        // Start the context so that stop() performs its work
        context.start();
        assertTrue("Context should be started before stop()", context.isStarted());

        // Act: stop the context
        context.stop();

        // Assert: the context is no longer started
        assertFalse("Context should be stopped after stop()", context.isStarted());

        // The listener must have been notified of the stop event exactly once
        Mockito.verify(mockListener, Mockito.times(1)).onStop(context);
    }
}
