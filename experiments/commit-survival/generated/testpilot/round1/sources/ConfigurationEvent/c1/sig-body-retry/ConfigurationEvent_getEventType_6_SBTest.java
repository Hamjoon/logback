package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_6_SBTest {

    @Test
    public void testGetEventType() {
        // Arrange: pick a known EventType (use the first enum constant to avoid
        // depending on a specific name that might change)
        ConfigurationEvent.EventType expected = ConfigurationEvent.EventType.values()[0];
        Object sampleValue = "sampleValue";

        // The constructor of ConfigurationEvent expects (EventType, Object)
        ConfigurationEvent event = new ConfigurationEvent(expected, sampleValue);

        // Act: retrieve the event type
        ConfigurationEvent.EventType actual = event.getEventType();

        // Assert: the retrieved type matches the one supplied at construction
        assertEquals(
                "The event type returned by getEventType() should match the constructor argument",
                expected,
                actual);
    }
}
