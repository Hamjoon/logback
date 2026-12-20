package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_jsonEscapeString_2_STest {

    @Test
    public void testJsonEscapeString_allEscapes() {
        // String containing all characters that must be escaped in JSON
        String input = "Quote: \" Backslash: \\ Newline:\n Tab:\t Carriage\r FormFeed\f Backspace\b Control\u0001";

        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        assertNotNull("Escaped string should not be null for non‑null input", escaped);

        // Verify each required escape is present
        assertTrue("Quote must be escaped as \\\"", escaped.contains("\\\""));
        assertTrue("Backslash must be escaped as \\\\", escaped.contains("\\\\"));
        assertTrue("Newline must be escaped as \\n", escaped.contains("\\n"));
        assertTrue("Tab must be escaped as \\t", escaped.contains("\\t"));
        assertTrue("Carriage return must be escaped as \\r", escaped.contains("\\r"));
        assertTrue("Form feed must be escaped as \\f", escaped.contains("\\f"));
        assertTrue("Backspace must be escaped as \\b", escaped.contains("\\b"));
        assertTrue("Control character must be escaped as \\u0001", escaped.contains("\\u0001"));

        // The escaped string should be longer than the original because of added backslashes
        assertTrue("Escaped string should be longer than the original", escaped.length() > input.length());
    }

    @Test
    public void testJsonEscapeString_nullInput() {
        // Verify that a null input returns null (as per typical implementation)
        assertNull(JsonEscapeUtil.jsonEscapeString(null));
    }

    @Test
    public void testJsonEscapeString_noEscapesNeeded() {
        // Verify that a string without characters needing escaping is returned unchanged
        String plain = "simple text 123";
        assertEquals("String without escapable characters should be unchanged",
                     plain, JsonEscapeUtil.jsonEscapeString(plain));
    }
}
