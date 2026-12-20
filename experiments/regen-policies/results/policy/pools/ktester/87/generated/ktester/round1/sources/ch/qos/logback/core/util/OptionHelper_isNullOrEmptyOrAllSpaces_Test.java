package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isNullOrEmptyOrAllSpaces_Test {

    /**
     * Supplies the argument stream for the parameterized test. Each entry
     * mirrors a case from the supplied JSON document.
     *
     * @return a stream of {@link Arguments}
     */
    private static Stream<Arguments> provideStringsForIsNullOrEmptyOrAllSpaces() {
        return Stream.of(// null
        Arguments.of(null, true, "When the input is null, the method should return true."), // empty string
        Arguments.of("", true, "An empty string should be considered null-or-empty, returning true."), // regular spaces only
        Arguments.of("   ", true, "A string consisting only of regular space characters should be trimmed to length 0, resulting in true."), // tabs, spaces, newlines (all trimmed)
        Arguments.of("\t \n", true, "A string containing only whitespace characters (tabs, spaces, newlines) should be trimmed to an empty string, returning true."), // simple non‑empty
        Arguments.of("abc", false, "A non‑empty string with no surrounding whitespace should return false."), // leading/trailing spaces but with characters
        Arguments.of("  abc  ", false, "A string with leading and trailing spaces but containing non‑space characters after trimming should return false."), // non‑breaking space (U+00A0) – not trimmed
        Arguments.of("\u00A0", false, "A string containing a non‑breaking space (which trim does not remove) should be considered non‑empty, returning false."), // EN QUAD (U+2000) – not trimmed
        Arguments.of("\u2000", false, "A string consisting of a Unicode EN QUAD (U+2000) which is not removed by String.trim should be considered non‑empty."), // Two EN QUAD characters
        Arguments.of("\u2000\u2000", false, "Two consecutive EN QUAD characters remain after trim, so the method should return false."), // Mixed regular space, tab, EN QUAD
        Arguments.of("\u2000 \t", false, "Mixed whitespace where the regular space and tab are trimmed but the EN QUAD remains, resulting in a non‑empty string."), // Zero‑width no‑break space (U+FEFF) – not trimmed
        Arguments.of("\uFEFF", false, "Zero‑width no‑break space (U+FEFF) is not stripped by trim, so the method should return false."), // Zero‑width space (U+200B) – not trimmed
        Arguments.of("\u200B", false, "Zero‑width space (U+200B) is not considered whitespace by trim, thus the string is non‑empty."), // Normal string with internal non‑breaking space
        Arguments.of("a\u00A0b", false, "A normal string containing a non‑breaking space (U+00A0) inside should be non‑empty after trim."), // EN QUAD + non‑breaking space
        Arguments.of("\u2000\u00A0", false, "Combination of EN QUAD and non‑breaking space, both survive trim, so the method returns false."), // Leading/trailing regular spaces around EN QUAD
        Arguments.of(" \u2000 ", false, "Leading and trailing regular spaces are trimmed, but the internal EN QUAD remains, making the string non‑empty."), // Control characters FS (U+001C) and GS (U+001D) – trimmed
        Arguments.of("\u001C\u001D", true, "Control characters FS (U+001C) and GS (U+001D) are <= 0x20 and are removed by trim, leaving an empty string; method should return true."), // Control character + EN QUAD
        Arguments.of("\u001C\u2000", false, "A control character (trimmed) followed by EN QUAD (not trimmed) results in a non‑empty string after trim."));
    }

    /**
     * Helper that makes invisible characters visible in assertion messages.
     *
     * @param s the original string (may contain control or whitespace characters)
     * @return a readable representation, e.g. "[\\u2000]"
     */
    private static String toVisibleString(String s) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (char c : s.toCharArray()) {
            if (Character.isISOControl(c) || Character.isWhitespace(c) && c != ' ') {
                sb.append(String.format("\\u%04X", (int) c));
            } else {
                sb.append(c);
            }
        }
        sb.append(']');
        return sb.toString();
    }

    @Test
    @DisplayName("null input should be considered null/empty/all‑spaces")
    void nullInputReturnsTrue() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null), "null should be treated as null/empty/all‑spaces");
    }

    @Test
    @DisplayName("empty string should be considered null/empty/all‑spaces")
    void emptyStringReturnsTrue() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""), "empty string should be treated as null/empty/all‑spaces");
    }

    @Test
    @DisplayName("string containing only spaces should be considered null/empty/all‑spaces")
    void spacesOnlyReturnsTrue() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "), "string with only spaces should be treated as null/empty/all‑spaces");
    }

    @Test
    @DisplayName("string containing only tab and newline characters should be considered null/empty/all‑spaces")
    void whitespaceOnlyReturnsTrue() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\t\n\r  "), "string with only whitespace characters should be treated as null/empty/all‑spaces");
    }

    @Test
    @DisplayName("non‑empty string with non‑space characters should return false")
    void nonEmptyStringReturnsFalse() {
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("abc"), "non‑empty string with characters should not be considered null/empty/all‑spaces");
    }

    @Test
    @DisplayName("string with leading/trailing spaces but containing characters should return false")
    void stringWithSpacesAndCharsReturnsFalse() {
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("  hello  "), "string containing characters (even with surrounding spaces) should not be considered null/empty/all‑spaces");
    }

    @Test
    @DisplayName("string containing Unicode non‑breaking space should be treated as non‑empty")
    void unicodeNonBreakingSpaceIsNotTrimmed() {
        // U+00A0 (non‑breaking space) is not removed by String.trim()
        String s = "\u00A0";
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(s), "Unicode non‑breaking space is not trimmed and should be considered non‑empty");
    }

    /**
     * Executes the method under test with a wide range of inputs, including
     * control characters, various Unicode whitespace characters, and
     * combinations thereof.
     *
     * @param input        the string to evaluate (may be {@code null})
     * @param expected     the expected boolean result
     * @param description  a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideStringsForIsNullOrEmptyOrAllSpaces")
    void isNullOrEmptyOrAllSpacesParameterized(String input, boolean expected, String description) {
        boolean actual = OptionHelper.isNullOrEmptyOrAllSpaces(input);
        assertEquals(expected, actual, () -> String.format("Input: %s – Expected: %s – %s", input == null ? "null" : toVisibleString(input), expected, description));
    }
}
