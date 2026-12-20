package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Type;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_toString_9_SBTest {

    @Test
    public void testToString() {
        // Test with a non‑null data value
        ConfigurationEvent event = new ConfigurationEvent(Type.ADD, "myData");
        String expected = "ConfigurationEvent{eventType=ADD, data=myData}";
        assertEquals("toString() should include event type and data", expected, event.toString());

        // Test with a null data value
        ConfigurationEvent nullDataEvent = new ConfigurationEvent(Type.CLEAR, null);
        String expectedNull = "ConfigurationEvent{eventType=CLEAR, data=null}";
        assertEquals("toString() should handle null data correctly", expectedNull, nullDataEvent.toString());
    }
}
