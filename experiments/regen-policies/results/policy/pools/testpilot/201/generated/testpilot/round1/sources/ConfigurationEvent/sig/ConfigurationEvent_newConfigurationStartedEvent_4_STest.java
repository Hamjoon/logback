package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationStartedEvent_4_STest {

    @Test
    public void testNewConfigurationStartedEvent() {
        // Arrange: create a distinct data object to pass to the factory method
        Object data = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);

        // Assert: the returned event must be non‑null
        assertNotNull("The event should not be null", event);

        // Assert: the type must be CONFIGURATION_STARTED
        assertEquals("Event type should be CONFIGURATION_STARTED",
                ConfigurationEvent.Type.CONFIGURATION_STARTED,
                event.getType());

        // Assert: the data stored in the event must be the same instance we passed
        assertSame("Event data should be the same object that was supplied", data, event.getData());

        // Assert: the timestamp should be a positive value (greater than zero)
        assertTrue("Timestamp should be a positive number", event.getTimestamp() > 0L);
    }
}
