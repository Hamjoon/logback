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
        double value = Math.PI; // 3.141592653589793
        json.writeNumberValue("pi", value);

        // Finish the JSON object
        json.endObject();

        // Assert: the generated JSON string matches the expected format
        String expected = "{\"pi\":" + Double.toString(value) + "}";
        assertEquals("DirectJson should correctly write a double value", expected, json.toString());
    }
}
