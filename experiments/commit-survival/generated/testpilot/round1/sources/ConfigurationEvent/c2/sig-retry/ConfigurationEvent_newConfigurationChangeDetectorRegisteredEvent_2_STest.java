package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectorRegisteredEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_STest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a dummy data object (could be a mock or a simple value)
        Object dummyData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(dummyData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the type of the event must be CONFIGURATION_CHANGE_DETECTOR_REGISTERED
        // The 'type' field is package‑private, so we can access it directly from this test
        assertEquals("Event type should be CONFIGURATION_CHANGE_DETECTOR_REGISTERED",
                ConfigurationEvent.Type.CONFIGURATION_CHANGE_DETECTOR_REGISTERED,
                event.type);

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame("Event data should be the same object that was supplied", dummyData, event.getData());
    }
}
