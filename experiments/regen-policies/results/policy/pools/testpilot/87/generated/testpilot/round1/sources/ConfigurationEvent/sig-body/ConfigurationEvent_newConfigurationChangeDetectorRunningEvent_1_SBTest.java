package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_SBTest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        // Arrange: create a sample data object
        String sampleData = "sample-data";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(sampleData);

        // Assert: the returned event is not null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTOR_RUNNING
        assertEquals("Event type should be CHANGE_DETECTOR_RUNNING",
                EventType.CHANGE_DETECTOR_RUNNING, event.getEventType());

        // Assert: the data stored in the event must be the same object we passed
        assertSame("Event data should be the same instance as the input", sampleData, event.getData());
    }
}
