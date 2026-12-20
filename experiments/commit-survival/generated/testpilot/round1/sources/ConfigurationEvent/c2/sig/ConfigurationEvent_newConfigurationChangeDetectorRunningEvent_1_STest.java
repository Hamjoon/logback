package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_STest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        // Arrange: create a dummy payload object
        Object payload = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        // Assert: the returned event must be non‑null
        assertNotNull("The event should not be null", event);

        // Assert: the data stored in the event must be the same object we passed
        assertSame("The event data should be the same object supplied to the factory method",
                payload, event.getData());

        // Assert: the event type must be CONFIGURATION_CHANGE_DETECTOR_RUNNING
        assertEquals("The event type should indicate a running change detector",
                EventType.CONFIGURATION_CHANGE_DETECTOR_RUNNING, event.getType());
    }
}
