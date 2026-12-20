package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonEscapeUtil}.
 *
 * <p>All public and package‑private static methods are exercised, as well as the
 * private helper {@code _computeEscapeCodeBelowASCII32}.  The tests cover
 * normal behaviour, boundary conditions and error handling.</p>
 */
public class JsonEscapeUtilTest {

    /** Helper to invoke the private static method {@code _computeEscapeCodeBelowASCII32}. */
    private static String invokeComputeEscapeCode(char c) throws Exception {
        Method m = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        m.setAccessible(true);
        try {
            return (String) m.invoke(null, c);
        } catch (InvocationTargetException ite) {
            // unwrap the target exception
            throw (Exception) ite.getCause();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the private helper _computeEscapeCodeBelowASCII32()       */
    /* --------------------------------------------------------------------- */

    @Test
    public void computeEscapeCodeBelowASCII32_returnsCorrectUnicodeEscape() throws Exception {
        // test a few representative control characters that are *not* handled specially
        char[] samples = {0x00, 0x01, 0x07, 0x0E, 0x1F};
        for (char c : samples) {
            String expected = String.format("\\u%04X", (int) c).replaceFirst("^\\\\u00", "\\\\u00");
            // the method always produces the form \u00XX
            expected = "\\u00" + String.format("%02X", (int) c);
            assertEquals("Escape code for " + (int) c, expected, invokeComputeEscapeCode(c));
        }
    }

    @Test
    public void computeEscapeCodeBelowASCII32_throwsWhenInputIsNotBelow32() {
        char[] illegal = {(char) 32, (char) 33, (char) 127, (char) 0xFFFF};
        for (char c : illegal) {
            try {
                invokeComputeEscapeCode(c);
                fail("Expected IllegalArgumentException for input > 31, got none for " + (int) c);
            } catch (IllegalArgumentException e) {
                assertEquals("input must be less than 32", e.getMessage());
            } catch (Exception e) {
                fail("Unexpected exception type: " + e);
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the static initializer – content of ESCAPE_CODES array    */
    /* --------------------------------------------------------------------- */

    @Test
    public void escapeCodesArray_isProperlyInitialisedForAllControlChars() {
        // Verify length
        assertEquals("ESCAPE_CODES length", JsonEscapeUtil.ESCAPE_CODES_COUNT, JsonEscapeUtil.ESCAPE_CODES.length);

        // Verify special cases
        assertEquals("\\b", JsonEscapeUtil.ESCAPE_CODES[0x08]);
        assertEquals("\\t", JsonEscapeUtil.ESCAPE_CODES[0x09]);
        assertEquals("\\n", JsonEscapeUtil.ESCAPE_CODES[0x0A]);
        assertEquals("\\f", JsonEscapeUtil.ESCAPE_CODES[0x0C]);
        assertEquals("\\r", JsonEscapeUtil.ESCAPE_CODES[0x0D]);

        // Verify the rest are Unicode escapes of the form \u00XX
        for (int i = 0; i < JsonEscapeUtil.ESCAPE_CODES_COUNT; i++) {
            if (i == 0x08 || i == 0x09 || i == 0x0A || i == 0x0C || i == 0x0D) {
                continue; // already checked
            }
            String expected = String.format("\\u00%02X", i);
            assertEquals("ESCAPE_CODES[" + i + "]", expected, JsonEscapeUtil.ESCAPE_CODES[i]);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getObligatoryEscapeCode(char)                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void getObligatoryEscapeCode_returnsNullForRegularChars() {
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('z'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('\u00A0')); // non‑ASCII space
    }

    @Test
    public void getObligatoryEscapeCode_returnsEscapeForQuoteAndBackslash() {
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"')); // U+0022
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\')); // U+005C
    }

    @Test
    public void getObligatoryEscapeCode_returnsCorrectControlEscapes() {
        // Control characters below 0x20
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));

        // A few generic control chars
        assertEquals("\\u0000", JsonEscapeUtil.getObligatoryEscapeCode('\u0000'));
        assertEquals("\\u001F", JsonEscapeUtil.getObligatoryEscapeCode('\u001F'));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for jsonEscapeString(String)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void jsonEscapeString_handlesEmptyString() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }

    @Test
    public void jsonEscapeString_leavesNormalAsciiUnchanged() {
        String input = "The quick brown fox jumps over 13 lazy dogs.";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void jsonEscapeString_escapesAllControlCharacters() {
        StringBuilder raw = new StringBuilder();
        StringBuilder expected = new StringBuilder();
        for (char c = 0; c < 0x20; c++) {
            raw.append(c);
            String esc = JsonEscapeUtil.getObligatoryEscapeCode(c);
            expected.append(esc); // esc is never null for these chars
        }
        assertEquals(expected.toString(), JsonEscapeUtil.jsonEscapeString(raw.toString()));
    }

    @Test
    public void jsonEscapeString_escapesQuoteAndBackslashCorrectly() {
        String input = "\"Hello\\World\"";
        // Expected: \"Hello\/World\"
        String expected = "\\\"Hello\\/World\\\"";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void jsonEscapeString_mixesVariousEscapesWithRegularChars() {
        String input = "Line1\nLine2\r\nTab\tQuote\"Back\\Slash/";
        // Build expected manually
        String expected = "Line1\\nLine2\\r\\nTab\\tQuote\\\"Back\\/Slash/";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void jsonEscapeString_preservesUnicodeBeyondAscii() {
        // Include some characters > 0x7F and emojis
        String input = "Café ☕️ 漢字 😊";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void jsonEscapeString_isRobustWithLongStringsAndLeeway() {
        // Create a long string that contains many characters needing escaping.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append((char) (i % 0x20)); // cycle through control chars
        }
        String raw = sb.toString();

        // Build expected result using the public API (ensures correctness)
        StringBuilder expected = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            String esc = JsonEscapeUtil.getObligatoryEscapeCode(c);
            expected.append(esc != null ? esc : c);
        }

        assertEquals(expected.toString(), JsonEscapeUtil.jsonEscapeString(raw));
    }
}
