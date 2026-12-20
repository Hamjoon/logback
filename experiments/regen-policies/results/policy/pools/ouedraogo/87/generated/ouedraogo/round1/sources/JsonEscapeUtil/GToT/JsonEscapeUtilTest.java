package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class JsonEscapeUtilTest {

    /* -----------------------------------------------------------------------
     * Public methods of JsonEscapeUtil (extracted from source)
     * -----------------------------------------------------------------------
     * 1. static String getObligatoryEscapeCode(char c)
     * 2. static public String jsonEscapeString(String input)
     * -----------------------------------------------------------------------
     */

    /*** Basic tests for getObligatoryEscapeCode ***/

    @Test
    public void testGetObligatoryEscapeCode_ControlCharacters_Specific() {
        // Backspace
        assertEquals("\\b", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x08));
        // Tab
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x09));
        // Line feed
        assertEquals("\\n", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x0A));
        // Form feed
        assertEquals("\\f", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x0C));
        // Carriage return
        assertEquals("\\r", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x0D));
    }

    @Test
    public void testGetObligatoryEscapeCode_ControlCharacters_Other() {
        // Example of a control character that is not one of the special ones
        // 0x01 should be escaped as \u0001
        assertEquals("\\u0001", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x01));
        // 0x1F should be escaped as \u001F
        assertEquals("\\u001F", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x1F));
    }

    @Test
    public void testGetObligatoryEscapeCode_QuotationMarkAndBackslash() {
        // Double quote
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x22));
        // Backslash (the util decides to escape it as \/)
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode((char) 0x5C));
    }

    @Test
    public void testGetObligatoryEscapeCode_NoEscapeNeeded() {
        // Regular printable character should return null
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('z'));
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('0'));
    }

    /*** Basic tests for jsonEscapeString ***/

    @Test
    public void testJsonEscapeString_SimpleMixedContent() {
        String input = "Hello \"World\"!\nTab\tBackspace\b";
        // Expected: quotes escaped, newline, tab and backspace escaped, other chars unchanged
        String expected = "Hello \\\"World\\\"!\\nTab\\tBackspace\\b";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_AllControlCharacters() {
        StringBuilder inputBuilder = new StringBuilder();
        StringBuilder expectedBuilder = new StringBuilder();
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            inputBuilder.append(c);
            expectedBuilder.append(JsonEscapeUtil.getObligatoryEscapeCode(c));
        }
        assertEquals(expectedBuilder.toString(),
                JsonEscapeUtil.jsonEscapeString(inputBuilder.toString()));
    }

    @Test
    public void testJsonEscapeString_WithBackslashAndQuote() {
        String input = "Path\\to\\\"file\"";
        // Backslash should become \/ and quote should become \"
        String expected = "Path\\/to\\/\\" + "\"file\\\"";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    public void testJsonEscapeString_NonAsciiCharacters() {
        // Characters outside the ASCII range should be left untouched
        String input = "éß漢字";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test(expected = NullPointerException.class)
    public void testJsonEscapeString_NullInput() {
        JsonEscapeUtil.jsonEscapeString(null);
    }

    /*** Edge‑case / exception tests for the private helper _computeEscapeCodeBelowASCII32 ***/

    @Test
    public void testComputeEscapeCodeBelowASCII32_Valid() throws Exception {
        Method method = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        method.setAccessible(true);
        // Test a few valid inputs
        assertEquals("\\u0000", method.invoke(null, (char) 0x00));
        assertEquals("\\u0005", method.invoke(null, (char) 0x05));
        assertEquals("\\u0010", method.invoke(null, (char) 0x10));
    }

    @Test
    public void testComputeEscapeCodeBelowASCII32_InvalidArgument() throws Exception {
        Method method = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        method.setAccessible(true);
        try {
            method.invoke(null, (char) 0x21); // 33 decimal, greater than 32
            fail("Expected IllegalArgumentException");
        } catch (Exception e) {
            // InvocationTargetException wraps the actual exception
            Throwable cause = e.getCause();
            assertTrue(cause instanceof IllegalArgumentException);
            assertEquals("input must be less than 32", cause.getMessage());
        }
    }

    /*** Additional sanity checks that ensure the static initializer populated ESCAPE_CODES correctly ***/

    @Test
    public void testEscapeCodesArray_IsFullyInitialized() {
        for (int i = 0; i < JsonEscapeUtil.ESCAPE_CODES_COUNT; i++) {
            String code = JsonEscapeUtil.ESCAPE_CODES[i];
            assertNotNull("ESCAPE_CODES[" + i + "] should not be null", code);
            // All entries must start with backslash
            assertTrue("ESCAPE_CODES[" + i + "] must start with '\\'", code.startsWith("\\"));
        }
    }
}
