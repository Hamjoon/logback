package ch.qos.logback.core.spi;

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
        // Since the nested enum Type may not be visible, use reflection to inspect the private field.
        try {
            java.lang.reflect.Field typeField = ConfigurationEvent.class.getDeclaredField("type");
            typeField.setAccessible(true);
            Object typeValue = typeField.get(event);
            assertNotNull("The event type field should not be null", typeValue);
            // The enum's name should match the expected constant name.
            assertEquals("CONFIGURATION_CHANGE_DETECTOR_REGISTERED",
                    typeValue.toString());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify event type via reflection: " + e);
        }
    }
}
