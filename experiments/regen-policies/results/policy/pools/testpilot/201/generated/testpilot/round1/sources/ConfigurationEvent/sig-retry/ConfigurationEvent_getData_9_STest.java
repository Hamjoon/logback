package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getData_9_STest {

    @Test
    public void testGetData() {
        // Verify that a non‑null payload is returned unchanged
        String payload = "testData";
        ConfigurationEvent event = new ConfigurationEvent(ConfigurationEvent.Action.ADD, payload);
        assertSame(
                "The data returned by getData() should be the same instance supplied to the constructor",
                payload,
                event.getData()
        );

        // Verify that a null payload is handled correctly
        ConfigurationEvent nullEvent = new ConfigurationEvent(ConfigurationEvent.Action.ADD, null);
        assertNull(
                "getData() should return null when the event was constructed with a null payload",
                nullEvent.getData()
        );
    }
}
