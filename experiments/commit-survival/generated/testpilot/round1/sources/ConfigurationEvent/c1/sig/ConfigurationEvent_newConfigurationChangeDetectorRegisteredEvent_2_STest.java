package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectorRegisteredEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_STest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() throws Exception {
        // Arrange: create a distinct data object
        Object expectedData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(expectedData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the data stored in the event must be the same object we passed
        // The field name in Logback's source is "data"
        Field dataField = ConfigurationEvent.class.getDeclaredField("data");
        dataField.setAccessible(true);
        Object actualData = dataField.get(event);
        assertSame("The event data should be the same instance that was supplied", expectedData, actualData);

        // Assert: the type stored in the event must be CONFIGURATION_CHANGE_DETECTOR_REGISTERED
        // The field name in Logback's source is "type"
        Field typeField = ConfigurationEvent.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Object actualType = typeField.get(event);

        // The enum type is ConfigurationEvent.Type
        Class<?> typeEnumClass = Class.forName("ch.qos.logback.core.spi.ConfigurationEvent$Type");
        Object expectedEnumConstant = Enum.valueOf((Class<Enum>) typeEnumClass,
                "CONFIGURATION_CHANGE_DETECTOR_REGISTERED");

        assertEquals("The event type should be CONFIGURATION_CHANGE_DETECTOR_REGISTERED",
                expectedEnumConstant, actualType);
    }
}
