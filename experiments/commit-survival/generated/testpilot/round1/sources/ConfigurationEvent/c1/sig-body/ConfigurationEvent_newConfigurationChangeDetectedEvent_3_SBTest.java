package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectedEvent_3_SBTest {

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        // Arrange: create a distinct data object to be passed to the factory method
        Object data = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTED
        assertEquals("Event type should be CHANGE_DETECTED",
                ConfigurationEvent.EventType.CHANGE_DETECTED,
                event.getEventType());

        // Assert: the data stored in the event must be the same instance we supplied
        assertSame("Event data should be the same object passed to the factory",
                data,
                event.getData());
    }
}
