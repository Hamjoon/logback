package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_6_STest {

    @Test
    public void testGetEventType() {
        // Create a ConfigurationEvent with a known EventType
        ConfigurationEvent.EventType expectedType = ConfigurationEvent.EventType.START;
        ConfigurationEvent event = new ConfigurationEvent(expectedType, "testOrigin");

        // Verify that getEventType returns the same enum instance that was supplied to the constructor
        ConfigurationEvent.EventType actualType = event.getEventType();
        assertEquals("The event type returned by getEventType() should match the one set in the constructor",
                     expectedType, actualType);

        // Additional sanity check: ensure different enum values are distinguished correctly
        ConfigurationEvent anotherEvent = new ConfigurationEvent(ConfigurationEvent.EventType.END, "testOrigin");
        assertNotEquals("Different event types should not be considered equal",
                        event.getEventType(), anotherEvent.getEventType());
    }
}
