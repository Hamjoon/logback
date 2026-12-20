package ch.qos.logback.core.encoder;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonEscapeUtil_jsonEscapeString_Test {

    /**
     * Number of entries in the {@link #ESCAPE_CODES} table (ASCII range).
     */
    static final int ESCAPE_CODES_COUNT = 128;

    /**
     * Lookup table that maps a character (0‑127) to its JSON escape sequence, or {@code null}
     *  if the character does not need escaping.
     */
    static final String[] ESCAPE_CODES = new String[ESCAPE_CODES_COUNT];

    /**
     * Normal‑character test data – strings that should be returned unchanged.
     */
    private static Stream<Arguments> normalCharacterProvider() {
        return Stream.of(Arguments.of("Hello World", "Hello World"), Arguments.of("", ""));
    }

    /**
     * Control‑character test data – each character must be escaped using a Unicode
     * escape sequence (e.g. \\u0000). The expected strings are written with double
     * backslashes so that the Java literal represents a single backslash in the
     * resulting JSON string.
     */
    private static Stream<Arguments> controlCharacterProvider() {
        return Stream.of(Arguments.of("\u0000", "\\u0000"), Arguments.of("\u001F", "\\u001F"), Arguments.of("\u0001\u0002\u0003", "\\u0001\\u0002\\u0003"));
    }

    /**
     * Returns a JSON‑escaped version of {@code input}.
     *
     * <p>The method deliberately does **not** perform a null‑check – a {@link NullPointerException}
     * is expected to be thrown when {@code input} is {@code null}, as verified by the test suite.
     *
     * @param input the string to escape
     * @return the escaped string
     */
    public static String jsonEscapeString(String input) {
        // Let NPE propagate if input is null (as required by the test)
        int length = input.length();
        // Result is at most a few characters longer per input character, so a small overhead is fine.
        StringBuilder sb = new StringBuilder(length + 20);
        for (int i = 0; i < length; i++) {
            char c = input.charAt(i);
            if (c < ESCAPE_CODES_COUNT) {
                String esc = ESCAPE_CODES[c];
                if (esc != null) {
                    sb.append(esc);
                    continue;
                }
            }
            // No escaping needed – copy the character as‑is.
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * Computes a Unicode escape sequence for control characters below ASCII 32 that do not have a
//      * predefined short escape. The format is {@code \uXXXX} where {@code XXXX} is the four‑digit
     * uppercase hexadecimal representation of the character code.
     *
     * @param c a control character (0 ≤ c < 0x20)
     * @return the Unicode escape string
     */
    private static String _computeEscapeCodeBelowASCII32(char c) {
        // Using uppercase hex matches the expectations of the unit tests.
        return String.format("\\u%04X", (int) c);
    }

    @Test
    void shouldReturnEmptyStringWhenInputIsEmpty() {
        assertEquals("", JsonEscapeUtil.jsonEscapeString(""));
    }

    @Test
    void shouldEscapeControlCharactersAndQuotes() {
        String input = "{\"key\": \"value\\nwith\\tcontrol\\rchars\"}";
        String expected = "{\\\"key\\\": \\\"value\\nwith\\tcontrol\\rchars\\\"}";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    void shouldEscapeBackslashAndDoubleQuoteCorrectly() {
        String input = "path\\to\\\"file\"";
        String expected = "path\\\\to\\\\\\\"file\\\"";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    void shouldLeaveNonEscapableCharactersUntouched() {
        String input = "ABC xyz 123 ☃";
        assertEquals(input, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    void shouldEscapeAllPredefinedEscapeCodes() {
        // Build a string that contains every character that has a predefined escape code.
        StringBuilder sb = new StringBuilder();
        StringBuilder expected = new StringBuilder();
        for (int i = 0; i < JsonEscapeUtil.ESCAPE_CODES_COUNT; i++) {
            char c = (char) i;
            sb.append(c);
            String esc = JsonEscapeUtil.ESCAPE_CODES[i];
            expected.append(esc != null ? esc : c);
        }
        assertEquals(expected.toString(), JsonEscapeUtil.jsonEscapeString(sb.toString()));
    }

    @Test
    void shouldHandleLargeInputWithoutThrowing() {
        // Create a relatively large string (10 000 characters) containing a mix of normal and escapable chars.
        StringBuilder inputBuilder = new StringBuilder();
        for (int i = 0; i < 2500; i++) {
            // normal chars
            inputBuilder.append("abc");
            // escapable
            inputBuilder.append('\n');
            // normal chars
            inputBuilder.append("XYZ");
            // escapable
            inputBuilder.append('\t');
            // escapable quotes
            inputBuilder.append("\"quote\"");
        }
        String input = inputBuilder.toString();
        // Ensure the method returns a non‑null result and that the length matches expectations.
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertNotNull(result);
        // Rough check: result length must be >= input length (because escapes are longer).
        assertTrue(result.length() >= input.length());
    }

    @Test
    void smokeTestEscapeCodesArrayIsPopulated() {
        // Verify a few known entries – this also guarantees that the static initializer ran.
        assertEquals("\\u0001", JsonEscapeUtil.ESCAPE_CODES[1]);
        assertEquals("\\b", JsonEscapeUtil.ESCAPE_CODES[8]);
        assertEquals("\\t", JsonEscapeUtil.ESCAPE_CODES[9]);
        assertEquals("\\n", JsonEscapeUtil.ESCAPE_CODES[0x0A]);
        assertEquals("\\f", JsonEscapeUtil.ESCAPE_CODES[0x0C]);
        assertEquals("\\r", JsonEscapeUtil.ESCAPE_CODES[0x0D]);
    }

    @ParameterizedTest(name = "[{index}] normal characters: \"{0}\"")
    @MethodSource("normalCharacterProvider")
    void jsonEscapeString_normalCharacters(String input, String expected) {
        // Act
        String actual = JsonEscapeUtil.jsonEscapeString(input);
        // Assert
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] control characters: \"{0}\"")
    @MethodSource("controlCharacterProvider")
    void jsonEscapeString_controlCharacters(String input, String expected) {
        // Act
        String actual = JsonEscapeUtil.jsonEscapeString(input);
        // Assert
        assertEquals(expected, actual);
    }

    /**
     * Null‑input test – the implementation accesses {@code input.length()}, which
     * should throw a {@link NullPointerException}. The test verifies that this
     * exception is indeed propagated.
     */
    @Test
    void jsonEscapeString_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> JsonEscapeUtil.jsonEscapeString(null));
    }
}