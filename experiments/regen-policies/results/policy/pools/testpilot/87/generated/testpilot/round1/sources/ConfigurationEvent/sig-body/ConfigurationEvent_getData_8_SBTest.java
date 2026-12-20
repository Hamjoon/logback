package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Type;
import org.junit.Test;
import static org.junit.Assert.assertSame;

/**
 * Unit test for {@link ConfigurationEvent#getData()}.
 */
public class ConfigurationEvent_getData_8_SBTest {

    @Test
    public void testGetData() {
        // Arrange: create a distinct data object
        String expectedData = "sample-data";

        // ConfigurationEvent has a constructor (Type type, String origin, Object data)
        ConfigurationEvent event = new ConfigurationEvent(Type.ADD, "unit-test-origin", expectedData);

        // Act: retrieve the data via the getter
        Object actualData = event.getData();

        // Assert: the returned object must be the same instance that was supplied to the constructor
        assertSame("getData() should return the exact object passed to the constructor",
                expectedData, actualData);
    }
}
