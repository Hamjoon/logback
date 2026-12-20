package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Type;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_STest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a dummy detector object
        Object dummyDetector = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent
                .newConfigurationChangeDetectorRegisteredEvent(dummyDetector);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event must carry the same data object that was supplied
        assertEquals("The event data should be the supplied detector object",
                dummyDetector, event.getData());

        // Assert: the event type must be CONFIGURATION_CHANGE_DETECTOR_REGISTERED
        assertEquals("The event type should indicate a detector registration",
                Type.CONFIGURATION_CHANGE_DETECTOR_REGISTERED, event.getType());
    }
}
