package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationStartedEvent_4_SBTest {

    @Test
    public void testNewConfigurationStartedEvent() {
        // non‑null payload
        Object payload = new Object();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(payload);

        assertNotNull("The returned event must not be null", event);
        assertEquals("Event type must be CONFIGURATION_STARTED",
                ConfigurationEvent.EventType.CONFIGURATION_STARTED, event.getEventType());
        assertSame("The data stored in the event must be the same object passed in", payload, event.getData());

        // null payload – the method should still create a valid event
        ConfigurationEvent nullEvent = ConfigurationEvent.newConfigurationStartedEvent(null);
        assertNotNull("Even with null data the event must be created", nullEvent);
        assertEquals("Event type must still be CONFIGURATION_STARTED for null data",
                ConfigurationEvent.EventType.CONFIGURATION_STARTED, nullEvent.getEventType());
        assertNull("Data should be null when null is passed", nullEvent.getData());
    }
}
