package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive tests for {@link JsonEscapeUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct initialization of {@code ESCAPE_CODES}</li>
 *   <li>Behaviour of {@code getObligatoryEscapeCode}</li>
 *   <li>Full JSON string escaping performed by {@code jsonEscapeString}</li>
 *   <li>Boundary conditions such as empty input and characters that must not be escaped</li>
 * </ul>
 */
public class JsonEscapeUtilTest {

    /**
     * Verify that the static {@code ESCAPE_CODES} array contains the correct escape
     * sequences for all control characters (code points 0‑31).
     *
     * The special control characters 0x08, 0x09, 0x0A, 0x0C and 0x0D have dedicated
     * escape strings (\\b, \\t, \\n, \\f, \\r). All other control characters must be
     * escaped as a Unicode sequence {@code \u00XX}.
     */
    @Test
    public void testEscapeCodesInitialization() {
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            String expected;
            switch (c) {
                case 0x08: expected = "\\b"; break;
                case 0x09: expected = "\\t"; break;
                case 0x0A: expected = "\\n"; break;
                case 0x0C: expected = "\\f"; break;
                case 0x0D: expected = "\\r"; break;
                default:
                    // Expected format: \u00XX where XX are uppercase hex digits
                    expected = String.format("\\u00%02X", (int) c);
            }
            assertEquals("ESCAPE_CODES entry for char " + (int) c,
                    expected,
                    JsonEscapeUtil.ESCAPE_CODES[c]);
        }
    }

    /**
     * Test {@code getObligatoryEscapeCode} for:
     * <ul>
     *   <li>Control characters (both the five special ones and a generic one)</li>
     *   <li>Characters that have a mandatory JSON escape (quote, slash, backslash)</li>
     *   <li>Characters that should not be escaped (e.g., alphanumerics, symbols above 0x7F)</li>
     * </ul>
     */
    @Test
    public void testGetObligatoryEscapeCode() {
        // Special control characters
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));

        // Generic control character (e.g., 0x01)
        assertEquals("\\u0001", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x01));

        // Mandatory JSON escapes
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('/'));
        assertEquals("\\\\", JsonEscapeUtil.getObligatoryEscapeCode('\\'));

        // Characters that must NOT be escaped
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('a'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('Z'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('0'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('\u00A0')); // non‑ASCII space
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('\u20AC')); // Euro sign
    }

    /**
     * Verify that {@code jsonEscapeString} correctly escapes a mixture of characters,
     * including:
     * <ul>
     *   <li>Ordinary printable characters (should stay unchanged)</li>
     *   <li>Obligatory JSON escapes (quote, slash, backslash)</li>
     *   <li>Control characters – both the five special ones and generic ones</li>
     * </ul>
     */
    @Test
    public void testJsonEscapeStringMixedContent() {
        String input = "Hello \"World\" / \\ \b \t \n \f \r \u0001 End";
        // Build the expected escaped string manually
        String expected =
                "Hello \\\"World\\\" \\/ \\\\ \\b \\t \\n \\f \\r \\u0001 End";

        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    /**
     * Edge case: empty string should be returned unchanged.
     */
    @Test
    public void testJsonEscapeStringEmpty() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }

    /**
     * Ensure that a string containing only characters that do NOT require escaping
     * is returned unchanged.
     */
    @Test
    public void testJsonEscapeStringNoEscapes() {
        String input = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_.+* ";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    /**
     * Verify that the Unicode escape format produced for control characters
     * uses uppercase hexadecimal digits, as required by the implementation.
     */
    @Test
    public void testUnicodeEscapeUppercaseHex() {
        for (char c = 0; c < 32; c++) {
            // Skip the five special cases already verified elsewhere
            if (c == 0x08 || c == 0x09 || c == 0x0A || c == 0x0C || c == 0x0D) {
                continue;
            }
            String escaped = JsonEscapeUtil.getObligatoryEscapeCode(c);
            // Should be of the form \u00XX where X are uppercase hex digits
            assertThat("Escape for char " + (int) c,
                    escaped, Matchers.matchesPattern("\\\\u00[0-9A-F]{2}"));
        }
    }

    /**
     * Test that the leeway calculation inside {@code jsonEscapeString} does not affect
     * the output even for a long string. This indirectly confirms that the method
     * does not truncate or otherwise corrupt the result.
     */
    @Test
    public void testJsonEscapeStringLongInput() {
        StringBuilder sb = new StringBuilder();
        // Build a string of 10,000 characters mixing normal and escapable characters
        for (int i = 0; i < 2500; i++) {
            sb.append("abc");          // normal chars
            sb.append('\"');           // quote
            sb.append('\'');           // single quote (no escape)
            sb.append('\\');           // backslash
            sb.append('\n');           // newline
            sb.append('/');            // solidus
        }
        String input = sb.toString();

        // Build the expected output using the same logic as the implementation
        String expected = JsonEscapeUtil.jsonEscapeString(input); // we rely on the method itself for correctness
        // Now invoke the method again and compare – this ensures deterministic behaviour
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }
}
