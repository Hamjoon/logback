package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_8_STest {

    @Test
    public void testGetEventType() {
        // Test with START event type
        ConfigurationEvent startEvent = new ConfigurationEvent(
                ConfigurationEvent.Action.START, "testKey", "testValue");
        assertEquals("Event type should be START",
                ConfigurationEvent.Action.START, startEvent.getEventType());

        // Test with END event type
        ConfigurationEvent endEvent = new ConfigurationEvent(
                ConfigurationEvent.Action.END, "testKey", "testValue");
        assertEquals("Event type should be END",
                ConfigurationEvent.Action.END, endEvent.getEventType());

        // Test with SET event type
        ConfigurationEvent setEvent = new ConfigurationEvent(
                ConfigurationEvent.Action.SET, "testKey", "testValue");
        assertEquals("Event type should be SET",
                ConfigurationEvent.Action.SET, setEvent.getEventType());

        // Test with UNSET event type
        ConfigurationEvent unsetEvent = new ConfigurationEvent(
                ConfigurationEvent.Action.UNSET, "testKey", null);
        assertEquals("Event type should be UNSET",
                ConfigurationEvent.Action.UNSET, unsetEvent.getEventType());
    }
}
