package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_removeConfigurationEventListener_30_SBTest {

    @Test
    public void testRemoveConfigurationEventListener() {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);

        // Add the listener so that it will receive events
        context.addConfigurationEventListener(listener);

        // Act 1: fire an event and verify the listener receives it
        ConfigurationEvent firstEvent = new ConfigurationEvent(context, ConfigurationEvent.Type.START);
        context.fireConfigurationEvent(firstEvent);
        verify(listener, times(1)).onConfigurationEvent(firstEvent);

        // Remove the listener
        context.removeConfigurationEventListener(listener);

        // Act 2: fire another event – the removed listener must not be invoked
        ConfigurationEvent secondEvent = new ConfigurationEvent(context, ConfigurationEvent.Type.STOP);
        context.fireConfigurationEvent(secondEvent);

        // Assert: the listener was still called only once (the first event)
        verifyNoMoreInteractions(listener);
    }
}
