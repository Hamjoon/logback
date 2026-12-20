package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonEscapeUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct generation of Unicode escape codes for control characters
 *       via the private {@code _computeEscapeCodeBelowASCII32} method.</li>
 *   <li>Validation that illegal arguments to the private method throw
 *       {@link IllegalArgumentException}.</li>
 *   <li>Behaviour of {@code getObligatoryEscapeCode} for all control characters,
 *       for the three JSON‑mandatory characters (quote, slash, backslash) and for
 *       ordinary characters.</li>
 *   <li>Full end‑to‑end escaping performed by {@code jsonEscapeString},
 *       including typical strings, strings that contain every kind of
 *       escapable character, empty strings and a null input scenario.</li>
 * </ul>
 *
 * No external libraries are used beyond JUnit‑4 and the standard JDK.
 */
public class JsonEscapeUtilTest {

    /**
     * Helper to invoke the private static method
     * {@code _computeEscapeCodeBelowASCII32}.
     */
    private static String invokeComputeEscapeCode(char c) throws Exception {
        Method m = JsonEscapeUtil.class.getDeclaredMethod(
                "_computeEscapeCodeBelowASCII32", char.class);
        m.setAccessible(true);
        return (String) m.invoke(null, c);
    }

    /**
     * Helper to read the package‑private static array {@code ESCAPE_CODES}.
     */
    private static String[] getEscapeCodesArray() throws Exception {
        Field f = JsonEscapeUtil.class.getDeclaredField("ESCAPE_CODES");
        f.setAccessible(true);
        return (String[]) f.get(null);
    }

    /** --------------------------------------------------------------
     *  Tests for the private method _computeEscapeCodeBelowASCII32
     *  -------------------------------------------------------------- */

    @Test
    public void testComputeEscapeCodeBelowASCII32_validValues() throws Exception {
        // Verify every value 0‑31 produces the expected \"\\u00XX\" string.
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            // Build the expected value manually.
            StringBuilder expected = new StringBuilder("\\u00");
            int high = (c >> 4) & 0xF;
            int low = c & 0xF;
            expected.append(JsonEscapeUtil.HEXADECIMALS_TABLE[high]);
            expected.append(JsonEscapeUtil.HEXADECIMALS_TABLE[low]);

            String actual = invokeComputeEscapeCode(c);
            assertEquals("Escape code for char " + (int) c, expected.toString(), actual);
        }
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_invalidValue() {
        try {
            invokeComputeEscapeCode((char) 32);
            fail("Expected IllegalArgumentException for input >= 32");
        } catch (Exception e) {
            // The reflective call wraps the original exception in an InvocationTargetException.
            Throwable cause = e.getCause();
            assertTrue(cause instanceof IllegalArgumentException);
            assertEquals("input must be less than 32", cause.getMessage());
        }
    }

    /** --------------------------------------------------------------
     *  Tests for getObligatoryEscapeCode(char)
     *  -------------------------------------------------------------- */

    @Test
    public void testGetObligatoryEscapeCode_controlCharacters() throws Exception {
        String[] escArray = getEscapeCodesArray();

        // Every control character (< 32) must return the pre‑computed entry.
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            String expected = escArray[c];
            String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
            assertEquals("Obligatory escape for control char " + (int) c,
                    expected, actual);
        }
    }

    @Test
    public void testGetObligatoryEscapeCode_jsonMandatoryCharacters() {
        // Quotation mark
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));

        // Solidus (forward slash)
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('/'));

        // Reverse solidus (backslash)
        assertEquals("\\\\", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
    }

    @Test
    public void testGetObligatoryEscapeCode_nonEscapableCharacter() {
        // Regular printable characters should yield null.
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('~'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('\u00A0')); // non‑ASCII space
    }

    /** --------------------------------------------------------------
     *  Tests for jsonEscapeString(String)
     *  -------------------------------------------------------------- */

    @Test
    public void testJsonEscapeString_noEscapesNeeded() {
        String input = "Hello, World! 12345";
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(input, result);
    }

    @Test
    public void testJsonEscapeString_withMandatoryEscapes() {
        String input = "\"Slash / Backslash \\ Test\"";
        // Expected: quotes, slash and backslash are escaped.
        String expected = "\\\"Slash \\/ Backslash \\\\ Test\\\"";
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(expected, result);
    }

    @Test
    public void testJsonEscapeString_withControlCharacters() {
        // Build a string containing every control character (0‑31)
        StringBuilder sb = new StringBuilder();
        StringBuilder expected = new StringBuilder();
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            sb.append(c);
            expected.append(JsonEscapeUtil.getObligatoryEscapeCode(c));
        }
        String result = JsonEscapeUtil.jsonEscapeString(sb.toString());
        assertEquals(expected.toString(), result);
    }

    @Test
    public void testJsonEscapeString_mixedContent() {
        String input = "Line1\nLine2\r\nTab\tQuote\"Back\\Slash/End";
        // Manually construct the expected escaped version.
        String expected = "Line1\\nLine2\\r\\nTab\\tQuote\\\"Back\\\\Slash\\/End";
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(expected, result);
    }

    @Test
    public void testJsonEscapeString_emptyString() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }

    @Test
    public void testJsonEscapeString_nullInput() {
        try {
            JsonEscapeUtil.jsonEscapeString(null);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // Expected behaviour – the method does not guard against null.
        }
    }
}
