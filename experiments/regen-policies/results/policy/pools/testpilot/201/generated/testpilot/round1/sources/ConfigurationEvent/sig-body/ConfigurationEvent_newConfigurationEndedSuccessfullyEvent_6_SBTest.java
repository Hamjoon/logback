package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedSuccessfullyEvent_6_SBTest {

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        // Arrange: create a distinct data object
        String data = "sample-data";

        // Act: invoke the factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(data);

        // Assert: the event is not null
        assertNotNull("The returned ConfigurationEvent should not be null", event);
        // Assert: the event type is CONFIGURATION_ENDED_SUCCESSFULLY
        assertEquals("Event type should be CONFIGURATION_ENDED_SUCCESSFULLY",
                EventType.CONFIGURATION_ENDED_SUCCESSFULLY, event.getEventType());
        // Assert: the data stored in the event is the same instance that was passed in
        assertSame("Event data should be the same object that was supplied", data, event.getData());
    }
}
