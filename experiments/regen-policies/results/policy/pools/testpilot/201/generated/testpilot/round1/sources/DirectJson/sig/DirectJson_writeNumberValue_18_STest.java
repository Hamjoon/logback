package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_18_STest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a DirectJson instance and start a JSON object
        DirectJson json = new DirectJson();
        json.writeStartObject();

        // Act: write several numeric fields
        json.writeNumberValue("positive", 123L);
        json.writeNumberValue("negative", -456L);
        json.writeNumberValue("zero", 0L);

        // Finish the object
        json.writeEndObject();

        // Assert: the generated JSON string must contain the numeric values exactly as written
        String expected = "{\"positive\":123,\"negative\":-456,\"zero\":0}";
        assertEquals("DirectJson should correctly serialize long values", expected, json.toString());
    }
}
