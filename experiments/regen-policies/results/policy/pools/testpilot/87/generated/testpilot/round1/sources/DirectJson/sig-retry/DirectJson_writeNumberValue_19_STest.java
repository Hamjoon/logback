package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_19_STest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a DirectJson instance and start a JSON object
        DirectJson json = new DirectJson();
        json.startObject();

        // Act: write numeric fields (field name + value)
        json.writeFieldName("temperature");
        json.writeNumberValue(23.75);

        json.writeFieldName("zero");
        json.writeNumberValue(0.0);

        json.writeFieldName("negative");
        json.writeNumberValue(-12.5);

        // End the JSON object
        json.endObject();

        // Assert: the generated JSON string matches the expected format
        String expected = "{\"temperature\":23.75,\"zero\":0.0,\"negative\":-12.5}";
        assertEquals(expected, json.toString());
    }
}
