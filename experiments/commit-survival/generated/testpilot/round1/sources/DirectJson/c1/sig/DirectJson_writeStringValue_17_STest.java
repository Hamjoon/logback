package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeStringValue_17_STest {

    @Test
    public void testWriteStringValue() {
        // Arrange: create a DirectJson instance and start a JSON object
        DirectJson json = new DirectJson();
        json.startObject();

        // Act: write two string values – one plain, one containing a quote that must be escaped
        json.writeStringValue("simple", "text");
        json.writeStringValue("quote", "a\"b");

        // Finish the object
        json.endObject();

        // Assert: the generated JSON string must contain correctly escaped characters
        String result = json.toString();
        String expected = "{\"simple\":\"text\",\"quote\":\"a\\\"b\"}";
        assertEquals(expected, result);
    }
}
