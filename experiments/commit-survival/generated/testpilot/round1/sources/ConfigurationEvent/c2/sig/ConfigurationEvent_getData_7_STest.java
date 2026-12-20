package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Action;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getData_7_STest {

    @Test
    public void testGetData() {
        // Arrange: create a ConfigurationEvent with a known data object
        String expectedData = "sampleData";
        ConfigurationEvent event = new ConfigurationEvent(Action.ADD, expectedData);

        // Act: retrieve the data via getData()
        Object actualData = event.getData();

        // Assert: the returned object should be the same instance that was supplied
        assertSame("getData() should return the exact object passed to the constructor", expectedData, actualData);

        // Additional check: ensure that a null data payload is handled correctly
        ConfigurationEvent nullDataEvent = new ConfigurationEvent(Action.ADD, null);
        assertNull("getData() should return null when the event was constructed with null data", nullDataEvent.getData());
    }
}
