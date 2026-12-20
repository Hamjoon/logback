package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonEscapeUtilTest {

    /**
     * Verify that {@code getObligatoryEscapeCode} returns the correct escape
     * sequence for all control characters (U+0000 .. U+001F). The special
     * characters handled explicitly in the static initializer are checked
     * individually; the remaining ones must be expressed as a Unicode escape
     * of the form "\u00XX".
     */
    @Test
    public void testObligatoryEscapeCodeForControlCharacters() {
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            String escaped = JsonEscapeUtil.getObligatoryEscapeCode(c);
            switch (c) {
                case 0x08:
                    assertEquals("\\b", escaped);
                    break;
                case 0x09:
                    assertEquals("\\t", escaped);
                    break;
                case 0x0A:
                    assertEquals("\\n", escaped);
                    break;
                case 0x0C:
                    assertEquals("\\f", escaped);
                    break;
                case 0x0D:
                    assertEquals("\\r", escaped);
                    break;
                default:
                    // For all other control chars we expect a Unicode escape
                    String expected = String.format("\\u00%02X", (int) c);
                    assertEquals("Unexpected escape for control char 0x" + Integer.toHexString(c),
                                 expected, escaped);
            }
        }
    }

    /**
     * Verify that the two obligatory JSON characters (quotation mark and
     * backslash) are escaped correctly.
     */
    @Test
    public void testObligatoryEscapeCodeForSpecialJsonChars() {
        // quotation mark (U+0022)
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));

        // backslash (U+005C) – the implementation uses the \/ escape
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
    }

    /**
     * Characters that are not required to be escaped must cause the method
     * to return {@code null}.
     */
    @Test
    public void testObligatoryEscapeCodeReturnsNullForRegularChars() {
        char[] regular = { 'a', 'Z', '0', '9', '/', ' ', 'é', '\u00A0' };
        for (char c : regular) {
            assertNull("Character '" + c + "' should not be escaped", JsonEscapeUtil.getObligatoryEscapeCode(c));
        }
    }

    /**
     * The {@code jsonEscapeString} method must correctly replace every character
     * that has an obligatory escape code while leaving all other characters
     * untouched.
     */
    @Test
    public void testJsonEscapeStringEscapesAllRelevantCharacters() {
        // Build a string containing:
        // - normal text
        // - newline (U+000A) -> \n
        // - double quote (U+0022) -> \"
        // - backslash (U+005C) -> \/
        // - control character U+0001 -> \u0001
        String input = "Hello\nWorld\"Test\\End" + (char) 0x01 + "Tail";
        String expected = "Hello\\nWorld\\\"Test\\/End\\u0001Tail";

        String actual = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(expected, actual);
    }

    /**
     * Verify that strings without any characters requiring escaping are
     * returned unchanged.
     */
    @Test
    public void testJsonEscapeStringWithoutEscapes() {
        String input = "SimpleString123_ABC";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    /**
     * Empty input must result in an empty output and must not cause any
     * exceptions.
     */
    @Test
    public void testJsonEscapeStringEmptyInput() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }
}
