package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_SBTest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a distinct data object to pass to the factory method
        String testData = "test-data";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(testData);

        // Assert: the returned event should not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTOR_REGISTERED
        assertEquals("Event type should be CHANGE_DETECTOR_REGISTERED",
                EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType());

        // Assert: the data stored in the event must be the same object we passed in
        assertSame("Event data should be the same instance as the input", testData, event.getData());
    }
}
