package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_toString_8_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ConfigurationEvent with a known type and data
        ConfigurationEvent.EventType type = ConfigurationEvent.EventType.START;
        String data = "sampleData";
        ConfigurationEvent event = new ConfigurationEvent(type, data);

        // Act: obtain the string representation
        String actual = event.toString();

        // Assert: the format must match the implementation contract
        String expected = "ConfigurationEvent{eventType=" + type + ", data=" + data + '}';
        assertEquals(expected, actual);
    }
}
