package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_6_SBTest {

    @Test
    public void testGetEventType() {
        // Arrange: create a ConfigurationEvent with a known EventType
        ConfigurationEvent.EventType expected = ConfigurationEvent.EventType.ADD;
        ConfigurationEvent event = new ConfigurationEvent(expected, "sampleKey", "sampleValue");

        // Act: retrieve the event type
        ConfigurationEvent.EventType actual = event.getEventType();

        // Assert: the retrieved type matches the one supplied at construction
        assertEquals("The event type returned by getEventType() should match the constructor argument",
                     expected, actual);
    }
}
