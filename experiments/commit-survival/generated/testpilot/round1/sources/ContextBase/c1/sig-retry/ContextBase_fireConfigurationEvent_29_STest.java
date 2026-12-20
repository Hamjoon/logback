package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#fireConfigurationEvent(ConfigurationEvent)}.
 */
public class ContextBase_fireConfigurationEvent_29_STest {

    @Test
    public void testFireConfigurationEvent() {
        // Arrange: create a ContextBase and register a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener mockListener = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(mockListener);

        // Create a sample configuration event – the constructor expects an EventType and the origin object
        ConfigurationEvent event = new ConfigurationEvent(EventType.ADD, context);

        // Act: fire the event
        context.fireConfigurationEvent(event);

        // Assert: the listener should have received exactly one call with the same event
        Mockito.verify(mockListener, Mockito.times(1)).onConfigurationEvent(event);
    }
}
