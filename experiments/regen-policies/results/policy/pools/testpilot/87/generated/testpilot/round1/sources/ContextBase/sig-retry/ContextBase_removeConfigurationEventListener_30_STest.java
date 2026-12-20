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
public class ContextBase_removeConfigurationEventListener_30_STest {

    @Test
    public void testRemoveConfigurationEventListener() {
        // Arrange: create a ContextBase and a mock listener, then register the listener.
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(listener);

        // Act & Assert 1: fire an event and verify the listener receives it.
        ConfigurationEvent firstEvent = new ConfigurationEvent(
                this,
                "property1",
                null,               // new value (not relevant for the test)
                null,               // old value (not relevant for the test)
                ConfigurationEvent.Action.ADD);
        context.fireConfigurationEvent(firstEvent);
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(firstEvent);

        // Act: remove the listener.
        context.removeConfigurationEventListener(listener);

        // Act & Assert 2: fire another event and verify the removed listener is NOT invoked.
        ConfigurationEvent secondEvent = new ConfigurationEvent(
                this,
                "property2",
                null,
                null,
                ConfigurationEvent.Action.ADD);
        context.fireConfigurationEvent(secondEvent);
        // The listener should have no interaction with the second event.
        Mockito.verify(listener, Mockito.never()).onConfigurationEvent(secondEvent);
        // Also ensure no further interactions beyond the first verified call.
        Mockito.verifyNoMoreInteractions(listener);
    }
}
