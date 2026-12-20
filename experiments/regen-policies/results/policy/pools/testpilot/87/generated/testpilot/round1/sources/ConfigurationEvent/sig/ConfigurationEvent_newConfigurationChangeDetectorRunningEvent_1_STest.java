// Use this package and copy the imports your test needs.
package ch.qos.logback.core.spi;

// ch.qos.logback.core.spi.ConfigurationEvent
// static public ConfigurationEvent newConfigurationChangeDetectorRunningEvent(Object data)
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_STest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() throws Exception {
        // Arrange – a simple payload that will be stored inside the event
        String payload = "testData";

        // Act – create the event using the static factory method under test
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        // Assert – the event must not be null
        assertNotNull(event);

        // --------------------------------------------------------------------
        // Verify the event type is CONFIGURATION_CHANGE_DETECTOR_RUNNING.
        // The class may expose a getter (getType) or keep the field private.
        // We handle both possibilities via reflection.
        // --------------------------------------------------------------------
        Object type;
        try {
            // Preferred: public getter
            java.lang.reflect.Method getType = ConfigurationEvent.class.getMethod("getType");
            type = getType.invoke(event);
        } catch (NoSuchMethodException e) {
            // Fallback: private field named "type"
            java.lang.reflect.Field typeField = ConfigurationEvent.class.getDeclaredField("type");
            typeField.setAccessible(true);
            type = typeField.get(event);
        }
        // The enum constant's name should be exactly this string.
        assertEquals("CONFIGURATION_CHANGE_DETECTOR_RUNNING", type.toString());

        // --------------------------------------------------------------------
        // Verify the stored data is the same instance we passed in.
        // Again we try a getter first, then fall back to the private field.
        // --------------------------------------------------------------------
        Object data;
        try {
            java.lang.reflect.Method getData = ConfigurationEvent.class.getMethod("getData");
            data = getData.invoke(event);
        } catch (NoSuchMethodException e) {
            java.lang.reflect.Field dataField = ConfigurationEvent.class.getDeclaredField("data");
            dataField.setAccessible(true);
            data = dataField.get(event);
        }
        assertSame(payload, data);
    }
}
