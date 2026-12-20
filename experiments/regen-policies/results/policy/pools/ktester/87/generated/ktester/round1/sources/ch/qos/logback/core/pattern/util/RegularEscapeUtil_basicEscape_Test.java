package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
// import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegularEscapeUtil_basicEscape_Test {

    static Stream<Arguments> noEscapeSequencesProvider() {
        return Stream.of(arguments("abc", "abc"), arguments("", ""));
    }

    static Stream<Arguments> recognizedEscapesProvider() {
        return Stream.of(arguments("a\\nb", "a\nb"), arguments("a\\rb", "a\rb"), arguments("a\\tb", "a\tb"), arguments("a\\fb", "a\f" + "b"), arguments("a\\bb", "a\b" + "b"), arguments("a\\\"b", "a\"b"), arguments("a\\'b", "a'b"), arguments("a\\\\b", "a\\b"));
    }

    static Stream<Arguments> unrecognizedEscapesProvider() {
        return Stream.of(arguments("a\\xb", "axb"), arguments("a\\", "a\\"));
    }

    static Stream<Arguments> consecutiveBackslashesProvider() {
        return Stream.of(arguments("\\\\n", "\\n"), arguments("\\\\t", "\\t"));
    }

    static Stream<Arguments> mixedEscapesProvider() {
        return Stream.of(arguments("a\\x\\y", "axy"), arguments("a\\n\\x\\tb", "a\nx\tb"));
    }

    @Test
    void givenSimpleString_whenBasicEscape_thenIdentityReturned() {
        // given
        String input = "plain";
        // when
        String result = RegularEscapeUtil.basicEscape(input);
        // then
        assertEquals("plain", result);
    }

    @Test
    void givenStringWithKnownEscapes_whenBasicEscape_thenEscapesResolved() {
        // given
        String input = "\\n\\r\\t\\f\\b\\\"\\'\\\\";
        // expected: newline, carriage return, tab, form feed, backspace,
        // double quote, single quote, backslash
        String expected = "\n\r\t\f\b\"'\\";
        // when
        String result = RegularEscapeUtil.basicEscape(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    void givenStringWithMixedContent_whenBasicEscape_thenCorrectlyEscaped() {
        // given
        String input = "a\\n b\\t c\\\\d\\'e\\\"f\\r";
        String expected = "a\n b\t c\\d'e\"f\r";
        // when
        String result = RegularEscapeUtil.basicEscape(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    void givenStringWithUnknownEscape_whenBasicEscape_thenBackslashIsDropped() {
        // given
        String input = "a\\x b\\y";
        // The implementation treats an unknown escape as the character itself,
        // discarding the preceding backslash.
        String expected = "ax by";
        // when
        String result = RegularEscapeUtil.basicEscape(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    void givenEmptyString_whenBasicEscape_thenEmptyReturned() {
        // given
        String input = "";
        // when
        String result = RegularEscapeUtil.basicEscape(input);
        // then
        assertEquals("", result);
    }

    @Test
    void givenNullString_whenBasicEscape_thenNullPointerException() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Group: No escape sequences.
     * Verifies that strings without backslashes are returned unchanged,
     * and that the empty string is handled correctly.
     */
    @ParameterizedTest(name = "[{index}] input=''{0}'' → expected=''{1}''")
    @MethodSource("noEscapeSequencesProvider")
    void givenNoEscapeSequences_whenBasicEscape_thenIdentityReturned(String input, String expected) {
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Group: Recognized escape sequences.
     * Tests conversion of all escape characters that the implementation knows
     * about (\\n, \\r, \\t, \\f, \\b, \\\", \\\', \\\\).
     */
    @ParameterizedTest(name = "[{index}] input=''{0}'' → expected=''{1}''")
    @MethodSource("recognizedEscapesProvider")
    void givenRecognizedEscapes_whenBasicEscape_thenEscapesResolved(String input, String expected) {
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Group: Unrecognized escape and trailing backslash.
     * Unknown escape sequences should drop the backslash and keep the following character.
     * A trailing backslash (no following character) should be emitted unchanged.
     */
    @ParameterizedTest(name = "[{index}] input=''{0}'' → expected=''{1}''")
    @MethodSource("unrecognizedEscapesProvider")
    void givenUnrecognizedOrTrailingBackslash_whenBasicEscape_thenHandledCorrectly(String input, String expected) {
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Group: Multiple escape sequences.
     * Verifies that more than one recognized escape can be processed in a single call.
     */
    @Test
    void givenMultipleEscapes_whenBasicEscape_thenAllConverted() {
        String input = "a\\nb\\t";
        String expected = "a\nb\t";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Group: Consecutive backslashes and escapes.
     * Two backslashes followed by a recognized character should result in a
     * literal backslash plus the character (no conversion).
     */
    @ParameterizedTest(name = "[{index}] input=''{0}'' → expected=''{1}''")
    @MethodSource("consecutiveBackslashesProvider")
    void givenConsecutiveBackslashes_whenBasicEscape_thenLiteralBackslash(String input, String expected) {
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Group: Mixed recognized and unrecognized escapes.
     * Ensures that the method correctly mixes conversions and drops unknown backslashes.
     */
    @ParameterizedTest(name = "[{index}] input=''{0}'' → expected=''{1}''")
    @MethodSource("mixedEscapesProvider")
    void givenMixedEscapes_whenBasicEscape_thenCorrectCombination(String input, String expected) {
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Group: Single backslash handling.
     * A string consisting of a single backslash should be emitted unchanged.
     */
    @Test
    void givenSingleBackslash_whenBasicEscape_thenUnchanged() {
        assertEquals("\\", RegularEscapeUtil.basicEscape("\\"));
    }

    /**
     * Group: Trailing backslash after recognized escape.
     * After processing a known escape, a trailing backslash should be kept.
     */
    @Test
    void givenTrailingBackslashAfterRecognizedEscape_whenBasicEscape_thenPreserved() {
        String input = "a\\n\\";
        String expected = "a\n\\";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    /**
     * Group: Unicode‑like escape handling.
//      * The sequence {@code \u} is not a recognized escape, so the backslash is dropped.
     */
    @Test
    void givenUnicodeLikeEscape_whenBasicEscape_thenBackslashDropped() {
        String input = "a\\u0041b";
        String expected = "au0041b";
        assertEquals(expected, RegularEscapeUtil.basicEscape(input));
    }

    @Test
    void givenStringWithKnownEscapes_whenBasicEscape_thenEscapesResolved_Original() {
        // given
        String input = "\\n\\r\\t\\f\\b\\\"\\'\\\\";
        // expected: newline, carriage return, tab, form feed, backspace,
        // double quote, single quote, backslash
        String expected = "\n\r\t\f\b\"'\\";
        // when
        String result = RegularEscapeUtil.basicEscape(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    void givenStringWithMixedContent_whenBasicEscape_thenCorrectlyEscaped_Original() {
        // given
        String input = "a\\n b\\t c\\\\d\\'e\\\"f\\r";
        String expected = "a\n b\t c\\d'e\"f\r";
        // when
        String result = RegularEscapeUtil.basicEscape(input);
        // then
        assertEquals(expected, result);
    }

    @Test
    void givenStringWithUnknownEscape_whenBasicEscape_thenBackslashIsDropped_Original() {
        // given
        String input = "a\\x b\\y";
        // The implementation treats an unknown escape as the character itself,
        // discarding the preceding backslash.
        String expected = "ax by";
        // when
        String result = RegularEscapeUtil.basicEscape(input);
        // then
        assertEquals(expected, result);
    }
}