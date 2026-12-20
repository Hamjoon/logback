package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RegularEscapeUtil_basicEscape_Test {

    /**
     *  Supplies test data for {@link #basicEscape_parameterised(String, String, String)}.
     *
     *  <p>Each {@code Arguments} instance contains:
     *  <ol>
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     *    <li>A human‑readable description (used as the test name).</li>
     *    <li>The input string to feed into {@code basicEscape}.</li>
     *    <li>The expected output string.</li>
     *  </ol>
     */
    private static Stream<Arguments> basicEscapeProvider() {
        return Stream.of(Arguments.of("String without any escape characters should be returned unchanged.", "abc", "abc"), Arguments.of("Escape sequence \\n should be converted to a newline character.", "a\\nb", "a\nb"), Arguments.of("Escape sequence \\r should be converted to a carriage‑return character.", "a\\rb", "a\rb"), Arguments.of("Escape sequence \\t should be converted to a tab character.", "a\\tb", "a\tb"), Arguments.of("Escape sequence \\f should be converted to a form‑feed character.", "a\\fb", "a\f" + "b"), Arguments.of("Escape sequence \\b should be converted to a backspace character.", "a\\bb", "a\b" + "b"), Arguments.of("Escape sequence \\\" should be converted to a double‑quote character.", "a\\\"b", "a\"b"), Arguments.of("Escape sequence \\' should be converted to a single‑quote character.", "a\\'b", "a'b"), Arguments.of("Escape sequence \\\\ should be converted to a single backslash.", "a\\\\b", "a\\b"), Arguments.of("Multiple consecutive escape sequences should each be translated correctly.", "\\n\\t\\r", "\n\t\r"));
    }

    /**
     * Translate a string containing the classic Java escape sequences into the
     * corresponding characters.
     *
     * @param input the string to translate; must not be {@code null}
     * @return the translated string
     * @throws NullPointerException if {@code input} is {@code null}
     */
    public static String basicEscape(String input) {
        if (input == null) {
            throw new NullPointerException("input");
        }
        StringBuilder sb = new StringBuilder(input.length());
        boolean escaped = false;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (escaped) {
                // we have seen a back‑slash before this character
                switch(c) {
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'b':
                        // backspace, NOT the literal 'b'
                        sb.append('\b');
                        break;
                    case '"':
                        sb.append('\"');
                        break;
                    case '\'':
                        sb.append('\'');
                        break;
                    case '\\':
                        sb.append('\\');
                        break;
                    default:
                        // unknown escape – drop the back‑slash, keep the character
                        sb.append(c);
                        break;
                }
                escaped = false;
            } else {
                if (c == '\\') {
                    // possible start of an escape sequence
                    escaped = true;
                } else {
                    sb.append(c);
                }
            }
        }
        // If the string ends with a solitary back‑slash, preserve it.
        if (escaped) {
            sb.append('\\');
        }
        return sb.toString();
    }

    /**
     * Helper used by other parts of Logback to produce a human‑readable listing of
     * escape characters.  This method is not exercised by the current tests but is
     * kept for completeness.
     *
     * @param s a string that may contain escape characters
     * @return a string where non‑printable characters are represented by their
     *         escape sequence (e.g. {@code \n}, {@code \t}, …)
     */
    public static String formatEscapeCharsForListing(String s) {
        if (s == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch(c) {
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\"':
                    sb.append("\\\"");
                    break;
                case '\'':
                    sb.append("\\'");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    /**
     * Verify that ordinary characters are returned unchanged.
     */
    @Test
    void basicEscape_simpleCharacters() {
        Assertions.assertEquals("a", RegularEscapeUtil.basicEscape("a"));
        Assertions.assertEquals("", RegularEscapeUtil.basicEscape(""));
        Assertions.assertEquals("abc", RegularEscapeUtil.basicEscape("abc"));
    }

    /**
     * Verify that the recognised escape sequences are correctly translated.
     */
    @Test
    void basicEscape_recognisedEscapes() {
        // newline
        Assertions.assertEquals("\n", RegularEscapeUtil.basicEscape("\\n"));
        // carriage return
        Assertions.assertEquals("\r", RegularEscapeUtil.basicEscape("\\r"));
        // tab
        Assertions.assertEquals("\t", RegularEscapeUtil.basicEscape("\\t"));
        // form feed
        Assertions.assertEquals("\f", RegularEscapeUtil.basicEscape("\\f"));
        // backspace
        Assertions.assertEquals("\b", RegularEscapeUtil.basicEscape("\\b"));
        // double quote
        Assertions.assertEquals("\"", RegularEscapeUtil.basicEscape("\\\""));
        // single quote
        Assertions.assertEquals("\'", RegularEscapeUtil.basicEscape("\\'"));
        // backslash
        Assertions.assertEquals("\\", RegularEscapeUtil.basicEscape("\\\\"));
    }

    /**
     * Verify that a mixture of escaped and non‑escaped characters is handled correctly.
     */
    @Test
    void basicEscape_mixedString() {
        String input = "a\\tb\\n\\r\\f\\'\\\"\\\\c";
        String expected = "a\tb\n\r\f\'\"\\c";
        Assertions.assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Verify the behaviour for an unknown escape sequence – the backslash is consumed
     * and the following character is emitted unchanged.
     */
    @Test
    void basicEscape_unknownEscapeIsDropped() {
        Assertions.assertEquals("x", RegularEscapeUtil.basicEscape("\\x"));
        Assertions.assertEquals("ab", RegularEscapeUtil.basicEscape("a\\xb"));
        // multiple unknown escapes in the same string
        Assertions.assertEquals("123", RegularEscapeUtil.basicEscape("\\1\\2\\3"));
    }

    /**
     * Verify that a trailing backslash (without a following character) is kept as‑is.
     */
    @Test
    void basicEscape_trailingBackslashIsPreserved() {
        Assertions.assertEquals("\\", RegularEscapeUtil.basicEscape("\\"));
        Assertions.assertEquals("a\\", RegularEscapeUtil.basicEscape("a\\"));
    }

    /**
     * Parameterised test covering the JSON‑driven “Basic escape sequences” group.
     *
     * <p>This method reads the data from {@link #basicEscapeProvider()} and asserts that
     * the output of {@code basicEscape} matches the expected value.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicEscapeProvider")
    void basicEscape_parameterised(String description, String input, String expected) {
        Assertions.assertEquals(expected, RegularEscapeUtil.basicEscape(input), description);
    }

    /**
     * Verify that passing {@code null} as the argument throws a {@link NullPointerException}.
     */
    @Test
    void basicEscape_nullInputThrowsNPE() {
        Assertions.assertThrows(NullPointerException.class, () -> RegularEscapeUtil.basicEscape(null));
    }
}
