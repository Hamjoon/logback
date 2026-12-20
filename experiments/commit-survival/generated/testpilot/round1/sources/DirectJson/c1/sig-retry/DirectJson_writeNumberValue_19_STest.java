package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_19_STest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a DirectJson instance and start a JSON object
        DirectJson json = new DirectJson();
        json.writeStartObject();

        // Act: write a numeric field named "pi" with the value Math.PI
        double value = Math.PI; // 3.141592653589793
        json.writeFieldName("pi");
        json.writeNumberValue(value);

        // Finish the JSON object
        json.writeEndObject();

        // Assert: the generated JSON string matches the expected format
        String expected = "{\"pi\":" + Double.toString(value) + "}";
        assertEquals("DirectJson should correctly write a double value", expected, json.toString());
    }
}
