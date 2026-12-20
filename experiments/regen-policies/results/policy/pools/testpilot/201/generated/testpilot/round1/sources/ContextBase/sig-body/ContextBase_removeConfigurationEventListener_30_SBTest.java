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

        // Act & Assert 1: fire an event and verify the listener receives it
        ConfigurationEvent firstEvent = new ConfigurationEvent(context, "first", null);
        context.fireConfigurationEvent(firstEvent);
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(firstEvent);

        // Act: remove the listener
        context.removeConfigurationEventListener(listener);

        // Act & Assert 2: fire another event and verify the removed listener does NOT receive it
        ConfigurationEvent secondEvent = new ConfigurationEvent(context, "second", null);
        context.fireConfigurationEvent(secondEvent);
        // The listener should never be invoked with the second event
        Mockito.verify(listener, Mockito.never()).onConfigurationEvent(secondEvent);
        // Also ensure no additional interactions occurred beyond the first event
        Mockito.verifyNoMoreInteractions(listener);
    }
}
