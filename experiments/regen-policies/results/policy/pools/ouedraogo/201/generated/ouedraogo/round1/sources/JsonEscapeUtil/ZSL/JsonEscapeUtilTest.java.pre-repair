package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonEscapeUtilTest {

    /**
     * Helper that builds the expected Unicode escape for a control character
     * (the same logic used by {@code _computeEscapeCodeBelowASCII32}).
     */
    private static String expectedUnicodeEscape(char c) {
        assertTrue("character must be < 32", c < 32);
        StringBuilder sb = new StringBuilder(6);
        sb.append("\\u00");
        sb.append(JsonEscapeUtil.HEXADECIMALS_TABLE[(c >> 4) & 0x0F]);
        sb.append(JsonEscapeUtil.HEXADECIMALS_TABLE[c & 0x0F]);
        return sb.toString();
    }

    @Test
    public void testEscapeCodesArrayIsPopulatedCorrectly() {
        // The static initializer should have filled the ESCAPE_CODES array.
        assertEquals("ESCAPE_CODES length must be 32", JsonEscapeUtil.ESCAPE_CODES_COUNT,
                JsonEscapeUtil.ESCAPE_CODES.length);

        // Verify a few well‑known control characters.
        assertEquals("\\b", JsonEscapeUtil.ESCAPE_CODES[0x08]);
        assertEquals("\\t", JsonEscapeUtil.ESCAPE_CODES[0x09]);
        assertEquals("\\n", JsonEscapeUtil.ESCAPE_CODES[0x0A]);
        assertEquals("\\f", JsonEscapeUtil.ESCAPE_CODES[0x0C]);
        assertEquals("\\r", JsonEscapeUtil.ESCAPE_CODES[0x0D]);

        // Verify that the rest are the generic \u00XX form.
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            if (c == 0x08 || c == 0x09 || c == 0x0A || c == 0x0C || c == 0x0D) {
                // already checked
                continue;
            }
            assertEquals("ESCAPE_CODES entry for char " + (int) c,
                    expectedUnicodeEscape(c), JsonEscapeUtil.ESCAPE_CODES[c]);
        }
    }

    @Test
    public void testGetObligatoryEscapeCode_ControlCharacters() {
        // Specific mappings
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));

        // Generic Unicode escapes for the rest of the range 0‑31
        for (char c = 0; c < 32; c++) {
            if (c == '\b' || c == '\t' || c == '\n' || c == '\f' || c == '\r')
                continue; // already covered
            assertEquals("Unexpected escape for control char " + (int) c,
                    expectedUnicodeEscape(c), JsonEscapeUtil.getObligatoryEscapeCode(c));
        }
    }

    @Test
    public void testGetObligatoryEscapeCode_ObligatoryJsonChars() {
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('/'));
        assertEquals("\\\\", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
    }

    @Test
    public void testGetObligatoryEscapeCode_NonEscapedCharacters() {
        // Regular printable characters should return null
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('z'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('0'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('~'));
        // A character above ASCII range (e.g., é) is also not escaped
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('é'));
    }

    @Test
    public void testJsonEscapeString_MixedContent() {
        String input = "Hello \"World\"\nTab\tBackspace\bSlash/Backslash\\End\u00A9é";
        String expected = "Hello \\\"World\\\"\\nTab\\tBackspace\\bSlash\\/Backslash\\\\End\u00A9é";

        String actual = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(expected, actual);
    }

    @Test
    public void testJsonEscapeString_OnlyControlCharacters() {
        StringBuilder sb = new StringBuilder();
        StringBuilder expected = new StringBuilder();
        for (char c = 0; c < 32; c++) {
            sb.append(c);
            String esc = JsonEscapeUtil.getObligatoryEscapeCode(c);
            expected.append(esc != null ? esc : c);
        }
        String actual = JsonEscapeUtil.jsonEscapeString(sb.toString());
        assertEquals(expected.toString(), actual);
    }

    @Test
    public void testJsonEscapeString_EmptyString() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }

    @Test
    public void testJsonEscapeString_NoEscapingNeeded() {
        String input = "SimpleString123_ABCxyz";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_AllObligatoryEscapes() {
        // Build a string containing every character that has an obligatory escape.
        StringBuilder input = new StringBuilder();
        StringBuilder expected = new StringBuilder();

        // Control characters (0‑31)
        for (char c = 0; c < 32; c++) {
            input.append(c);
            expected.append(JsonEscapeUtil.getObligatoryEscapeCode(c));
        }
        // Quote, slash, backslash
        char[] extra = {'\"', '/', '\\'};
        for (char c : extra) {
            input.append(c);
            expected.append(JsonEscapeUtil.getObligatoryEscapeCode(c));
        }

        String actual = JsonEscapeUtil.jsonEscapeString(input.toString());
        assertEquals(expected.toString(), actual);
    }
}
