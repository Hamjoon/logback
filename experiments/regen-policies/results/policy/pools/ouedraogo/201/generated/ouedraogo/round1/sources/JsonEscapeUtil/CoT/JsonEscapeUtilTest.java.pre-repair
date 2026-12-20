package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class JsonEscapeUtilTest {

    // ------------------------------------------------------------------------
    //  Public method list (extracted from JsonEscapeUtil)
    // ------------------------------------------------------------------------
    // 1. public static String jsonEscapeString(String input)
    // ------------------------------------------------------------------------

    // ------------------------------------------------------------------------
    //  Basic functionality tests for jsonEscapeString
    // ------------------------------------------------------------------------

    @Test
    public void testJsonEscapeString_NoEscapes() {
        String input = "Hello World 123!";
        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("String without characters that need escaping must stay unchanged", input, escaped);
    }

    @Test
    public void testJsonEscapeString_EmptyString() {
        String escaped = JsonEscapeUtil.jsonEscapeString("");
        assertEquals("Empty string must stay empty", "", escaped);
    }

    @Test
    public void testJsonEscapeString_NullInput() {
        try {
            JsonEscapeUtil.jsonEscapeString(null);
            fail("Calling jsonEscapeString with null should throw NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testJsonEscapeString_ObligatoryEscapes() {
        // characters that have explicit escape codes
        String input = "\"\\/\\\""; // includes double‑quote, forward slash, backslash, double‑quote again
        // Build expected result using known escape sequences
        String expected = "\\\"\\\\/\\\\\\\"";
        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("Obligatory escape characters must be escaped correctly", expected, escaped);
    }

    @Test
    public void testJsonEscapeString_ControlCharacters() {
        // control characters below 0x20, including the ones with special short forms
        char[] controlChars = new char[] {
                0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06,
                0x07, 0x08, // \b
                0x09, // \t
                0x0A, // \n
                0x0B,
                0x0C, // \f
                0x0D, // \r
                0x0E, 0x0F,
                0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17,
                0x18, 0x19, 0x1A, 0x1B, 0x1C, 0x1D, 0x1E, 0x1F
        };
        StringBuilder sb = new StringBuilder();
        for (char c : controlChars) {
            sb.append(c);
        }
        String input = sb.toString();

        // Build expected escape string manually
        StringBuilder expectedSb = new StringBuilder();
        for (char c : controlChars) {
            String esc = JsonEscapeUtil.getObligatoryEscapeCode(c);
            if (esc != null) {
                expectedSb.append(esc);
            } else {
                // should never happen for control chars because getObligatoryEscapeCode returns a value for all <32
                expectedSb.append("\\u00").append(String.format("%02X", (int) c));
            }
        }
        String expected = expectedSb.toString();

        String actual = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("All control characters must be escaped according to the spec", expected, actual);
    }

    // ------------------------------------------------------------------------
    //  Tests for package‑private getObligatoryEscapeCode
    // ------------------------------------------------------------------------

    @Test
    public void testGetObligatoryEscapeCode_SpecialChars() {
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('/'));
        assertEquals("\\\\", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
    }

    @Test
    public void testGetObligatoryEscapeCode_ControlChars_ShortForms() {
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));
    }

    @Test
    public void testGetObligatoryEscapeCode_ControlChars_Other() {
        // Choose a control char that is not one of the short forms, e.g., 0x01
        String esc = JsonEscapeUtil.getObligatoryEscapeCode('\u0001');
        assertNotNull("Control char < 0x20 must have an escape code", esc);
        assertThat(esc, matchesPattern("\\\\u00[0-9A-F]{2}"));
    }

    @Test
    public void testGetObligatoryEscapeCode_NoEscapeNeeded() {
        char[] chars = new char[] { 'a', 'Z', '0', '9', ' ', '~', '\u007F' };
        for (char c : chars) {
            assertNull("Character '" + c + "' should not be escaped", JsonEscapeUtil.getObligatoryEscapeCode(c));
        }
    }

    // ------------------------------------------------------------------------
    //  Tests for private _computeEscapeCodeBelowASCII32 (via reflection)
    // ------------------------------------------------------------------------

    private String invokeComputeEscapeCodeBelowASCII32(char c) throws Exception {
        Method m = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        m.setAccessible(true);
        return (String) m.invoke(null, c);
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_ValidValues() throws Exception {
        // Test a few representative values
        char[] testChars = new char[] { 0x00, 0x01, 0x0A, 0x1F };
        for (char c : testChars) {
            // For characters that have a short form, the private method is *not* used by the class,
            // but it should still return the generic \u00XX representation.
            String expected = String.format("\\u00%02X", (int) c);
            String actual = invokeComputeEscapeCodeBelowASCII32(c);
            assertEquals("Computed escape code for char " + Integer.toHexString(c), expected, actual);
        }
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_IllegalArgument() throws Exception {
        Method m = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        m.setAccessible(true);
        try {
            m.invoke(null, (char) 33); // 33 > 32, should trigger exception
            fail("Expected IllegalArgumentException for input >= 32");
        } catch (InvocationTargetException ite) {
            assertTrue("Cause must be IllegalArgumentException", ite.getCause() instanceof IllegalArgumentException);
            assertEquals("input must be less than 32", ite.getCause().getMessage());
        }
    }

    // ------------------------------------------------------------------------
    //  Integration style test: jsonEscapeString should use the same logic as the
    //  individual helpers, therefore we compare results for a large random string.
    // ------------------------------------------------------------------------

    @Test
    public void testJsonEscapeString_ConsistencyWithHelpers() {
        StringBuilder inputBuilder = new StringBuilder();
        StringBuilder expectedBuilder = new StringBuilder();

        // Build a string containing a mixture of characters:
        // - normal ASCII letters
        // - obligatory escaped characters
        // - control characters (both short‑form and generic)
        // - some Unicode characters > 0x7F
        char[] sample = new char[] {
                'A', 'b', ' ', '"', '/', '\\',
                '\b', '\t', '\n', '\f', '\r',
                '\u0001', '\u0012', // generic control chars
                '\u00A9', '\u20AC', // non‑ASCII characters that should stay unchanged
        };
        for (char c : sample) {
            inputBuilder.append(c);
            String esc = JsonEscapeUtil.getObligatoryEscapeCode(c);
            if (esc != null) {
                expectedBuilder.append(esc);
            } else {
                expectedBuilder.append(c);
            }
        }

        String input = inputBuilder.toString();
        String expected = expectedBuilder.toString();

        assertEquals("jsonEscapeString must produce the same result as manual helper processing",
                expected, JsonEscapeUtil.jsonEscapeString(input));
    }
}
