package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_7_SBTest {

    @Test
    public void testGetEventType() {
        // Arrange: create a dummy origin and pick any available event type
        Object dummyOrigin = new Object();
        EventType expected = EventType.values()[0]; // use the first enum constant

        // Act: construct the ConfigurationEvent with the correct argument order
        ConfigurationEvent event = new ConfigurationEvent(expected, dummyOrigin);
        EventType actual = event.getEventType();

        // Assert: the returned event type must be exactly the one supplied to the constructor
        assertSame("The event type returned by getEventType() should match the one set in the constructor",
                expected, actual);
    }
}
