package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectorRegisteredEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_STest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a distinct data object
        Object expectedData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(expectedData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the data stored in the event must be the same object we passed
        Object actualData = event.getData();
        assertSame("The event data should be the same instance that was supplied",
                expectedData, actualData);

        // Assert: the type stored in the event must be CONFIGURATION_CHANGE_DETECTOR_REGISTERED
        ConfigurationEvent.Type actualType = event.getType();
        assertEquals("The event type should be CONFIGURATION_CHANGE_DETECTOR_REGISTERED",
                ConfigurationEvent.Type.CONFIGURATION_CHANGE_DETECTOR_REGISTERED, actualType);
    }
}
