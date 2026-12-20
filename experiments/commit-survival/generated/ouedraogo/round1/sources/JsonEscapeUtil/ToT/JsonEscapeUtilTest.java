package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.JsonEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonEscapeUtil}.
 *
 * <p>The suite is written from the perspective of three independent experts,
 * each contributing one test per public (or package‑private) method.  The
 * resulting file contains a full set of typical, edge‑case and error‑scenario
 * tests, exercising the static initializer, the private helper method,
 * {@code getObligatoryEscapeCode} and {@code jsonEscapeString}.</p>
 */
public class JsonEscapeUtilTest {

    /**
     * Expert 1 – verifies the private helper that builds a Unicode escape for
     * control characters below ASCII 32.
     *
     * The method is accessed via reflection because it is private.  Both a
     * normal case (e.g. 0x01 → "\u0001") and the illegal‑argument case (input
     * >= 32) are tested.
     */
    @Test
    public void test_computeEscapeCodeBelowASCII32_validAndInvalid() throws Exception {
        // Obtain the private static method
        Method m = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        m.setAccessible(true);

        // Valid case: 0x01 → "\u0001"
        char input = 0x01;
        String expected = "\\u0001";
        String actual = (String) m.invoke(null, input);
        assertEquals("Escape code for 0x01 is incorrect", expected, actual);

        // Valid case: 0x1F → "\u001F"
        input = 0x1F;
        expected = "\\u001F";
        actual = (String) m.invoke(null, input);
        assertEquals("Escape code for 0x1F is incorrect", expected, actual);

        // Invalid case: input >= 32 should throw IllegalArgumentException
        try {
            m.invoke(null, (char) 0x20); // 32 decimal
            fail("Expected IllegalArgumentException for input >= 32");
        } catch (InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalArgumentException);
            assertEquals("input must be less than 32", ite.getCause().getMessage());
        }
    }

    /**
     * Expert 2 – checks that the static initializer correctly populates the
     * {@code ESCAPE_CODES} array for all 32 control characters.
     *
     * Known escape sequences are verified explicitly; the rest are compared
     * against the result of the private helper (which we already exercised
     * above, but using it here guarantees consistency).
     */
    @Test
    public void test_escapeCodesArrayInitializedCorrectly() throws Exception {
        // Access the package‑private ESCAPE_CODES array via reflection
        java.lang.reflect.Field field = JsonEscapeUtil.class.getDeclaredField("ESCAPE_CODES");
        field.setAccessible(true);
        String[] escapeCodes = (String[]) field.get(null);
        assertNotNull("ESCAPE_CODES should be initialized", escapeCodes);
        assertEquals("ESCAPE_CODES length must be 32", JsonEscapeUtil.ESCAPE_CODES_COUNT, escapeCodes.length);

        // Known mappings
        assertEquals("\\b", escapeCodes[0x08]);
        assertEquals("\\t", escapeCodes[0x09]);
        assertEquals("\\n", escapeCodes[0x0A]);
        assertEquals("\\f", escapeCodes[0x0C]);
        assertEquals("\\r", escapeCodes[0x0D]);

        // Use reflection to call the private helper for comparison
        Method helper = JsonEscapeUtil.class.getDeclaredMethod("_computeEscapeCodeBelowASCII32", char.class);
        helper.setAccessible(true);

        // Verify the remaining entries (those not covered above)
        for (int i = 0; i < JsonEscapeUtil.ESCAPE_CODES_COUNT; i++) {
            if (i == 0x08 || i == 0x09 || i == 0x0A || i == 0x0C || i == 0x0D) {
                continue; // already checked
            }
            String expected = (String) helper.invoke(null, (char) i);
            assertEquals("Mismatch at ESCAPE_CODES[" + i + "]", expected, escapeCodes[i]);
        }
    }

    /**
     * Expert 3 – validates the public (package‑private) API:
     * <ul>
     *   <li>{@code getObligatoryEscapeCode}</li>
     *   <li>{@code jsonEscapeString}</li>
     * </ul>
     *
     * The tests cover normal characters, characters that must be escaped,
     * control characters, empty strings and null handling.
     */
    @Test
    public void test_getObligatoryEscapeCode_and_jsonEscapeString() {
        // ---- getObligatoryEscapeCode ----
        // Control character (tab)
        assertEquals("\\t", JsonEscapeUtil.getObligatoryEscapeCode('\t'));

        // Double quote
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'));

        // Backslash (note: per RFC, backslash is escaped as \\/ in this util)
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('\\'));

        // Regular printable character should return null
        assertNull(JsonEscapeUtil.getObligatoryEscapeCode('A'));

        // ---- jsonEscapeString ----
        // Simple string without any characters needing escape
        String plain = "Hello World!";
        assertEquals(plain, JsonEscapeUtil.jsonEscapeString(plain));

        // String containing a mix of characters that require escaping
        String mixed = "Quote:\" Backslash:\\ Tab:\t NewLine:\n Control:\u0001 End";
        String expectedMixed =
                "Quote:\\\" Backslash:\\/ Tab:\\t NewLine:\\n Control:\\u0001 End";
        assertEquals(expectedMixed, JsonEscapeUtil.jsonEscapeString(mixed));

        // Empty string
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));

        // String with all control characters 0‑31
        StringBuilder sbAllControls = new StringBuilder();
        StringBuilder sbEscaped = new StringBuilder();
        for (char c = 0; c < 32; c++) {
            sbAllControls.append(c);
            String esc = JsonEscapeUtil.getObligatoryEscapeCode(c);
            sbEscaped.append(esc != null ? esc : c);
        }
        assertEquals(sbEscaped.toString(), JsonEscapeUtil.jsonEscapeString(sbAllControls.toString()));

        // Null input should throw NullPointerException (as per implementation)
        try {
            JsonEscapeUtil.jsonEscapeString(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /**
     * Additional sanity check: verify that characters above the ASCII range are
     * left untouched (they are not required to be escaped by this util).
     */
    @Test
    public void test_jsonEscapeString_nonAsciiCharacters() {
        // Emoji (represented by surrogate pair)
        String emoji = "\uD83D\uDE00"; // 😀
        assertEquals(emoji, JsonEscapeUtil.jsonEscapeString(emoji));

        // Latin‑1 Supplement character
        String latin = "Café";
        assertEquals(latin, JsonEscapeUtil.jsonEscapeString(latin));
    }
}
