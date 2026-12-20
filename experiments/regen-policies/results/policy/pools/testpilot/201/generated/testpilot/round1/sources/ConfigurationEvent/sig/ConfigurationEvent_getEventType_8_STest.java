package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_8_STest {

    @Test
    public void testGetEventType() {
        // Test with START event type
        ConfigurationEvent startEvent = new ConfigurationEvent(
                ConfigurationEvent.EventType.START, "testKey", "testValue");
        assertEquals("Event type should be START",
                ConfigurationEvent.EventType.START, startEvent.getEventType());

        // Test with END event type
        ConfigurationEvent endEvent = new ConfigurationEvent(
                ConfigurationEvent.EventType.END, "testKey", "testValue");
        assertEquals("Event type should be END",
                ConfigurationEvent.EventType.END, endEvent.getEventType());

        // Test with SET event type (if present)
        ConfigurationEvent setEvent = new ConfigurationEvent(
                ConfigurationEvent.EventType.SET, "testKey", "testValue");
        assertEquals("Event type should be SET",
                ConfigurationEvent.EventType.SET, setEvent.getEventType());

        // Test with UNSET event type (if present)
        ConfigurationEvent unsetEvent = new ConfigurationEvent(
                ConfigurationEvent.EventType.UNSET, "testKey", null);
        assertEquals("Event type should be UNSET",
                ConfigurationEvent.EventType.UNSET, unsetEvent.getEventType());
    }
}
