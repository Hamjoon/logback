package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_addConfigurationEventListener_29_STest {

    @Test
    public void testAddConfigurationEventListener() {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);

        // Act: add the listener and fire a configuration event
        context.addConfigurationEventListener(listener);

        // Build a proper ConfigurationEvent (the constructor expects EventType and origin)
        ConfigurationEvent event = new ConfigurationEvent(EventType.PROPERTY_CHANGE, context);
        // Set the property details – these setters exist in the Logback API
        event.setPropertyName("sampleProperty");
        event.setPropertyValue("sampleValue");

        // Fire the event so the listener gets notified
        context.fireConfigurationEvent(event);

        // Assert: the listener should have received exactly one event with the same instance
        verify(listener, times(1)).onConfigurationEvent(event);
    }
}
