package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JsonEscapeUtilTest {

    /** Helper to invoke the private _computeEscapeCodeBelowASCII32 method via reflection. */
    private static String invokeComputeEscapeCode(char c) throws Exception {
        Method m = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        m.setAccessible(true);
        return (String) m.invoke(null, c);
    }

    /** Helper to invoke the private _computeEscapeCodeBelowASCII32 method and capture the thrown exception. */
    private static Exception invokeComputeEscapeCodeExpectException(char c) {
        try {
            invokeComputeEscapeCode(c);
            fail("Expected IllegalArgumentException for input: " + (int) c);
            return null; // unreachable
        } catch (InvocationTargetException ite) {
            return (Exception) ite.getTargetException();
        } catch (Exception e) {
            return e;
        }
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_ValidValues() throws Exception {
        // Test a few representative control characters that are not handled specially in the static block.
        // For example, 0x00, 0x01, 0x1F.
        assertEquals("\\u0000", invokeComputeEscapeCode((char) 0x00));
        assertEquals("\\u0001", invokeComputeEscapeCode((char) 0x01));
        assertEquals("\\u001F", invokeComputeEscapeCode((char) 0x1F));
        // Also test 0x1E (just before 0x1F)
        assertEquals("\\u001E", invokeComputeEscapeCode((char) 0x1E));
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_InvalidValueThrows() {
        // Values >= 32 should trigger IllegalArgumentException.
        Exception ex = invokeComputeEscapeCodeExpectException((char) 32);
        assertTrue(ex instanceof IllegalArgumentException);
        assertEquals("input must be less than 32", ex.getMessage());

        ex = invokeComputeEscapeCodeExpectException((char) 33);
        assertTrue(ex instanceof IllegalArgumentException);
        assertEquals("input must be less than 32", ex.getMessage());
    }

    @Test
    public void testEscapeCodesArrayInitializedCorrectly() {
        // Verify that the static initializer filled the ESCAPE_CODES array as expected.
        // Control characters with explicit escapes.
        assertEquals("\\b", JsonEscapeUtil.ESCAPE_CODES[0x08]);
        assertEquals("\\t", JsonEscapeUtil.ESCAPE_CODES[0x09]);
        assertEquals("\\n", JsonEscapeUtil.ESCAPE_CODES[0x0A]);
        assertEquals("\\f", JsonEscapeUtil.ESCAPE_CODES[0x0C]);
        assertEquals("\\r", JsonEscapeUtil.ESCAPE_CODES[0x0D]);

        // A few other control characters should be in the generic \u00XX form.
        assertEquals("\\u0000", JsonEscapeUtil.ESCAPE_CODES[0x00]);
        assertEquals("\\u0001", JsonEscapeUtil.ESCAPE_CODES[0x01]);
        assertEquals("\\u001F", JsonEscapeUtil.ESCAPE_CODES[0x1F]);

        // Ensure the array length matches the defined constant.
        assertEquals(JsonEscapeUtil.ESCAPE_CODES_COUNT, JsonEscapeUtil.ESCAPE_CODES.length);
    }

    @Test
    public void testGetObligatoryEscapeCode_ControlCharacters() {
        // Control character with explicit mapping.
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x08));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x09));

        // Control character that uses generic escape.
        assertEquals("\\u0000", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x00));
        assertEquals("\\u001F", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x1F));
    }

    @Test
    public void testGetObligatoryEscapeCode_QuoteAndBackslash() {
        // Double quote (U+0022)
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));

        // Backslash (U+005C) – per implementation this returns an escaped forward slash.
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
    }

    @Test
    public void testGetObligatoryEscapeCode_NonEscapedCharacters() {
        // Characters that are not required to be escaped should return null.
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('a'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('Z'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('9'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('~'));
    }

    @Test
    public void testJsonEscapeString_BasicEscaping() {
        // Input containing a mix of characters that need escaping and those that do not.
        String input = "Hello \"world\"\nTab\tBackspace\bFormFeed\fCarriage\rSlash/Back\\";
        String expected = "Hello \\\"world\\\"\\nTab\\tBackspace\\bFormFeed\\fCarriage\\rSlash/Back\\/";

        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_AllControlCharacters() {
        // Build a string containing all control characters from 0x00 to 0x1F.
        StringBuilder sb = new StringBuilder();
        StringBuilder expected = new StringBuilder();
        for (char c = 0; c < 32; c++) {
            sb.append(c);
            String esc = JsonEscapeUtil.getObligatoryEscapeCode(c);
            expected.append(esc != null ? esc : c);
        }

        assertEquals(expected.toString(), JsonEscapeUtil.jsonEscapeString(sb.toString()));
    }

    @Test
    public void testJsonEscapeString_NoEscapes() {
        // A string that does not contain any characters requiring escaping should be returned unchanged.
        String input = "The quick brown fox jumps over 13 lazy dogs! @#%^&*()_+";
        assertSame(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_UnicodeCharactersUnchanged() {
        // Unicode characters outside the ASCII range should be left untouched.
        String input = "Emoji: \uD83D\uDE00, Cyrillic: Привет, Chinese: 你好";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_EmptyString() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }
}
