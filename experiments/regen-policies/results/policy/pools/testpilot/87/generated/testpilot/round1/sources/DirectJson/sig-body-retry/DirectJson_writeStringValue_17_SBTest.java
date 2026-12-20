package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

 /**
 * Test for {@link DirectJson#writeStringValue(String, String)}.
 */
public class DirectJson_writeStringValue_17_SBTest {

    @Test
    public void testWriteStringValue() {
        // Arrange: create a DirectJson instance that writes to an internal buffer
        DirectJson json = new DirectJson();

        // Use characters that need escaping in JSON (quote, backslash, newline)
        String key = "a\"b\\c";
        String value = "d\ne";

        // Act: write the key/value pair
        json.writeStringValue(key, value);

        // Assert: the output must be a correctly escaped JSON string pair
        String expected = "\"a\\\"b\\\\c\":\"d\\ne\"";
        assertEquals("JSON string value not correctly written or escaped",
                     expected, json.toString());
    }
}
