package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getEventType_8_SBTest {

    @Test
    public void testGetEventType() {
        // Iterate over all possible EventType values to ensure the getter returns the exact enum instance
        for (ConfigurationEvent.EventType expectedType : ConfigurationEvent.EventType.values()) {
            ConfigurationEvent event = new ConfigurationEvent(
                    expectedType,          // event type to test
                    "sampleName",          // arbitrary name
                    "sampleValue"          // arbitrary value
            );
            assertEquals("Event type should be returned unchanged", expectedType, event.getEventType());
        }
    }
}
