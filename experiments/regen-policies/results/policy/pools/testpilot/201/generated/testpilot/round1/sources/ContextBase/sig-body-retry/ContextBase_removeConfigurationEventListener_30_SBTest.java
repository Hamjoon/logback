package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#removeConfigurationEventListener(ConfigurationEventListener)}.
 */
public class ContextBase_removeConfigurationEventListener_30_SBTest {

    @Test
    public void testRemoveConfigurationEventListener() {
        // Arrange: create a context and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);

        // Add the listener so it will receive events
        context.addConfigurationEventListener(listener);

        // Act 1: fire an event and verify the listener receives it
        ConfigurationEvent firstEvent = new ConfigurationEvent(ConfigurationEvent.EventType.START, context);
        context.fireConfigurationEvent(firstEvent);
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(firstEvent);

        // Act: remove the listener
        context.removeConfigurationEventListener(listener);

        // Act 2: fire another event – the removed listener must not be invoked
        ConfigurationEvent secondEvent = new ConfigurationEvent(ConfigurationEvent.EventType.START, context);
        context.fireConfigurationEvent(secondEvent);

        // Verify that no additional interactions occurred after removal
        Mockito.verifyNoMoreInteractions(listener);
    }
}
