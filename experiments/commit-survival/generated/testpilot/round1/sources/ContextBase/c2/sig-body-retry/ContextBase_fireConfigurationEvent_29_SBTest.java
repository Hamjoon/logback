package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_fireConfigurationEvent_29_SBTest {

    @Test
    public void testFireConfigurationEvent() {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener mockListener = mock(ConfigurationEventListener.class);
        context.addConfigurationListener(mockListener);

        // Create a simple configuration event (the constructor now expects an EventType and a payload)
        ConfigurationEvent event = new ConfigurationEvent(
                ConfigurationEvent.EventType.ADD,   // a generic event type – any valid enum constant works
                "testProperty"                     // payload – here we simply pass the property name
        );

        // Act: fire the event
        context.fireConfigurationEvent(event);

        // Assert: the listener should have been invoked exactly once with the same event
        verify(mockListener, times(1)).onConfigurationEvent(event);
        // No other interactions should have happened
        verifyNoMoreInteractions(mockListener);
    }
}
