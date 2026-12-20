package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationStartedEvent_4_SBTest {

    @Test
    public void testNewConfigurationStartedEvent() {
        // Arrange: create a distinct data object to be passed to the factory method
        Object data = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);
        // Assert: the event type must be CONFIGURATION_STARTED
        assertEquals("Event type should be CONFIGURATION_STARTED",
                ConfigurationEvent.EventType.CONFIGURATION_STARTED,
                event.getEventType());
        // Assert: the data stored in the event must be the same instance that was supplied
        assertSame("Event data should be the same object passed to the factory method", data, event.getData());
    }
}
