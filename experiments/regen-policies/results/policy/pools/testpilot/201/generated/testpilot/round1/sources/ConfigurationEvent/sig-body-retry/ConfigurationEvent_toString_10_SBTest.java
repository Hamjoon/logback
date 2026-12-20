package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ConfigurationEvent#toString()} implementation.
 *
 * The original test referenced {@code EventType.START} and {@code EventType.END},
 * but those enum constants are not present in the version of Logback used for
 * this kata.  To keep the test robust across Logback versions we obtain enum
 * constants dynamically via {@code EventType.values()} and build the expected
 * strings using the actual enum names.
 */
public class ConfigurationEvent_toString_10_SBTest {

    @Test
    public void testToString() {
        // Obtain two (different if possible) enum constants dynamically.
        EventType[] types = EventType.values();
        if (types.length == 0) {
            throw new AssertionError("ConfigurationEvent.EventType enum must contain at least one constant");
        }

        EventType typeWithData = types[0];
        EventType typeWithNull = (types.length > 1) ? types[1] : types[0];

        // case 1: non‑null data
        ConfigurationEvent eventWithData = new ConfigurationEvent(typeWithData, "sampleData");
        String expectedWithData = "ConfigurationEvent{eventType=" + typeWithData + ", data=sampleData}";
        assertEquals("toString() should include event type and data",
                expectedWithData, eventWithData.toString());

        // case 2: null data
        ConfigurationEvent eventWithNull = new ConfigurationEvent(typeWithNull, null);
        String expectedWithNull = "ConfigurationEvent{eventType=" + typeWithNull + ", data=null}";
        assertEquals("toString() should correctly render a null data value",
                expectedWithNull, eventWithNull.toString());
    }
}
