package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_SBTest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a sample data object
        Object sampleData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(sampleData);

        // Assert: the event should not be null
        assertNotNull("The returned ConfigurationEvent must not be null", event);
        // Assert: the event type must be CHANGE_DETECTOR_REGISTERED
        assertEquals("Event type should be CHANGE_DETECTOR_REGISTERED",
                ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED,
                event.getEventType());
        // Assert: the data stored in the event must be the same object that was passed in
        assertSame("Event data should be the same instance that was supplied",
                sampleData,
                event.getData());
    }
}
