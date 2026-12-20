package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonEscapeUtil_getObligatoryEscapeCode_Test {

    private static Stream<Arguments> explicitEscapeCharacters() {
        return Stream.of(Arguments.of('\"', "\\\""), Arguments.of('/', "\\/"), Arguments.of('\\', "\\\\"));
    }

    private static Stream<Arguments> nonEscapedCharacters() {
        return Stream.of(// simple ASCII letters / digits / space
        Arguments.of('A'), Arguments.of(' '), // punctuation that is *not* escaped by this method
        Arguments.of('!'), Arguments.of('#'), Arguments.of('0'), Arguments.of('['), Arguments.of(']'), // non‑ASCII characters
        // EN QUAD
        // EN QUAD
        Arguments.of('é'), // highest char value
        Arguments.of('\u2000'), // surrogate high part (represents 😀)
        Arguments.of('\uffff'), Arguments.of('\uD83D'));
    }

    private static Stream<Arguments> customEscapeCodeCases() {
        return Stream.of(// index 0 – default is null, we keep it null to verify the method returns null
        Arguments.of(0, null), // index 5 – custom entry "\\u0005"
        Arguments.of(5, "\\u0005"), // index 31 – default null, keep null
        Arguments.of(31, null), // additional custom entries from the JSON spec
        Arguments.of(1, "\\u0001"), Arguments.of(15, "\\u000F"));
    }

    /**
     * Verify that every control character (code point < 32) returns the
     * corresponding entry from {@link JsonEscapeUtil#ESCAPE_CODES}.
     */
    @Test
    void testObligatoryEscapeCodesForControlCharacters() {
        // Verify that every control character returns the value stored in ESCAPE_CODES.
        for (int i = 0; i < JsonEscapeUtil.ESCAPE_CODES_COUNT; i++) {
            // make the loop variable effectively final for the lambda
            final int code = i;
            char c = (char) code;
            String expected = JsonEscapeUtil.ESCAPE_CODES[code];
            String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
            assertEquals(expected, actual, () -> "Unexpected escape code for control character 0x" + Integer.toHexString(code));
        }
    }

    /**
     * Verify the three explicit non‑control character escapes.
     */
    @Test
    void testObligatoryEscapeCodesForSpecialCharacters() {
        assertEquals("\\\"", JsonEscapeUtil.getObligatoryEscapeCode('\"'), "Double quote should be escaped as \\\"");
        assertEquals("\\/", JsonEscapeUtil.getObligatoryEscapeCode('/'), "Forward slash should be escaped as \\/");
        assertEquals("\\\\", JsonEscapeUtil.getObligatoryEscapeCode('\\'), "Backslash should be escaped as \\\\");
    }

    /**
     * Characters that are not covered by the above rules must return {@code null}.
     */
    @Test
    void testObligatoryEscapeCodesForOtherCharacters() {
        // A few representative characters outside the special set
        char[] others = { 'a', 'Z', '0', '9', ' ', '\u00A0', '\u1234' };
        for (char c : others) {
            assertNull(JsonEscapeUtil.getObligatoryEscapeCode(c), () -> "Character '" + c + "' (U+" + Integer.toHexString(c) + ") should not be escaped");
        }
    }

    /* --------------------------------------------------------------
     *  4.  Custom ESCAPE_CODES entries (tests that modify the static array)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ESCAPE_CODES[{0}] = \"{1}\" → getObligatoryEscapeCode({0}) = \"{1}\"")
    @MethodSource("customEscapeCodeCases")
    void testCustomEscapeCodes(int index, String customEscape) throws Exception {
        // Save original value so we can restore it after the assertion
        String original = JsonEscapeUtil.ESCAPE_CODES[index];
        try {
            // Inject the custom escape sequence
            JsonEscapeUtil.ESCAPE_CODES[index] = customEscape;
            char c = (char) index;
            String actual = JsonEscapeUtil.getObligatoryEscapeCode(c);
            assertEquals(customEscape, actual, () -> "Expected custom escape for control character 0x" + Integer.toHexString(index));
        } finally {
            // Restore the previous content to avoid side‑effects for other tests
            JsonEscapeUtil.ESCAPE_CODES[index] = original;
        }
    }
}
