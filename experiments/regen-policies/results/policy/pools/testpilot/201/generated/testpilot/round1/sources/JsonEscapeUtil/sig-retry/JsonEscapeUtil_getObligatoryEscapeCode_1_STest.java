package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtil_getObligatoryEscapeCode_1_STest {

    @Test
    public void testGetObligatoryEscapeCode() {
        // Characters that have a specific JSON escape sequence
        char[] obligatoryChars = {
                '"', '\\', '\b', '\f', '\n', '\r', '\t'
        };
        String[] expectedEscapes = {
                "\\\"", "\\\\", "\\b", "\\f", "\\n", "\\r", "\\t"
        };

        for (int i = 0; i < obligatoryChars.length; i++) {
            char c = obligatoryChars[i];
            String expected = expectedEscapes[i];
            String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
            assertEquals("Escape code for character '" + escapeForMessage(c) + "' is wrong", expected, actual);
        }

        // Control characters below 0x20 that are not covered above should be escaped as Unicode
        char[] unicodeEscapedChars = { '\u0000', '\u0001', '\u001F' };
        for (char c : unicodeEscapedChars) {
            String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
            assertNotNull("Unicode escape should not be null for control char " + (int) c, actual);
            assertTrue("Unicode escape should start with \\u for char " + (int) c,
                    actual.startsWith("\\u"));
            // Verify the exact format \\uXXXX (hex digits may be upper‑ or lower‑case)
            String expected = String.format("\\u%04x", (int) c);
            assertEquals("Unicode escape format is wrong for char " + (int) c,
                    expected, actual.toLowerCase());
        }

        // A regular printable character that does not need escaping should return null
        assertNull("Non‑obligatory character should return null", JsonEscapeUtil.getObligatoryEscapeCode('a'));
        assertNull("Non‑obligatory character should return null", JsonEscapeUtil.getObligatoryEscapeCode('Z'));
        assertNull("Non‑obligatory character should return null", JsonEscapeUtil.getObligatoryEscapeCode(' '));
    }

    /**
     * Helper to make control characters visible in assertion messages.
     */
    private static String escapeForMessage(char c) {
        switch (c) {
            case '\b': return "\\b";
            case '\f': return "\\f";
            case '\n': return "\\n";
            case '\r': return "\\r";
            case '\t': return "\\t";
            case '\\': return "\\\\";
            case '"':  return "\\\"";
            default:   return String.valueOf(c);
        }
    }
}
