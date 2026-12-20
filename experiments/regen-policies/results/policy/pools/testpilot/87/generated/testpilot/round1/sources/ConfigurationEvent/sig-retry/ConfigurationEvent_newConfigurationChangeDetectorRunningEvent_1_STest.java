// Use this package and copy the imports your test needs.
package ch.qos.logback.core.spi;

// ch.qos.logback.core.spi.ConfigurationEvent
// static public ConfigurationEvent newConfigurationChangeDetectorRunningEvent(Object data)
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_STest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a simple payload that will be stored inside the event
        // --------------------------------------------------------------------
        String payload = "testData";

        // --------------------------------------------------------------------
        // Act – create the event using the static factory method under test
        // --------------------------------------------------------------------
        ConfigurationEvent event = ConfigurationEvent
                .newConfigurationChangeDetectorRunningEvent(payload);

        // --------------------------------------------------------------------
        // Assert – the event must not be null
        // --------------------------------------------------------------------
        assertNotNull(event);

        // --------------------------------------------------------------------
        // Verify the event type is CONFIGURATION_CHANGE_DETECTOR_RUNNING.
        // The class may expose a getter (getType) or keep the field private.
        // We handle both possibilities via reflection and also tolerate a
        // different getter name or field name.
        // --------------------------------------------------------------------
        Object type = null;

        // 1) try a public getter named getType()
        try {
            java.lang.reflect.Method getType = ConfigurationEvent.class.getMethod("getType");
            type = getType.invoke(event);
        } catch (NoSuchMethodException ignored) {
            // ignore – we will try other strategies
        }

        // 2) try any no‑arg method that returns an enum (the enum is defined
        //    inside ConfigurationEvent, so its return type will be an enum)
        if (type == null) {
            for (java.lang.reflect.Method m : ConfigurationEvent.class.getMethods()) {
                if (m.getParameterCount() == 0 && m.getReturnType().isEnum()) {
                    type = m.invoke(event);
                    break;
                }
            }
        }

        // 3) fall back to a field of enum type (commonly named "type")
        if (type == null) {
            for (java.lang.reflect.Field f : ConfigurationEvent.class.getDeclaredFields()) {
                if (f.getType().isEnum()) {
                    f.setAccessible(true);
                    type = f.get(event);
                    break;
                }
            }
        }

        assertNotNull("Unable to obtain the event type via reflection", type);
        assertEquals("CONFIGURATION_CHANGE_DETECTOR_RUNNING", type.toString());

        // --------------------------------------------------------------------
        // Verify the stored data is the same instance we passed in.
        // Again we try a getter first, then fall back to the private field.
        // --------------------------------------------------------------------
        Object data = null;

        // 1) try a public getter named getData()
        try {
            java.lang.reflect.Method getData = ConfigurationEvent.class.getMethod("getData");
            data = getData.invoke(event);
        } catch (NoSuchMethodException ignored) {
            // ignore – we will try other strategies
        }

        // 2) fall back to a field named "data"
        if (data == null) {
            try {
                java.lang.reflect.Field dataField = ConfigurationEvent.class.getDeclaredField("data");
                dataField.setAccessible(true);
                data = dataField.get(event);
            } catch (NoSuchFieldException ignored) {
                // ignore – we will try a generic field search
            }
        }

        // 3) generic field search for a non‑enum field (the payload)
        if (data == null) {
            for (java.lang.reflect.Field f : ConfigurationEvent.class.getDeclaredFields()) {
                if (!f.getType().isEnum()) {
                    f.setAccessible(true);
                    data = f.get(event);
                    break;
                }
            }
        }

        assertNotNull("Unable to obtain the event data via reflection", data);
        assertSame("The stored data should be the same instance that was passed in",
                payload, data);
    }
}
