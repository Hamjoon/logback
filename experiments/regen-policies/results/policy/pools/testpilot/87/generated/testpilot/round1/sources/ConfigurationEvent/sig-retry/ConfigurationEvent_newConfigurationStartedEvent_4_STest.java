package ch.qos.logback.core.spi;

import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationStartedEvent_4_STest {

    @Test
    public void testNewConfigurationStartedEvent() throws Exception {
        // Arrange: create a sample payload object
        String payload = "sample-data";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(payload);

        // Assert: the returned event must be non‑null
        assertNotNull("The event should not be null", event);

        // Assert: the data stored in the event must be the same object we passed in
        assertSame("The event data should be the same instance as the supplied payload",
                payload,
                event.getData());

        // -----------------------------------------------------------------
        // The original test tried to use ConfigurationEvent.Type and
        // event.getType(), but those members are not present in the version
        // of Logback used for this kata.  To keep the test meaningful while
        // remaining compatible with any implementation, we retrieve the type
        // reflectively and verify that it indicates a "configuration started"
        // event.
        // -----------------------------------------------------------------

        Object typeValue = null;

        // First try a public getType() method (the most common API)
        try {
            Method getTypeMethod = ConfigurationEvent.class.getMethod("getType");
            typeValue = getTypeMethod.invoke(event);
        } catch (NoSuchMethodException ignored) {
            // If there is no getType() method, fall back to a private field named "type"
            try {
                Field typeField = ConfigurationEvent.class.getDeclaredField("type");
                typeField.setAccessible(true);
                typeValue = typeField.get(event);
            } catch (NoSuchFieldException | IllegalAccessException ex) {
                fail("Unable to obtain the event type via reflection");
            }
        }

        assertNotNull("The event type should not be null", typeValue);
        String typeString = typeValue.toString();

        // The exact type representation may vary (enum, int constant, String, etc.).
        // We only require that it mentions CONFIGURATION_STARTED in some form.
        assertTrue("The event type should indicate CONFIGURATION_STARTED, but was: " + typeString,
                typeString.toUpperCase().contains("CONFIGURATION_STARTED"));
    }
}
