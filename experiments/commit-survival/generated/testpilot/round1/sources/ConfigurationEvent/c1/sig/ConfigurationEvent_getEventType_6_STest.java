package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_6_STest {

    @Test
    public void testGetEventType() {
        // Arrange: create a ConfigurationEvent with a known EventType
        ConfigurationEvent event = new ConfigurationEvent(EventType.START, "sampleName", "sampleValue");

        // Act: retrieve the event type
        EventType actual = event.getEventType();

        // Assert: the retrieved type matches the one supplied at construction
        assertEquals("The event type should be START as set in the constructor", EventType.START, actual);
    }
}
