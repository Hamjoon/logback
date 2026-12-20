package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeStringValue_17_STest {

    @Test
    public void testWriteStringValue() {
        // Simple key/value – no escaping required
        DirectJson simple = new DirectJson();
        simple.writeStringValue("simpleKey", "simpleValue");
        assertEquals("\"simpleKey\":\"simpleValue\"", simple.toString());

        // Key/value containing characters that must be escaped in JSON
        DirectJson escaped = new DirectJson();
        escaped.writeStringValue("k", "He said \"Hello\"\nBackslash \\ test\t\r\b\f");
        // Build the expected JSON string with proper escaping
        String expected = "\"k\":\"He said \\\"Hello\\\"\\nBackslash \\\\ test\\t\\r\\b\\f\"";
        assertEquals(expected, escaped.toString());
    }
}
