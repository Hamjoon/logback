package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_getData_7_SBTest {

    @Test
    public void testGetData() {
        // Arrange: create a ConfigurationEvent with a known data object
        String expectedData = "testData";

        // Use a valid EventType (the enum is nested inside ConfigurationEvent)
        ConfigurationEvent.EventType type = ConfigurationEvent.EventType.START;

        ConfigurationEvent event = new ConfigurationEvent(type, expectedData);

        // Act: retrieve the data via the getter
        Object actualData = event.getData();

        // Assert: the returned object should be the same instance that was supplied
        assertSame("getData() should return the exact object passed to the constructor",
                expectedData, actualData);
    }
}
