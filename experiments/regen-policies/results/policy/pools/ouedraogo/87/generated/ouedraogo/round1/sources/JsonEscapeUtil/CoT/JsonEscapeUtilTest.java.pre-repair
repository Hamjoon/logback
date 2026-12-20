package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Method;

public class JsonEscapeUtilTest {

    // ----------------------------------------------------------------------
    //  Public method signatures
    // ----------------------------------------------------------------------
    // public static String jsonEscapeString(String input)

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testJsonEscapeString_NullInput_ShouldThrowNPE() {
        try {
            JsonEscapeUtil.jsonEscapeString(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testJsonEscapeString_EmptyString() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }

    @Test
    public void testJsonEscapeString_NoEscapes() {
        String input = "Hello World 123!@#";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_WithQuoteAndBackslash() {
        String input = "He said, \"Hello\\World\"";
        // Expected: quote -> \", backslash -> \/
        String expected = "He said, \\\"Hello\\/World\\\"";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_WithControlCharacters() {
        // Include a variety of control characters: backspace, tab, newline, form feed, carriage return,
        // and a generic control char (0x01) that should be escaped as \\u0001
        StringBuilder sb = new StringBuilder();
        sb.append('\b');   // 0x08 -> \b
        sb.append('\t');   // 0x09 -> \t
        sb.append('\n');   // 0x0A -> \n
        sb.append('\f');   // 0x0C -> \f
        sb.append('\r');   // 0x0D -> \r
        sb.append('\u0001'); // generic control char -> \u0001
        sb.append('A');    // normal char

        String input = sb.toString();
        String expected = "\\b\\t\\n\\f\\r\\u0001A";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    // ----------------------------------------------------------------------
    //  Tests for package‑private getObligatoryEscapeCode(char)
    // ----------------------------------------------------------------------
    @Test
    public void testGetObligatoryEscapeCode_ControlChars_Specific() {
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));
    }

    @Test
    public void testGetObligatoryEscapeCode_ControlChars_Generic() {
        // 0x01 should be escaped as \u0001
        assertEquals("\\u0001", JsonEscapeUtil.getObligatoryEscapeCode('\u0001'));
        // 0x1F should be escaped as \u001F
        assertEquals("\\u001F", JsonEscapeUtil.getObligatoryEscapeCode('\u001F'));
    }

    @Test
    public void testGetObligatoryEscapeCode_SpecialChars() {
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
    }

    @Test
    public void testGetObligatoryEscapeCode_NonEscapedChar() {
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
    }

    // ----------------------------------------------------------------------
    //  Tests for private _computeEscapeCodeBelowASCII32(char)
    // ----------------------------------------------------------------------
    @Test
    public void testComputeEscapeCodeBelowASCII32_Valid() throws Exception {
        Method method = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        method.setAccessible(true);

        // Test a few representative values
        assertEquals("\\u0000", (String) method.invoke(null, (char) 0x00));
        assertEquals("\\u0005", (String) method.invoke(null, (char) 0x05));
        assertEquals("\\u0010", (String) method.invoke(null, (char) 0x10));
        assertEquals("\\u001F", (String) method.invoke(null, (char) 0x1F));
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_Invalid_Throws() throws Exception {
        Method method = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        method.setAccessible(true);

        try {
            method.invoke(null, (char) 0x20); // 32 is not allowed (must be < 32)
            fail("Expected IllegalArgumentException for input >= 32");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getCause(), instanceOf(IllegalArgumentException.class));
            assertEquals("input must be less than 32", e.getCause().getMessage());
        }
    }

    // ----------------------------------------------------------------------
    //  Consistency test: ESCAPE_CODES array matches getObligatoryEscapeCode for 0‑31
    // ----------------------------------------------------------------------
    @Test
    public void testEscapeCodesArrayConsistency() {
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            String expected = JsonEscapeUtil.getObligatoryEscapeCode(c);
            assertEquals("Mismatch for char code " + (int) c, expected, JsonEscapeUtil.ESCAPE_CODES[c]);
        }
    }
}
