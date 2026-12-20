package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_6_STest {

    @Test
    public void testGetEventType() {
        // Create a START event using the public factory method
        ConfigurationEvent startEvent = ConfigurationEvent.start("testOrigin");
        ConfigurationEvent.EventType startType = startEvent.getEventType();

        // The type must not be null
        assertNotNull("START event type should not be null", startType);

        // Create an END event using the public factory method
        ConfigurationEvent endEvent = ConfigurationEvent.end("testOrigin");
        ConfigurationEvent.EventType endType = endEvent.getEventType();

        // The type must not be null
        assertNotNull("END event type should not be null", endType);

        // The two event types must be different
        assertNotEquals("START and END event types should be different",
                startType, endType);

        // Verify that the getter returns the exact enum instance stored in the object
        assertSame("getEventType() should return the same enum instance that was set",
                startType, startEvent.getEventType());
        assertSame("getEventType() should return the same enum instance that was set",
                endType, endEvent.getEventType());
    }
}
