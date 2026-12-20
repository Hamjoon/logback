package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Test for {@link ConfigurationEvent#newConfigurationChangeDetectedEvent(Object)}.
 *
 * The original test relied on a public {@code Type} enum and a {@code getType()}
 * accessor that are not present in the version of Logback used for this kata.
 * This fixed version uses reflection to inspect the internal {@code type}
 * field and verifies that it corresponds to the expected {@code CHANGE_DETECTED}
 * value without depending on the exact public API.
 */
public class ConfigurationEvent_newConfigurationChangeDetectedEvent_3_STest {

    @Test
    public void testNewConfigurationChangeDetectedEvent() throws Exception {
        // Arrange: create a distinct data object to be passed to the factory method
        String testData = "sample-data";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(testData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the internal 'type' field must be CHANGE_DETECTED
        Object typeField = getPrivateField(event, "type");
        assertNotNull("The internal type field should not be null", typeField);
        // The enum's name should be CHANGE_DETECTED
        assertEquals("Event type should be CHANGE_DETECTED",
                "CHANGE_DETECTED", typeField.toString());

        // Assert: the data stored in the event must be the same instance we supplied
        assertThat("Event data should be the same object passed to the factory",
                event.getData(), sameInstance(testData));
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws NoSuchFieldException if the field does not exist
     * @throws IllegalAccessException if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
