package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_18_STest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a DirectJson instance and start a JSON object
        DirectJson json = new DirectJson();
        json.startObject();

        // Act: write a numeric field
        json.writeNumberValue("count", 123L);
        json.endObject();

        // Assert: the generated JSON string must contain the numeric value without quotes
        String expected = "{\"count\":123}";
        assertEquals("DirectJson should correctly write a long number value", expected, json.toString());

        // Additional sanity checks: ensure no extra commas or spaces are introduced
        assertFalse("Result should not contain a trailing comma", json.toString().contains(",}"));
        assertFalse("Result should not contain spaces", json.toString().contains(" "));
    }
}
