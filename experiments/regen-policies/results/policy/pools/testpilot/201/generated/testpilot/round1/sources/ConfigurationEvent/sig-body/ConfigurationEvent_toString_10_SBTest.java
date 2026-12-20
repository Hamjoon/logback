package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ConfigurationEvent#toString()} implementation.
 */
public class ConfigurationEvent_toString_10_SBTest {

    @Test
    public void testToString() {
        // case 1: non‑null data
        ConfigurationEvent eventWithData = new ConfigurationEvent(EventType.START, "sampleData");
        String expectedWithData = "ConfigurationEvent{eventType=START, data=sampleData}";
        assertEquals("toString() should include event type and data", expectedWithData, eventWithData.toString());

        // case 2: null data
        ConfigurationEvent eventWithNull = new ConfigurationEvent(EventType.END, null);
        String expectedWithNull = "ConfigurationEvent{eventType=END, data=null}";
        assertEquals("toString() should correctly render a null data value", expectedWithNull, eventWithNull.toString());
    }
}
