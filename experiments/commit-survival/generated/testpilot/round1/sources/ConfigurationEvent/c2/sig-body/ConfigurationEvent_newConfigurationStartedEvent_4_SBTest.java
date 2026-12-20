package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationStartedEvent_4_SBTest {

    @Test
    public void testNewConfigurationStartedEvent() {
        // Arrange: create a dummy data object
        Object dummyData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(dummyData);

        // Assert: verify the returned event is not null
        assertNotNull("The event should not be null", event);
        // Verify the event type is CONFIGURATION_STARTED
        assertEquals("Event type should be CONFIGURATION_STARTED",
                ConfigurationEvent.EventType.CONFIGURATION_STARTED,
                event.getEventType());
        // Verify the data stored in the event is the same instance we passed
        assertSame("Event data should be the same object passed to the factory method",
                dummyData,
                event.getData());
    }
}
