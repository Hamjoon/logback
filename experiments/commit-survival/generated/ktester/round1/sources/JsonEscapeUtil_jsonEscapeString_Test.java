package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonEscapeUtil_jsonEscapeString_Test {

    private static Stream<Arguments> provideNoEscapeNeededCases() {
        return Stream.of(Arguments.of("ASCII letters/digits only", "HelloWorld123", "HelloWorld123"), Arguments.of("Latin‑1 extended letters", "Áßçøñ", "Áßçøñ"));
    }

    private static Stream<Arguments> provideObligatoryEscapeCases() {
        return Stream.of(Arguments.of("double quote", "\"", "\\\""), Arguments.of("backslash", "\\", "\\\\"), Arguments.of("backspace (U+0008)", "\b", "\\b"), Arguments.of("form feed (U+000C)", "\f", "\\f"), Arguments.of("line feed (U+000A)", "\n", "\\n"), Arguments.of("carriage return (U+000D)", "\r", "\\r"), Arguments.of("horizontal tab (U+0009)", "\t", "\\t"), Arguments.of("control U+0001 → \\u0001", "\u0001", "\\u0001"), Arguments.of("control U+001F → \\u001F", "\u001F", "\\u001F"));
    }

    private static Stream<Arguments> provideConsecutiveEscapeCases() {
        return Stream.of(Arguments.of("two newlines", "\n\n", "\\n\\n"), Arguments.of("two double quotes", "\"\"", "\\\"\\\""));
    }

    @Test
    void shouldReturnEmptyStringWhenInputIsEmpty() {
        // given
        String input = "";
        // when
        String result = JsonEscapeUtil.jsonEscapeString(input);
        // then
        assertEquals("", result, "Escaping an empty string should yield an empty string");
    }

    @Test
    void shouldLeaveUnescapedCharactersUntouched() {
        // given
        String input = "The quick brown fox jumps over 13 lazy dogs.";
        // when
        String result = JsonEscapeUtil.jsonEscapeString(input);
        // then
        assertEquals(input, result, "String without characters requiring escaping must stay unchanged");
    }

    @Test
    void shouldEscapeCommonControlCharacters() {
        // given
        String input = "Line1\nLine2\rCarriage\tTab\bBackspace\fFormFeed";
        // when
        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        // then
        String expected = "Line1\\nLine2\\rCarriage\\tTab\\bBackspace\\fFormFeed";
        assertEquals(expected, escaped);
    }

    @Test
    void shouldEscapeDoubleQuoteAndBackslash() {
        // given
        String input = "He said, \"Hello \\ World\"";
        // when
        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        // then
        String expected = "He said, \\\"Hello \\\\ World\\\"";
        assertEquals(expected, escaped);
    }

    @Test
    void shouldEscapeAllObligatoryCharactersIncludingLowControlCodes() {
        // given: build a string containing the first 32 ASCII characters
        StringBuilder sb = new StringBuilder();
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            sb.append(c);
        }
        String input = sb.toString();
        // when
        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        // then: each character must be replaced by its escape code (or stay as‑is if null)
        for (char c = 0; c < JsonEscapeUtil.ESCAPE_CODES_COUNT; c++) {
            String expectedCode = JsonEscapeUtil.ESCAPE_CODES[c];
            if (expectedCode != null) {
                assertTrue(escaped.contains(expectedCode), "Escaped string must contain escape code for char 0x" + Integer.toHexString(c));
            } else {
                // characters without a mandatory escape should appear literally
                assertTrue(escaped.contains(String.valueOf(c)), "Escaped string must contain literal char 0x" + Integer.toHexString(c));
            }
        }
    }

    @Test
    void shouldRespectInitialCapacityLeeway() {
        // given: a relatively long string (more than 100 characters) with no escaping needed
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            sb.append('a');
        }
        String input = sb.toString();
        // when
        String result = JsonEscapeUtil.jsonEscapeString(input);
        // then
        assertEquals(input, result);
        // The test does not inspect the internal StringBuilder capacity,
        // but ensures the method works correctly for longer inputs.
    }

    /**
     * Test strings that contain no characters requiring escaping, including
     * Unicode letters outside the ASCII range.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNoEscapeNeededCases")
    void shouldReturnInputUnchangedWhenNoEscapesNeeded(String description, String input, String expected) {
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(expected, result, description);
    }

    /**
     * Test each individual character that must be escaped according to the JSON
     * specification. The expected escape sequence is taken from the JSON test
     * description.
     */
    @ParameterizedTest(name = "[{index}] char ''{0}'' → \"{1}\"")
    @MethodSource("provideObligatoryEscapeCases")
    void shouldEscapeObligatoryCharacters(String description, String input, String expected) {
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(expected, result, description);
    }

    /**
     * Verify that a string containing a mixture of escapable and normal
     * characters is transformed correctly.
     */
    @Test
    void shouldEscapeMixedContentString() {
        // given
        String input = "Line1\nLine2\t\"Quote\"\\Backslash";
        // when
        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        // then
        String expected = "Line1\\nLine2\\t\\\"Quote\\\"\\\\Backslash";
        assertEquals(expected, escaped);
    }

    /**
     * Passing {@code null} should result in a {@link NullPointerException}
     * because the implementation dereferences the argument immediately.
     */
    @Test
    void shouldThrowNPEWhenInputIsNull() {
        assertThrows(NullPointerException.class, () -> JsonEscapeUtil.jsonEscapeString(null), "Null input must cause NullPointerException");
    }

    /**
     * Two consecutive characters that each need escaping must both be escaped.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideConsecutiveEscapeCases")
    void shouldEscapeConsecutiveObligatoryCharacters(String description, String input, String expected) {
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals(expected, result, description);
    }

    /**
     * Characters that are not part of the mandatory escape set must be left
     * untouched, even if they are outside the BMP (e.g., emoji).
     */
    @Test
    void shouldLeaveEmojiUnescaped() {
        String input = "😀";
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("😀", result, "Emoji must remain unchanged");
    }

    /**
     * Forward slash is optional to escape in JSON; the utility should leave it
     * as‑is.
     */
    @Test
    void shouldNotEscapeForwardSlash() {
        String input = "/";
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("/", result, "Forward slash must not be escaped");
    }

    /**
     * The NUL character (U+0000) must be escaped using the Unicode notation.
     */
    @Test
    void shouldEscapeNullCharacter() {
        String input = "\u0000";
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("\\u0000", result, "NUL must be escaped as \\u0000");
    }

    /**
     * Control characters in the Latin‑1 supplement (U+0080‑U+009F) are not
     * covered by short escapes and must be emitted as Unicode escapes.
     */
    @Test
    void shouldEscapeLatin1ControlCharacter() {
        // NEXT LINE (NEL)
        String input = "\u0085";
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("\\u0085", result, "U+0085 must be escaped as \\u0085");
    }

    /**
     * Long repetitive pattern that exercises the initial StringBuilder capacity
     * (length × 1.1) to ensure no truncation or corruption occurs.
     */
    @Test
    void shouldHandleLongRepetitivePatternWithoutCorruption() {
        // Build a fragment and repeat it 10 times
        String fragment = "a\"b\\c\n";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(fragment);
        }
        String input = sb.toString();
        String escaped = JsonEscapeUtil.jsonEscapeString(input);
        // Build the expected result manually
        String expectedFragment = "a\\\"b\\\\c\\n";
        StringBuilder expectedBuilder = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            expectedBuilder.append(expectedFragment);
        }
        String expected = expectedBuilder.toString();
        assertEquals(expected, escaped, "Long repetitive pattern must be escaped correctly");
    }

    /**
     * A literal backslash followed by the letter 'n' should result in an escaped
     * backslash (\"\\\\\") while the 'n' stays literal.
     */
    @Test
    void shouldEscapeLiteralBackslashFollowedByN() {
        String input = "\\n";
        String result = JsonEscapeUtil.jsonEscapeString(input);
        assertEquals("\\\\n", result, "Literal backslash must be escaped, 'n' stays unchanged");
    }
}
