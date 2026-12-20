package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonEscapeUtil_jsonEscapeString_Test {

    private static Stream<Arguments> provideSimpleEscapingCases() {
        return Stream.of(// NoEscapingNeeded
        Arguments.of("No escaping needed", "HelloWorld123", "HelloWorld123"), // SingleEscapeCharacter – newline
        Arguments.of("Single newline escape", "Hello\nWorld", "Hello\\nWorld"), // SingleEscapeCharacter – double quote
        Arguments.of("Single double‑quote escape", "Quote: \"", "Quote: \\\""), // SingleEscapeCharacter – backslash
        Arguments.of("Single backslash escape", "Backslash: \\", "Backslash: \\\\"), // MultipleEscapeCharacters
        Arguments.of("Multiple control characters", "Line1\nLine2\tTabbed\rCarriage", "Line1\\nLine2\\tTabbed\\rCarriage"), // ControlCharactersBelowSpace (0x00 and 0x1F)
        Arguments.of("Control characters 0x00‑0x1F", "\u0000\u001F", "\\u0000\\u001F"), // EmptyString
        Arguments.of("Empty string", "", ""), // BackspaceAndFormFeed – backspace
        Arguments.of("Backspace character", "Back" + '\b' + "Space", "Back\\bSpace"), // BackspaceAndFormFeed – form feed
        Arguments.of("Form‑feed character", "Form" + '\f' + "Feed", "Form\\fFeed"), // NonAsciiCharacters
        Arguments.of("Non‑ASCII characters", "Café 😊", "Café 😊"), // MixedMandatoryAndNormal
        Arguments.of("Mixed mandatory and normal characters", // input contains backslash, quote, newline, space, é
        "Mix \\\"\n é", "Mix \\\\\"\\n é"), // SpaceAndSlashNotEscaped
        Arguments.of("Space and solidus not escaped", "Hello / World ", "Hello / World "), // HighCodePointUnicode
        Arguments.of("High code‑point Unicode (emoji)", "😀", "😀"), // ConsecutiveEscapes
        Arguments.of("Consecutive escape sequences", // backslash‑n, backslash‑n, backslash‑backslash, backslash‑backslash
        "\\n\\n\\\\\\\\", "\\\\n\\\\n\\\\\\\\\\\\\\\\"));
    }

    @Test
    void smokeTestEscapeCodesUnder32() {
        assertEquals("\\u0001", JsonEscapeUtil.ESCAPE_CODES[1]);
        assertEquals("\\u0005", JsonEscapeUtil.ESCAPE_CODES[5]);
        assertEquals("\\b", JsonEscapeUtil.ESCAPE_CODES[8]);
        assertEquals("\\t", JsonEscapeUtil.ESCAPE_CODES[9]);
        assertEquals("\\n", JsonEscapeUtil.ESCAPE_CODES[0x0A]);
        assertEquals("\\u000B", JsonEscapeUtil.ESCAPE_CODES[0x0B]);
        assertEquals("\\f", JsonEscapeUtil.ESCAPE_CODES[0x0C]);
        assertEquals("\\r", JsonEscapeUtil.ESCAPE_CODES[0x0D]);
        assertEquals("\\u000E", JsonEscapeUtil.ESCAPE_CODES[0x0E]);
        assertEquals("\\u001A", JsonEscapeUtil.ESCAPE_CODES[0x1A]);
    }

    @Test
    void escapeSimpleString() {
        assertEquals("abc", JsonEscapeUtil.jsonEscapeString("abc"));
    }

    @Test
    void escapeQuotesAndBackslashes() {
        String input = "{world: \"world\"}";
        String expected = "{world: \\\"world\\\"}";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    void escapeLineFeed() {
        String input = "{\nhello: \"wo\nrld\"}";
        String expected = "{\\nhello: \\\"wo\\nrld\\\"}";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    void escapeTabCharacter() {
        String input = "{hello: \"\tworld\"}";
        String expected = "{hello: \\\"\\tworld\\\"}";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    void escapeBackslash() {
        String input = "{x:com\\foo}";
        String expected = "{x:com\\\\foo}";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    void escapeForwardSlash() {
        String input = "{x:com/foo}";
        String expected = "{x:com\\/foo}";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    @Test
    void escapeAllControlCharacters() {
        StringBuilder raw = new StringBuilder();
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < JsonEscapeUtil.ESCAPE_CODES_COUNT; i++) {
            raw.append((char) i);
            String code = JsonEscapeUtil.ESCAPE_CODES[i];
            escaped.append(code != null ? code : (char) i);
        }
        assertEquals(escaped.toString(), JsonEscapeUtil.jsonEscapeString(raw.toString()));
    }

    @Test
    void escapeMixedContent() {
        String input = "Line1\nLine2\t\"Quote\"\\Backslash/Slash\u0001";
        // Build expected manually using the known escape codes
        String expected = "Line1\\nLine2\\t\\\"Quote\\\"\\\\Backslash\\/Slash\\u0001";
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input));
    }

    /**
     * Parameterised test covering groups that have simple input → expected mappings.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSimpleEscapingCases")
    void simpleEscapingTests(String description, String input, String expected) {
        assertEquals(expected, JsonEscapeUtil.jsonEscapeString(input), description);
    }

    /**
     * Verifies that passing {@code null} triggers a {@link NullPointerException}
     * because the implementation dereferences {@code input.length()}.
     */
    @Test
    void nullInputShouldThrowNPE() {
        assertThrows(NullPointerException.class, () -> JsonEscapeUtil.jsonEscapeString(null), "Method should throw NPE for null input");
    }

    /**
     * Even when no characters need escaping, the method must return a **new**
     * {@link String} instance (different reference) rather than the original.
     */
    @Test
    void referenceInequalityWhenNoEscapingIsNeeded() {
        String original = "Same";
        String escaped = JsonEscapeUtil.jsonEscapeString(original);
        assertNotSame(original, escaped, "Result should be a different object reference even when no escaping occurs");
        assertEquals(original, escaped, "Content must stay identical when no escaping is required");
    }
}
