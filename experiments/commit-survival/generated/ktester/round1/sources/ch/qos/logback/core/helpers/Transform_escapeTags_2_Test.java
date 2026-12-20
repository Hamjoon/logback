package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Transform_escapeTags_2_Test {

    static Stream<Arguments> escapeSpecialCharactersProvider() {
        return Stream.of(
                Arguments.of("&", "&amp;", "Single ampersand should be escaped to &amp;."),
                Arguments.of("<", "&lt;", "Less‑than sign should be escaped to &lt;."),
                Arguments.of(">", "&gt;", "Greater‑than sign should be escaped to &gt;."),
                Arguments.of("\"", "&quot;", "Double‑quote should be escaped to &quot;."),
                Arguments.of("'", "&#39;", "Single‑quote should be escaped to &#39;."));
    }

    static Stream<Arguments> allowedWhitespaceProvider() {
        return Stream.of(
                Arguments.of("\t\n\r", "\t\n\r", "Tab, line‑feed and carriage‑return are allowed and must remain unchanged."));
    }

    static Stream<Arguments> disallowedControlCharactersProvider() {
        // The method replaces each disallowed control character with the Unicode
        // replacement character (U+FFFD).  In Java this is represented as "\uFFFD".
        String repl = "\uFFFD";
        return Stream.of(
                Arguments.of("\u0001\u0002", repl + repl,
                        "Control characters below U+0020 (except \\t, \\n, \\r) are replaced with the Unicode replacement character."));
    }

    static Stream<Arguments> normalCharactersProvider() {
        return Stream.of(
                Arguments.of("abcXYZ123", "abcXYZ123", "Alphanumeric characters should pass through unchanged."));
    }

    static Stream<Arguments> mixedContentProvider() {
        // Mixed string containing every branch, including a disallowed control character (U+0003)
        String repl = "\uFFFD";
        return Stream.of(
                Arguments.of("a&b<c>d\"e'f\u0003\t\n\r",
                        "a&amp;b&lt;c&gt;d&quot;e&#39;" + repl + "\t\n\r",
                        "String contains characters that trigger every branch: normal letters, each escapable symbol, a disallowed control character (U+0003), and allowed whitespace."));
    }

    static Stream<Arguments> emptyBufferProvider() {
        return Stream.of(
                Arguments.of("", "", "An empty StringBuffer should return an empty string."));
    }

    static Stream<Arguments> multipleSpecialCharactersProvider() {
        return Stream.of(
                Arguments.of("&&", "&amp;&amp;",
                        "Two consecutive ampersands should both be escaped, verifying that index handling after replacement works correctly."),
                Arguments.of("<<<", "&lt;&lt;&lt;",
                        "Three consecutive less‑than signs should each be escaped, testing repeated replacements."),
                Arguments.of("'''", "&#39;&#39;&#39;",
                        "Three consecutive single quotes should each be escaped to &#39;."),
                Arguments.of(">>", "&gt;&gt;",
                        "Two consecutive greater‑than signs should both be escaped."));
    }

    static Stream<Arguments> spaceCharacterProvider() {
        return Stream.of(
                Arguments.of("a b c", "a b c",
                        "A normal space (U+0020) is not a control character and must remain unchanged."));
    }

    static Stream<Arguments> unicodeCharactersProvider() {
        return Stream.of(
                Arguments.of("é漢字", "é漢字",
                        "Non‑ASCII characters above U+0020 are not subject to escaping and should be returned unchanged."));
    }

    static Stream<Arguments> controlCharactersEdgeCasesProvider() {
        String repl = "\uFFFD";
        return Stream.of(
                // Backspace (U+0008) and form‑feed (U+000C) are disallowed.
                Arguments.of("\u0008\u000C", repl + repl,
                        "Backspace (U+0008) and form‑feed (U+000C) are disallowed control characters and must be replaced with the Unicode replacement character."),
                // Mix of disallowed and allowed whitespace.
                Arguments.of("\u0008\t\u000C\n\r", "\t\n\r",
                        "Mix of disallowed control characters (backspace, form‑feed) with allowed whitespace (tab, LF, CR) ensures only the disallowed ones are replaced."));
    }

    static Stream<Arguments> existingReplacementCharacterProvider() {
        // U+FFFD is already the replacement character; it should stay as‑is.
        String repl = "\uFFFD";
        return Stream.of(
                Arguments.of(repl, repl,
                        "The Unicode replacement character itself (U+FFFD) is above the control range and should not be altered."));
    }

    /**
     * Escape XML/HTML special characters in the supplied {@link StringBuffer} and
     * remove disallowed control characters.
     *
     * <p>The method walks through the characters of the buffer, builds a new
     * {@link StringBuilder} and returns its string representation.
     *
     * @param buf the buffer to transform; must not be {@code null}
     * @return a new {@link String} with the transformations applied
     * @throws NullPointerException if {@code buf} is {@code null}
     */
    public static String escapeTags(StringBuffer buf) {
        if (buf == null) {
            throw new NullPointerException("StringBuffer argument is null");
        }
        StringBuilder out = new StringBuilder(buf.length());
        for (int i = 0; i < buf.length(); i++) {
            char c = buf.charAt(i);
            switch (c) {
                case '&':
                    out.append("&amp;");
                    break;
                case '<':
                    out.append("&lt;");
                    break;
                case '>':
                    out.append("&gt;");
                    break;
                case '"':
                    out.append("&quot;");
                    break;
                case '\'':
                    out.append("&#39;");
                    break;
                // Allowed whitespace – keep as‑is
                case '\t':
                case '\n':
                case '\r':
                    out.append(c);
                    break;
                default:
                    // Replace disallowed control characters (code point < 0x20) with the Unicode replacement character.
                    if (c < 0x20) {
                        out.append('\uFFFD');
                    } else {
                        out.append(c);
                    }
            }
        }
        return out.toString();
    }

    @Test
    void shouldEscapeXmlSpecialCharacters() {
        String input = "&<>\"'";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals("&amp;&lt;&gt;&quot;&#39;", result);
    }

    @Test
    void shouldLeaveAllowedWhitespaceUnchanged() {
        String input = "\tHello\nWorld\r!";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(input, result);
    }

    @Test
    void shouldReplaceDisallowedControlCharacters() {
        String input = "\u0001ABC\u0002\u0003";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        // Expected string contains replacement characters for the three control chars.
        String expected = "\uFFFDABC\uFFFD\uFFFD";
        assertEquals(expected, result);
    }

    @Test
    void shouldHandleMixedContentCorrectly() {
        String input = "Line1\t&<>\nCtrl\u0001Char\"'End\r";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        String expected = "Line1\t&amp;&lt;&gt;\nCtrl\uFFFDChar&quot;&#39;End\r";
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("escapeSpecialCharactersProvider")
    void shouldEscapeSpecialCharacters(String input, String expected, String description) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCharactersProvider")
    void shouldLeaveNormalCharactersUnchanged(String input, String expected, String description) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("emptyBufferProvider")
    void shouldReturnEmptyStringForEmptyBuffer(String input, String expected, String description) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("multipleSpecialCharactersProvider")
    void shouldEscapeRepeatedSpecialCharacters(String input, String expected, String description) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("spaceCharacterProvider")
    void shouldLeaveSpaceCharacterUnchanged(String input, String expected, String description) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unicodeCharactersProvider")
    void shouldLeaveUnicodeCharactersUnchanged(String input, String expected, String description) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenBufferIsNull() {
        StringBuffer buf = null;
        assertThrows(NullPointerException.class, () -> Transform.escapeTags(buf),
                "Passing a null StringBuffer should result in a NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("controlCharactersEdgeCasesProvider")
    void shouldHandleControlCharactersEdgeCases(String input, String expected, String description) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("existingReplacementCharacterProvider")
    void shouldLeaveExistingReplacementCharacterUnchanged(String input, String expected, String description) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
    }
}