package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;

/**
 * Test for {@link DirectJson#writeStringValue(String, String)}.
 */
public class DirectJson_writeStringValue_17_SBTest {

    @Test
    public void testWriteStringValue() {
        // Arrange: a writer to capture the JSON output
        StringWriter sw = new StringWriter();
        DirectJson json = new DirectJson(sw);

        // Use characters that need escaping in JSON (quote, backslash, newline)
        String key = "a\"b\\c";
        String value = "d\ne";

        // Act: write the key/value pair
        json.writeStringValue(key, value);

        // Assert: the output must be a correctly escaped JSON string pair
        String expected = "\"a\\\"b\\\\c\":\"d\\ne\"";
        assertEquals("JSON string value not correctly written or escaped", expected, sw.toString());
    }
}
