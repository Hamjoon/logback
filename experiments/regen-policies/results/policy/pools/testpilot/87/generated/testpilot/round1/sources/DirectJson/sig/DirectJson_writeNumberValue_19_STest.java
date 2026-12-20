package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_19_STest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a DirectJson instance and start a JSON object
        DirectJson json = new DirectJson();
        json.writeStartObject();

        // Act: write a numeric field
        json.writeNumberValue("temperature", 23.75);
        json.writeNumberValue("zero", 0.0);
        json.writeNumberValue("negative", -12.5);

        // End the JSON object
        json.writeEndObject();

        // Assert: the generated JSON string matches the expected format
        String expected = "{\"temperature\":23.75,\"zero\":0.0,\"negative\":-12.5}";
        assertEquals(expected, json.toString());
    }
}
