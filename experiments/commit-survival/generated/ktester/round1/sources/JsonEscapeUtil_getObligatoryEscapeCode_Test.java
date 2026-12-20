package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonEscapeUtil_getObligatoryEscapeCode_Test {

    /**
     * Retrieves the {@code ESCAPE_CODES} static field via reflection.
     */
    private static String[] getEscapeCodesArray() throws Exception {
        Field f = JsonEscapeUtil.class.getDeclaredField("ESCAPE_CODES");
        f.setAccessible(true);
        return (String[]) f.get(null);
    }

    /**
     * Replaces the {@code ESCAPE_CODES} static field with the supplied array.
     */
    private static void setEscapeCodesArray(String[] newArray) throws Exception {
        Field f = JsonEscapeUtil.class.getDeclaredField("ESCAPE_CODES");
        f.setAccessible(true);
        f.set(null, newArray);
    }

    /**
     * Sets a single entry in the {@code ESCAPE_CODES} array (creates a fresh array if necessary).
     */
    private static void setEscapeCode(int index, String value) throws Exception {
        String[] arr = getEscapeCodesArray();
        if (arr == null) {
            arr = new String[JsonEscapeUtil.ESCAPE_CODES_COUNT];
            setEscapeCodesArray(arr);
        }
        arr[index] = value;
    }

    /**
     * Provides a mixed collection of inputs:
     * <ul>
     *   <li>Control characters with a pre‑populated entry in {@code ESCAPE_CODES}.</li>
     *   <li>Control characters without an entry (expected {@code null}).</li>
     *   <li>Special JSON characters (double‑quote and backslash).</li>
     *   <li>Regular printable characters that should not be escaped.</li>
     * </ul>
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// Control characters – we will set the ESCAPE_CODES entry inside the test
        // ESCAPE_CODES[5] = "\u0005"
        Arguments.of((char) 0x0005, "\\u0005"), // ESCAPE_CODES[0] stays null
        Arguments.of((char) 0x0000, null), // Special JSON characters
        // double quote
        Arguments.of((char) 0x22, "\\\""), // backslash (as per current implementation)
        Arguments.of((char) 0x5c, "\\/"), // Printable characters – no escaping
        Arguments.of('A', null), Arguments.of(' ', null), // DEL character
        Arguments.of((char) 0x7F, null));
    }

    /**
     * Additional control‑character cases where the ESCAPE_CODES entries are set
     * to common JSON escape sequences.
     */
    private static Stream<Arguments> additionalCases() {
        return Stream.of(// newline (code 10)
        Arguments.of('\n', "\\n"), Arguments.of((char) 0x0001, "\\u0001"), // carriage return (code 13)
        Arguments.of('\r', "\\r"), // DEL – not a control character (<32)
        Arguments.of((char) 0x007F, null), // Euro sign – non‑ASCII printable
        Arguments.of('€', null), // High surrogate
        Arguments.of('\uD800', null), // Low surrogate
        Arguments.of('\uDC00', null));
    }

    /**
     * Verify that control characters (code points < 32) return the
     * corresponding entry from {@link JsonEscapeUtil#ESCAPE_CODES}.
     */
    @Test
    void shouldReturnEscapeCodeForControlCharacters() {
        // a representative subset of control characters
        int[] controlCodes = { // start of heading
        0x01, // enquiry
        0x05, // backspace
        0x08, // horizontal tab
        0x09, // line feed
        0x0A, // vertical tab
        0x0B, // form feed
        0x0C, // carriage return
        0x0D, // shift out
        0x0E, // substitute
        0x1A };
        for (int code : controlCodes) {
            char c = (char) code;
            String expected = JsonEscapeUtil.ESCAPE_CODES[code];
            String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
            assertEquals(expected, actual, () -> "Unexpected escape code for control character 0x" + Integer.toHexString(code));
        }
    }

    /**
     * Verify that the double‑quote character (0x22) is escaped as \".
     */
    @Test
    void shouldEscapeDoubleQuote() {
        char quote = 0x22;
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode(quote));
    }

    /**
     * Verify that the backslash character (0x5c) is escaped as \/ (as defined in the
     * current implementation).
     */
    @Test
    void shouldEscapeBackslash() {
        char backslash = 0x5c;
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode(backslash));
    }

    /**
     * Characters that do not require escaping should result in {@code null}.
     */
    @Test
    void shouldReturnNullForNonEscapedCharacters() {
        char[] nonEscaped = { // regular letter
        'a', // space (0x20)
        ' ', // DEL, > 0x1F and not a special JSON char
        (char) 0x7F };
        for (char c : nonEscaped) {
            assertNull(JsonEscapeUtil.getObligatoryEscapeCode(c), () -> "Expected null for character '" + c + "' (0x" + Integer.toHexString(c) + ")");
        }
    }

    @ParameterizedTest(name = "[{index}] char=\\u{0}")
    @MethodSource("normalCases")
    void shouldReturnExpectedEscapeCode(char c, String expected) throws Exception {
        // If the character is a control character (<32) and we expect a non‑null result,
        // populate the corresponding entry in ESCAPE_CODES via reflection.
        if (c < 32 && expected != null) {
            setEscapeCode(c, expected);
        }
        String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
        if (expected == null) {
            assertNull(actual, () -> "Expected null for character '\\u" + Integer.toHexString(c) + "'");
        } else {
            assertEquals(expected, actual, () -> "Unexpected escape code for character '\\u" + Integer.toHexString(c) + "'");
        }
        // Clean‑up: reset the entry we may have set so that other tests are not polluted.
        if (c < 32 && expected != null) {
            setEscapeCode(c, null);
        }
    }

    @ParameterizedTest(name = "[{index}] char=\\u{0}")
    @MethodSource("additionalCases")
    void shouldHandleAdditionalControlCharacters(char c, String expected) throws Exception {
        // Populate ESCAPE_CODES for control characters where an expected value is defined.
        if (c < 32 && expected != null) {
            setEscapeCode(c, expected);
        }
        String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
        if (expected == null) {
            assertNull(actual, () -> "Expected null for character '\\u" + Integer.toHexString(c) + "'");
        } else {
            assertEquals(expected, actual, () -> "Unexpected escape code for character '\\u" + Integer.toHexString(c) + "'");
        }
        // Reset any modifications.
        if (c < 32 && expected != null) {
            setEscapeCode(c, null);
        }
    }

    @Test
    void shouldThrowNullPointerExceptionWhenEscapeCodesArrayIsNull() throws Exception {
        // Preserve the original array so we can restore it after the test.
        String[] original = getEscapeCodesArray();
        try {
            // Set the static field to null.
            setEscapeCodesArray(null);
            // The method will attempt to read ESCAPE_CODES[1] and should throw NPE.
            assertThrows(NullPointerException.class, () -> JsonEscapeUtil.getObligatoryEscapeCode('\u0001'), "Expected NullPointerException when ESCAPE_CODES is null");
        } finally {
            // Restore the original array to avoid side‑effects on other tests.
            setEscapeCodesArray(original);
        }
    }

    @Test
    void shouldThrowArrayIndexOutOfBoundsExceptionWhenEscapeCodesArrayIsTooSmall() throws Exception {
        // Preserve the original array for later restoration.
        String[] original = getEscapeCodesArray();
        try {
            // Replace with a smaller array (length 10).
            setEscapeCodesArray(new String[10]);
            // Character code 0x000F (15) is < 32, so the method will try to access index 15.
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> JsonEscapeUtil.getObligatoryEscapeCode('\u000F'), "Expected ArrayIndexOutOfBoundsException when ESCAPE_CODES length < character code");
        } finally {
            // Restore the original array.
            setEscapeCodesArray(original);
        }
    }
}
