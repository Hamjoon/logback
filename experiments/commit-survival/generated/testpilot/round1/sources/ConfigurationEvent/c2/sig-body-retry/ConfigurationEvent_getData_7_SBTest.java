package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getData_7_SBTest {

    @Test
    public void testGetData() {
        // non‑null data
        String expected = "sampleData";
        ConfigurationEvent event = new ConfigurationEvent(
                0,               // type – any valid value (using a literal)
                "testName",      // name – arbitrary
                expected);       // data

        assertEquals(
                "getData() should return the data supplied to the constructor",
                expected,
                event.getData()
        );

        // null data
        ConfigurationEvent nullEvent = new ConfigurationEvent(
                0,
                "nullTest",
                null);

        assertNull(
                "getData() should return null when the event was constructed with null data",
                nullEvent.getData()
        );
    }
}
