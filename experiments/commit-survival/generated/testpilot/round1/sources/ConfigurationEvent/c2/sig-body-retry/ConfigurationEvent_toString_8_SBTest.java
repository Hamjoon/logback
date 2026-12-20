package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_toString_8_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ConfigurationEvent using the public factory method
        String data = "sampleData";
        ConfigurationEvent event = ConfigurationEvent.startEvent(data);

        // Act: obtain the string representation
        String actual = event.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "ConfigurationEvent{eventType=" + event.getEventType()
                + ", data=" + data + '}';
        assertEquals(expected, actual);
    }
}
