package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newPartialConfigurationEndedSuccessfullyEvent_5_SBTest {

    @Test
    public void testNewPartialConfigurationEndedSuccessfullyEvent() {
        // Arrange: create a sample payload
        String payload = "sample-data";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(payload);

        // Assert: the returned object is not null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY
        assertEquals("Event type should be PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY",
                EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY,
                event.getEventType());

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame("Event data should be the same object that was supplied",
                payload,
                event.getData());

        // Additional sanity check: passing null should still produce a valid event with null data
        ConfigurationEvent nullEvent = ConfigurationEvent.newPartialConfigurationEndedSuccessfullyEvent(null);
        assertNotNull("Event created with null data should not be null", nullEvent);
        assertEquals("Event type should still be PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY for null data",
                EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY,
                nullEvent.getEventType());
        assertNull("Event data should be null when null is supplied", nullEvent.getData());
    }
}
