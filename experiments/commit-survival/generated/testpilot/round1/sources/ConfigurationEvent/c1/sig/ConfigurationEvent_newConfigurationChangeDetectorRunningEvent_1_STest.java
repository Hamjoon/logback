package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectorRunningEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_STest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() throws Exception {
        // Arrange – a simple payload object
        String payload = "test-payload";

        // Act – create the event using the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        // Assert – the event must not be null
        assertNotNull("The returned ConfigurationEvent must not be null", event);

        // Assert – the stored data must be exactly the payload we passed
        Method getDataMethod = ConfigurationEvent.class.getMethod("getData");
        Object actualData = getDataMethod.invoke(event);
        assertSame("The event data should be the same instance that was supplied", payload, actualData);

        // Assert – the event type must be the enum constant CHANGE_DETECTOR_RUNNING
        Method getTypeMethod = ConfigurationEvent.class.getMethod("getType");
        Object actualType = getTypeMethod.invoke(event);

        // Load the inner enum type (ConfigurationEvent.Type)
        Class<?> typeEnumClass = Class.forName("ch.qos.logback.core.spi.ConfigurationEvent$Type");
        // Resolve the expected enum constant by name
        Object expectedType = Enum.valueOf((Class<Enum>) typeEnumClass, "CHANGE_DETECTOR_RUNNING");

        assertEquals("The event type should be CHANGE_DETECTOR_RUNNING",
                expectedType, actualType);
    }
}
