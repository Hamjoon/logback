package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectedEvent_3_STest {

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        // Arrange: create a distinct payload object
        Object payload = new Object();

        // Act: invoke the factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);

        // Assert: the event must not be null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // Assert: the internal 'type' field must be CHANGE_DETECTED
        Object typeField = getField(event, "type");
        Object expectedType = enumConstant("CHANGE_DETECTED");
        assertEquals("The event type should be CHANGE_DETECTED", expectedType, typeField);

        // Assert: the internal 'data' field must be the same object we passed in
        assertSame("The event data should be the payload object supplied",
                payload,
                getField(event, "data"));
    }

    /**
     * Helper that uses reflection to read a private field value.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field to read
     * @return the field value
     */
    private static Object getField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to access field '" + fieldName + "' on " + target.getClass(), e);
        }
    }

    /**
     * Returns the enum constant of {@code ConfigurationEvent.Type} with the given name.
     *
     * @param constantName the name of the enum constant (e.g. "CHANGE_DETECTED")
     * @return the enum constant object
     */
    private static Object enumConstant(String constantName) {
        try {
            // The enum is a static inner class named ConfigurationEvent$Type
            Class<?> enumClass = Class.forName(
                    "ch.qos.logback.core.spi.ConfigurationEvent$Type");
            @SuppressWarnings("unchecked")
            Class<? extends Enum<?>> enumType = (Class<? extends Enum<?>>) enumClass;
            return Enum.valueOf(enumType, constantName);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("ConfigurationEvent.Type enum class not found", e);
        }
    }
}
