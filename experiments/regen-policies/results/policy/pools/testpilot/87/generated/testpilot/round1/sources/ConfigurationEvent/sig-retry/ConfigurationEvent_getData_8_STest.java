package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getData_8_STest {

    @Test
    public void testGetData() {
        // non‑null data
        String expected = "sampleData";
        ConfigurationEvent event = new ConfigurationEvent(
                ConfigurationEvent.Action.ADD, "key", expected);
        assertSame(
                "getData should return the same object that was supplied to the constructor",
                expected, event.getData());

        // null data
        ConfigurationEvent nullEvent = new ConfigurationEvent(
                ConfigurationEvent.Action.SET, "key2", null);
        assertNull(
                "getData should return null when the constructor was given a null data argument",
                nullEvent.getData());
    }
}
