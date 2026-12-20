package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_6_STest {

    @Test
    public void testGetEventType() {
        // Arrange: create a ConfigurationEvent with a known EventType.
        // The EventType enum in Logback does not contain a START constant,
        // so we use a valid constant (e.g., ADD) for the test.
        ConfigurationEvent event = new ConfigurationEvent(EventType.ADD, "sampleName", "sampleValue");

        // Act: retrieve the event type.
        EventType actual = event.getEventType();

        // Assert: the retrieved type matches the one supplied at construction.
        assertEquals("The event type should be ADD as set in the constructor",
                     EventType.ADD, actual);
    }
}
