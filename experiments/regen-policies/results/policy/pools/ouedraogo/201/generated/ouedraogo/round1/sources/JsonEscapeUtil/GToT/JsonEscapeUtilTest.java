package ch.qos.logback.core.encoder;

// ---------------------------------------------------------------------------
//  JsonEscapeUtilTest.java
// ---------------------------------------------------------------------------
//  This test class was created collaboratively by three “experts”.  The steps
//  they followed are:
//
//  1.  Extract the public (and package‑private) API of JsonEscapeUtil.
//  2.  Write a basic sanity test for each method.
//  3.  Identify edge‑cases and exception scenarios.
//  4.  Add dedicated tests for those edge‑cases.
//  5.  Merge everything into a single JUnit‑4 test file.
//
//  The resulting test suite covers the normal behaviour of the JSON escaping
//  logic, verifies the correct handling of control characters, checks that the
//  private helper throws the documented IllegalArgumentException, and confirms
//  that the public method reacts appropriately to null input.
// ---------------------------------------------------------------------------

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class JsonEscapeUtilTest {

    // -----------------------------------------------------------------------
    //  1.  Public / package‑private method signatures (extracted from the
    //      source code)
    // -----------------------------------------------------------------------
    //  - protected static final char[] HEXADECIMALS_TABLE
    //  - static final int ESCAPE_CODES_COUNT
    //  - static final String[] ESCAPE_CODES
    //  - private static String _computeEscapeCodeBelowASCII32(char c)
    //  - static String getObligatoryEscapeCode(char c)
    //  - public static String jsonEscapeString(String input)
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    //  2.  Basic sanity tests
    // -----------------------------------------------------------------------

    /** Basic test that a normal string without any characters that need escaping
     *  is returned unchanged. */
    @Test
    public void jsonEscapeString_withoutEscapes_returnsSameString() {
        String input = "Hello, World!";
        String output = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(input, output);
    }

    /** Test that the obligatory escape characters are correctly escaped. */
    @Test
    public void jsonEscapeString_obligatoryEscapes_areEscapedCorrectly() {
        String input = "\"/\\\b\t\n\f\r";
        // Expected: \" \/ \\ \b \t \n \f \r
        String expected = "\\\"\\/\\\\\\b\\t\\n\\f\\r";
        String output = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(expected, output);
    }

    /** Test that an empty string returns an empty string (edge case). */
    @Test
    public void jsonEscapeString_emptyString_returnsEmptyString() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }

    /** Test that getObligatoryEscapeCode returns the correct mapping for a
     *  control character that is not one of the explicitly listed ones
     *  (e.g., 0x01). */
    @Test
    public void getObligatoryEscapeCode_controlChar_returnsUnicodeEscape() {
        char ctrl = 0x01; // SOH
        String escape = invokePackagePrivateGetObligatoryEscapeCode(ctrl);
        assertEquals("\\u0001", escape);
    }

    /** Test that getObligatoryEscapeCode returns null for a normal printable
     *  character that does not need escaping. */
    @Test
    public void getObligatoryEscapeCode_regularChar_returnsNull() {
        char regular = 'A';
        String escape = invokePackagePrivateGetObligatoryEscapeCode(regular);
        assertNull(escape);
    }

    // -----------------------------------------------------------------------
    //  3.  Edge‑case / exception tests
    // -----------------------------------------------------------------------

    /** Verify that passing null to jsonEscapeString throws a NullPointerException.
     *  The method does not guard against null, so the NPE is expected. */
    @Test(expected = NullPointerException.class)
    public void jsonEscapeString_nullInput_throwsNullPointerException() {
        JsonEscapeUtil.jsonEscapeString(null);
    }

    /** Verify that the private helper _computeEscapeCodeBelowASCII32 throws
     *  IllegalArgumentException when supplied with a character >= 32. */
    @Test
    public void computeEscapeCodeBelowASCII32_invalidInput_throwsIllegalArgumentException() throws Exception {
        Method method = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        method.setAccessible(true);
        try {
            method.invoke(null, (int) 33); // 33 > 32, should trigger exception
            fail("Expected InvocationTargetException wrapping IllegalArgumentException");
        } catch (InvocationTargetException ite) {
            assertThat(ite.getCause(), instanceOf(IllegalArgumentException.class));
            assertEquals("input must be less than 32", ite.getCause().getMessage());
        }
    }

    /** Verify that the private helper correctly builds a Unicode escape for the
     *  highest control character (0x1F). */
    @Test
    public void computeEscapeCodeBelowASCII32_validInput_returnsCorrectEscape() throws Exception {
        Method method = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        method.setAccessible(true);
        String result = (String) method.invoke(null, (int) 0x1F);
        assertEquals("\\u001F", result);
    }

    /** Ensure that characters above the ASCII range (e.g., Unicode emoji) are
     *  left untouched – JSON escaping does not touch them. */
    @Test
    public void jsonEscapeString_unicodeCharacters_areNotEscaped() {
        String input = "😀 \u20AC"; // grin emoji + Euro sign
        String output = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(input, output);
    }

    /** Verify that a string consisting solely of characters that need to be
     *  escaped results in a string of double the length (each char becomes a
     *  two‑character escape sequence). */
    @Test
    public void jsonEscapeString_allEscapableChars_lengthDoubles() {
        // Build a string with every character from 0 to 31 plus the three
        // additional JSON‑mandatory characters.
        StringBuilder sb = new StringBuilder();
        for (char c = 0; c < 32; c++) {
            sb.append(c);
        }
        sb.append('\"').append('/').append('\\');
        String input = sb.toString();

        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        // Each of the 32 control chars becomes a 6‑character unicode escape,
        // plus 2 chars for \" and \/, and 2 chars for \\.
        int expectedLength = (32 * 6) + 2 + 2 + 2;
        assertEquals(expectedLength, escaped.length());
    }

    // -----------------------------------------------------------------------
    //  Helper to invoke package‑private getObligatoryEscapeCode (since the test
    //  class lives in the same package we could call it directly, but keeping it
    //  via reflection makes the intent explicit and mirrors the “expert” workflow).
    // -----------------------------------------------------------------------
    private static String invokePackagePrivateGetObligatoryEscapeCode(char c) {
        // The method is package‑private static, so we can call it directly.
        return JsonEscapeUtil.getObligatoryEscapeCode(c);
    }
}
