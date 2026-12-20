package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_19_STest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a DirectJson instance and start a JSON object
        DirectJson json = new DirectJson();
        json.startObject();

        // Act: write a numeric value
        String key = "temperature";
        double value = 23.75;
        json.writeNumberValue(key, value);

        // End the JSON object so that toString() returns a complete JSON document
        json.endObject();

        // Assert: the generated JSON string matches the expected format
        String expected = "{\"" + key + "\":" + value + "}";
        assertEquals("DirectJson should correctly write a numeric value", expected, json.toString());
    }
}
