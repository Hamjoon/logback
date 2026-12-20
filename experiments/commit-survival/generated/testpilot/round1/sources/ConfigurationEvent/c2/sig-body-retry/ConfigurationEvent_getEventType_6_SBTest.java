package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_6_SBTest {

    @Test
    public void testGetEventType() {
        // Arrange: pick any enum constant (the first one) as a known EventType
        EventType expected = EventType.values()[0];
        // The second constructor argument (data) is not relevant for this test, so we pass null
        ConfigurationEvent event = new ConfigurationEvent(expected, null);

        // Act: retrieve the event type via the getter
        EventType actual = event.getEventType();

        // Assert: the returned type matches the one supplied to the constructor
        assertEquals(
                "The event type returned by getEventType() should match the one set in the constructor",
                expected,
                actual);
    }
}
