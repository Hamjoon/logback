package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationStartedEvent_4_STest {

    @Test
    public void testNewConfigurationStartedEvent() {
        // Arrange: create a sample payload object
        String payload = "sample-data";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(payload);

        // Assert: the returned event must be non‑null
        assertNotNull("The event should not be null", event);

        // Assert: the type must be CONFIGURATION_STARTED
        assertEquals("The event type should be CONFIGURATION_STARTED",
                ConfigurationEvent.Type.CONFIGURATION_STARTED,
                event.getType());

        // Assert: the data stored in the event must be the same object we passed in
        assertSame("The event data should be the same instance as the supplied payload",
                payload,
                event.getData());
    }
}
