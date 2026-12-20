package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ContextBase#stop()}.
 */
public class ContextBase_stop_13_STest {

    @Test
    public void testStop() {
        // Arrange: create a context, a mock LifeCycle component and a mock listener
        ContextBase context = new ContextBase();

        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);
        ConfigurationEventListener mockListener = Mockito.mock(ConfigurationEventListener.class);

        // Register the component and the listener with the context
        context.addLifeCycle(mockComponent);
        context.addListener(mockListener);

        // Start the context so that stop() performs its work
        context.start();
        assertTrue("Context should be started before stop()", context.isStarted());

        // Act: stop the context
        context.stop();

        // Assert: the context is no longer started
        assertFalse("Context should be stopped after stop()", context.isStarted());

        // The registered LifeCycle component must have been stopped exactly once
        Mockito.verify(mockComponent, Mockito.times(1)).stop();

        // The listener must have received a ConfigurationEvent of type STOP
        ArgumentCaptor<ConfigurationEvent> eventCaptor = ArgumentCaptor.forClass(ConfigurationEvent.class);
        Mockito.verify(mockListener, Mockito.times(1)).onConfigurationEvent(eventCaptor.capture());

        ConfigurationEvent capturedEvent = eventCaptor.getValue();
        assertEquals("Listener should receive a STOP event",
                ConfigurationEvent.Type.STOP, capturedEvent.getType());
        assertSame("Event context should be the stopped context",
                context, capturedEvent.getContext());
    }
}
