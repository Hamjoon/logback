package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_STest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a dummy payload object
        Object dummyData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(dummyData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CONFIGURATION_CHANGE_DETECTOR_REGISTERED
        assertEquals("Event type should be CONFIGURATION_CHANGE_DETECTOR_REGISTERED",
                ConfigurationEvent.Type.CONFIGURATION_CHANGE_DETECTOR_REGISTERED,
                event.getType());

        // Assert: the data stored in the event must be the same object we passed in
        assertSame("Event data should be the same object that was supplied",
                dummyData,
                event.getData());
    }
}
