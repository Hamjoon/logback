package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Fixed test for {@link ConfigurationEvent#toString()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>The {@code EventType.START} constant does not exist in the current Logback version.</li>
 *   <li>The {@code ConfigurationEvent(EventType, Object)} constructor is private.</li>
 * </ul>
 *
 * This version uses reflection to obtain a valid {@code EventType} value and to invoke the
 * private constructor, then verifies that {@code toString()} follows the contract.
 */
public class ConfigurationEvent_toString_8_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: obtain the EventType enum class and pick its first constant
        Class<?> eventTypeClass = Class.forName(
                "ch.qos.logback.core.spi.ConfigurationEvent$EventType");
        Object[] enumConstants = eventTypeClass.getEnumConstants();
        assertTrue("EventType enum should have at least one constant", enumConstants.length > 0);
        Object type = enumConstants[0]; // use the first enum constant (e.g., START)

        String data = "sampleData";

        // Use reflection to access the private constructor
        Constructor<ConfigurationEvent> ctor = ConfigurationEvent.class
                .getDeclaredConstructor(eventTypeClass, Object.class);
        ctor.setAccessible(true);
        ConfigurationEvent event = ctor.newInstance(type, data);

        // Act: obtain the string representation
        String actual = event.toString();

        // Assert: the format must match the implementation contract
        String expected = "ConfigurationEvent{eventType=" + type + ", data=" + data + '}';
        assertEquals(expected, actual);
    }
}
