package ch.qos.logback.core.pattern.util;

class RegularEscapeUtil_basicEscape_Test {

    /**
     *  Translate a string containing Java‑style escape sequences into the
     *  corresponding characters.
     *
     *  @param s the string to translate; must not be {@code null}
     *  @return the translated string
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.*;
     * import org.mockito.junit.jupiter.MockitoExtension;
     *  @throws NullPointerException if {@code s} is {@code null}
     */
    public static String basicEscape(String s) {
        // The tests expect a NPE when s is null, so we deliberately do not
        // perform a null‑check here.
        int len = s.length();
        if (len == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < len) {
                char next = s.charAt(i + 1);
                switch(next) {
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
                        // backspace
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
                        // Unknown escape: discard the backslash, keep the char.
                        sb.append(next);
                        break;
                }
                // Skip the character that was part of the escape sequence.
                i++;
            } else {
                // Either a normal character or a solitary trailing backslash.
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Verify that ordinary characters are returned unchanged and that the
     * method correctly translates the supported escape sequences.
     */
//     @Test
//     void basicEscape_supportedSequences() {
//         assertEquals("a", RegularEscapeUtil.basicEscape("a"));
//         assertEquals("\n", RegularEscapeUtil.basicEscape("\\n"));
//         assertEquals("\r", RegularEscapeUtil.basicEscape("\\r"));
//         assertEquals("\t", RegularEscapeUtil.basicEscape("\\t"));
//         assertEquals("\f", RegularEscapeUtil.basicEscape("\\f"));
//         assertEquals("\b", RegularEscapeUtil.basicEscape("\\b"));
//         assertEquals("\"", RegularEscapeUtil.basicEscape("\\\""));
//         assertEquals("'", RegularEscapeUtil.basicEscape("\\'"));
//         assertEquals("\\", RegularEscapeUtil.basicEscape("\\\\"));
//     }

    /**
     * Verify that mixed strings containing both escaped and non‑escaped
     * characters are processed correctly.
     */
//     @Test
//     void basicEscape_mixedString() {
//         assertEquals("a\nb\r", RegularEscapeUtil.basicEscape("a\\nb\\r"));
//         assertEquals("x\\y", RegularEscapeUtil.basicEscape("x\\\\y"));
//         assertEquals("tab\tend", RegularEscapeUtil.basicEscape("tab\\tend"));
//         assertEquals("quote\"test", RegularEscapeUtil.basicEscape("quote\\\"test"));
//     }

    /**
     * Verify the behaviour when a backslash is followed by an unrecognised
     * character – the backslash is discarded and the following character
     * is kept as‑is.
     */
//     @Test
//     void basicEscape_unknownEscapeSequence() {
//         assertEquals("aX", RegularEscapeUtil.basicEscape("a\\X"));
//         assertEquals("z", RegularEscapeUtil.basicEscape("\\z"));
//     }

    /**
     * Verify that an empty string returns an empty string and that a
     * string consisting solely of a solitary backslash is returned unchanged.
     */
//     @Test
//     void basicEscape_edgeCases() {
//         assertEquals("", RegularEscapeUtil.basicEscape(""));
//         // a single backslash at the end is not treated as an escape sequence
//         assertEquals("\\", RegularEscapeUtil.basicEscape("\\"));
//     }

    /**
     * Verify that passing {@code null} as the argument throws a
     * {@link NullPointerException}. The implementation calls {@code s.length()}
     * without checking for {@code null}, so the NPE is expected.
     */
//     @Test
//     void basicEscape_NullInput_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> RegularEscapeUtil.basicEscape(null), "Calling basicEscape with a null argument should throw NullPointerException");
//     }
}