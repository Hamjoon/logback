package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonEscapeUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API: {@code jsonEscapeString(String)}</li>
 *   <li>Package‑private helper: {@code getObligatoryEscapeCode(char)}</li>
 *   <li>Private utility: {@code _computeEscapeCodeBelowASCII32(char)}</li>
 *   <li>Static initialisation of {@code ESCAPE_CODES}</li>
 *   <li>Edge‑cases such as control characters, quotation mark, backslash,
 *       forward slash, empty and {@code null} input, and illegal arguments.</li>
 * </ul>
 */
public class JsonEscapeUtilTest {

    // -----------------------------------------------------------------------
    // 1.  Public method signature extraction (informational, not a test)
    // -----------------------------------------------------------------------
    // public static String jsonEscapeString(String input)

    // -----------------------------------------------------------------------
    // 2.  Basic functionality tests for jsonEscapeString
    // -----------------------------------------------------------------------

    @Test
    public void testJsonEscapeString_EmptyString() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }

    @Test(expected = NullPointerException.class)
    public void testJsonEscapeString_NullInput() {
        // The implementation does not guard against null, so a NPE is expected.
        JsonEscapeUtil.jsonEscapeString(null);
    }

    @Test
    public void testJsonEscapeString_NoEscapesNeeded() {
        String plain = "Hello, World!";
        assertEquals(plain, JsonEscapeUtil.jsonEscapeString(plain));
    }

    @Test
    public void testJsonEscapeString_ObligatoryEscapes() {
        // Input contains: double quote, backslash, control chars (tab, line feed, backspace)
        String input = "Quote:\" Backslash:\\ Tab:\t LF:\n BS:\b";
        // Expected:
        //   " -> \"
        //   \ -> \/
        //   \t -> \t
        //   \n -> \n
        //   \b -> \b
        String expected = "Quote:\\\" Backslash:\\/ Tab:\\t LF:\\n BS:\\b";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_AllControlCharacters() {
        StringBuilder sb = new StringBuilder();
        StringBuilder expected = new StringBuilder();
        for (char c = 0; c < 32; c++) {
            sb.append(c);
            String esc = JsonEscapeUtil.getObligatoryEscapeCode(c);
            // esc may be null for characters that are not escaped (should never happen for <32)
            expected.append(esc);
        }
        assertEquals(expected.toString(), JsonEscapeUtil.jsonEscapeString(sb.toString()));
    }

    // -----------------------------------------------------------------------
    // 3.  Tests for getObligatoryEscapeCode (package‑private)
    // -----------------------------------------------------------------------

    @Test
    public void testGetObligatoryEscapeCode_StandardEscapes() {
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode('\b'));
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode('\n'));
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode('\f'));
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode('\r'));
    }

    @Test
    public void testGetObligatoryEscapeCode_QuotationAndBackslash() {
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\'));
    }

    @Test
    public void testGetObligatoryEscapeCode_UnescapedCharacters() {
        // Space (0x20) is not escaped
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode(' '));
        // Tilde (0x7E) is not escaped
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('~'));
    }

    @Test
    public void testGetObligatoryEscapeCode_OtherControlChars() {
        // 0x01 should be escaped as \u0001
        assertEquals("\\u0001", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x01));
        // 0x1F should be escaped as \u001F
        assertEquals("\\u001F", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x1F));
    }

    // -----------------------------------------------------------------------
    // 4.  Tests for the private method _computeEscapeCodeBelowASCII32
    // -----------------------------------------------------------------------

    private String invokeComputeEscapeCode(char c) throws Exception {
        Method m = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        m.setAccessible(true);
        return (String) m.invoke(null, c);
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_ValidValues() throws Exception {
        // Verify a few representative values
        assertEquals("\\u0000", invokeComputeEscapeCode((char) 0x00));
        assertEquals("\\u0005", invokeComputeEscapeCode((char) 0x05));
        assertEquals("\\u0010", invokeComputeEscapeCode((char) 0x10));
        assertEquals("\\u001F", invokeComputeEscapeCode((char) 0x1F));
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_InvalidValueThrows() throws Exception {
        try {
            invokeComputeEscapeCode((char) 0x20); // 32, not allowed
            fail("Expected IllegalArgumentException for input >= 32");
        } catch (Exception e) {
            // The reflection invocation wraps the original exception in an InvocationTargetException
            Throwable cause = e.getCause();
            assertTrue(cause instanceof IllegalArgumentException);
            assertEquals("input must be less than 32", cause.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // 5.  Validation that static ESCAPE_CODES array is correctly populated
    // -----------------------------------------------------------------------

    @Test
    public void testEscapeCodesArray_InitialisationConsistency() throws Exception {
        // For each value < 32, the public helper must return the same string
        // as the private compute method, except for the five special cases.
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            String viaHelper = JsonEscapeUtil.getObligatoryEscapeCode(c);
            String expected;
            switch (c) {
                case 0x08: expected = "\\b"; break;
                case 0x09: expected = "\\t"; break;
                case 0x0A: expected = "\\n"; break;
                case 0x0C: expected = "\\f"; break;
                case 0x0D: expected = "\\r"; break;
                default:
                    expected = invokeComputeEscapeCode(c);
            }
            assertEquals("Mismatch for char code " + (int) c, expected, viaHelper);
        }
    }
}
