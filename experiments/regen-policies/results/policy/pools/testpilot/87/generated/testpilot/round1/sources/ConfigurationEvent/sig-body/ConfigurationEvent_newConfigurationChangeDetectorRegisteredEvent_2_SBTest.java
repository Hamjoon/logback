package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_SBTest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a sample data object
        Object sampleData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(sampleData);

        // Assert: the returned event should not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTOR_REGISTERED
        assertEquals("Event type should be CHANGE_DETECTOR_REGISTERED",
                EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType());

        // Assert: the data stored in the event must be the same instance that was passed in
        assertSame("Event data should be the same object that was supplied", sampleData, event.getData());
    }
}
