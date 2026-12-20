package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_toString_8_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ConfigurationEvent with known values
        EventType eventType = EventType.START;
        String data = "sampleData";
        ConfigurationEvent event = new ConfigurationEvent(eventType, data);

        // Act: obtain the string representation
        String actual = event.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "ConfigurationEvent{eventType=" + eventType + ", data=" + data + '}';
        assertEquals(expected, actual);
    }
}
