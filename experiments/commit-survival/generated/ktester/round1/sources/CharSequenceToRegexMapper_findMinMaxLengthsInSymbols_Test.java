package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_Test {

    private static Stream<Arguments> typicalCasesProvider() {
        return Stream.of(// ["Jan", "February", "Mar", "April", "May"] → lengths 3,8,3,5,3
        Arguments.of(new String[] { "Jan", "February", "Mar", "April", "May" }, 3, 8), // ["a","ab","abc","abcd"] → lengths 1‑4
        Arguments.of(new String[] { "a", "ab", "abc", "abcd" }, 1, 4));
    }

    private static Stream<Arguments> emptyStringsHandlingProvider() {
        return Stream.of(// ['', 'Jan', '', 'Feb', 'Mar'] → only "Jan","Feb","Mar" (len 3)
        Arguments.of(new String[] { "", "Jan", "", "Feb", "Mar" }, 3, 3), // ['', '', ''] → all empty → sentinel values
        Arguments.of(new String[] { "", "", "" }, Integer.MAX_VALUE, 0));
    }

    private static Stream<Arguments> singleElementArraysProvider() {
        return Stream.of(// ['September'] → length 9
        Arguments.of(new String[] { "September" }, 9, 9), // [''] → empty, sentinel values
        Arguments.of(new String[] { "" }, Integer.MAX_VALUE, 0));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// null array
        Arguments.of(null, NullPointerException.class), // array containing a null element
        Arguments.of(new String[] { "Jan", null, "Feb" }, NullPointerException.class));
    }

    private static Stream<Arguments> edgeCaseEmptyArrayProvider() {
        return Stream.of(Arguments.of(new String[] {}, Integer.MAX_VALUE, 0));
    }

    private static Stream<Arguments> mixedEmptyAndVaryingLengthsProvider() {
        return Stream.of(// ['', 'January', 'Feb'] → lengths 7 and 3
        Arguments.of(new String[] { "", "January", "Feb" }, 3, 7));
    }

    private static Stream<Arguments> whitespaceStringsProvider() {
        return Stream.of(// [' ', '  ', '\t'] → lengths 1,2,1
        Arguments.of(new String[] { " ", "  ", "\t" }, 1, 2));
    }

    private static Stream<Arguments> unicodeSurrogatePairProvider() {
        return Stream.of(// ['a', '😀'] → 'a' length 1, emoji length 2 (surrogate pair)
        Arguments.of(new String[] { "a", "😀" }, 1, 2));
    }

    private static Stream<Arguments> veryLongStringProvider() {
        // Build a string of length 1000 programmatically to keep the source readable
        String longString = "x".repeat(1000);
        return Stream.of(Arguments.of(new String[] { "short", longString }, 5, 1000));
    }

    @Test
    void findMinMaxLengthsInSymbolsWithMixedLengths() {
        String[] symbols = new String[] { "a", "bb", "ccc", "dddd" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(1, result[0], "Minimum length should be 1");
        assertEquals(4, result[1], "Maximum length should be 4");
    }

    @Test
    void emptyStringValuesShouldBeIgnored() {
        String[] symbols = new String[] { "aaa", "", "bb", "" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // Empty strings are ignored, so min = 2 (\"bb\"), max = 3 (\"aaa\")
        assertEquals(2, result[0], "Minimum length should ignore empty strings");
        assertEquals(3, result[1], "Maximum length should ignore empty strings");
    }

    @Test
    void allSymbolsEmptyShouldReturnSentinelValues() {
        String[] symbols = new String[] { "", "", "" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // No non‑empty symbols -> min stays Integer.MAX_VALUE, max stays 0
        assertEquals(Integer.MAX_VALUE, result[0], "Min should be MAX_VALUE when no non‑empty symbols");
        assertEquals(0, result[1], "Max should be 0 when no non‑empty symbols");
    }

    @Test
    void singleSymbolReturnsItsLengthForBothMinAndMax() {
        String[] symbols = new String[] { "xyz" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(3, result[0], "Min should equal the single symbol length");
        assertEquals(3, result[1], "Max should equal the single symbol length");
    }

    @Test
    void nullArrayShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(null);
        });
    }

    @Test
    void arrayContainingNullElementsShouldThrowNullPointerException() {
        String[] symbols = new String[] { "a", null, "bb" };
        assertThrows(NullPointerException.class, () -> {
            CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        });
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("typicalCasesProvider")
    @DisplayName("Typical cases – mixed length strings")
    void typicalCases(String[] symbols, int expectedMin, int expectedMax) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(expectedMin, result[0], () -> "Expected minimum length " + expectedMin + " but got " + result[0]);
        assertEquals(expectedMax, result[1], () -> "Expected maximum length " + expectedMax + " but got " + result[1]);
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("emptyStringsHandlingProvider")
    @DisplayName("Empty strings handling – sentinel values")
    void emptyStringsHandling(String[] symbols, int expectedMin, int expectedMax) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(expectedMin, result[0], () -> "Min should be " + expectedMin + " when empty strings are ignored");
        assertEquals(expectedMax, result[1], () -> "Max should be " + expectedMax + " when empty strings are ignored");
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("singleElementArraysProvider")
    @DisplayName("Single element arrays")
    void singleElementArrays(String[] symbols, int expectedMin, int expectedMax) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(expectedMin, result[0], () -> "Single element min should be " + expectedMin);
        assertEquals(expectedMax, result[1], () -> "Single element max should be " + expectedMax);
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("exceptionCasesProvider")
    @DisplayName("Exception cases")
    void exceptionCases(String[] symbols, Class<? extends Throwable> expectedException) {
        Executable exec = () -> CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertThrows(expectedException, exec, () -> "Expected " + expectedException.getSimpleName() + " for input: " + java.util.Arrays.toString(symbols));
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("edgeCaseEmptyArrayProvider")
    @DisplayName("Edge case – empty array")
    void edgeCaseEmptyArray(String[] symbols, int expectedMin, int expectedMax) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(expectedMin, result[0], "Empty array should leave min as Integer.MAX_VALUE");
        assertEquals(expectedMax, result[1], "Empty array should leave max as 0");
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("mixedEmptyAndVaryingLengthsProvider")
    @DisplayName("Mixed empty and varying lengths")
    void mixedEmptyAndVaryingLengths(String[] symbols, int expectedMin, int expectedMax) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(expectedMin, result[0], "Min should reflect the shortest non‑empty string");
        assertEquals(expectedMax, result[1], "Max should reflect the longest non‑empty string");
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("whitespaceStringsProvider")
    @DisplayName("Whitespace strings handling")
    void whitespaceStringsHandling(String[] symbols, int expectedMin, int expectedMax) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(expectedMin, result[0], "Whitespace strings are non‑empty; min should be the smallest length");
        assertEquals(expectedMax, result[1], "Whitespace strings are non‑empty; max should be the largest length");
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("unicodeSurrogatePairProvider")
    @DisplayName("Unicode surrogate pair handling")
    void unicodeSurrogatePairHandling(String[] symbols, int expectedMin, int expectedMax) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(expectedMin, result[0], "Minimum length should be based on code unit count");
        assertEquals(expectedMax, result[1], "Maximum length should count surrogate pairs as length 2");
    }

    @ParameterizedTest(name = "[{index}] symbols={0}")
    @MethodSource("veryLongStringProvider")
    @DisplayName("Very long string vs short string")
    void veryLongStringVsShortString(String[] symbols, int expectedMin, int expectedMax) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(expectedMin, result[0], "Minimum should be the length of the short string");
        assertEquals(expectedMax, result[1], "Maximum should be the length of the very long string");
    }
}
