package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Locale;
import java.text.DateFormatSymbols;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_Test {

    /**
     * Keep the original default locale so we can restore it after each test.
     */
    private static Locale originalDefaultLocale;

    @BeforeAll
    static void setupBeforeAll() {
        originalDefaultLocale = Locale.getDefault();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the default locale after each test that may have changed it.
        Locale.setDefault(originalDefaultLocale);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the default locale is back to what it was before the test suite ran.
        Locale.setDefault(originalDefaultLocale);
    }

    /**
     * Helper that checks all symbol arrays supplied by {@link DateFormatSymbols} contain no empty strings.
     */
    private void assertNoZeroLengthSymbols(DateFormatSymbols dfs) {
        checkArray(dfs.getShortMonths(), "ShortMonths");
        checkArray(dfs.getMonths(), "Months");
        checkArray(dfs.getShortWeekdays(), "ShortWeekdays");
        checkArray(dfs.getWeekdays(), "Weekdays");
        checkArray(dfs.getAmPmStrings(), "AmPmStrings");
    }

    private void checkArray(String[] array, String category) {
        for (String s : array) {
            assertTrue(s != null && s.length() > 0, () -> category + " contains an empty string: \"" + s + "\"");
        }
    }

    /**
     * Parses a string like "[1,3]" into an int array {1,3}.
     */
    private static int[] parseExpectedArray(String expected) {
        // Trim the surrounding brackets and split by comma.
        String trimmed = expected.replaceAll("[\\[\\]\\s]", "");
        String[] parts = trimmed.split(",");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Expected array string in format '[min,max]': " + expected);
        }
        int min = Integer.parseInt(parts[0]);
        int max = Integer.parseInt(parts[1]);
        return new int[] { min, max };
    }

    /**
     * Data provider for all cases that should return a normal int[2] result.
     */
    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// Group: findMinMaxLengthsInSymbols
        Arguments.of(new String[] { "Jan", "Feb", "Mar" }, "[3,3]", "All symbols are non‑empty and have the same length."), Arguments.of(new String[] { "", "January", "", "Feb" }, "[3,7]", "Array contains empty strings (sentinel values) and non‑empty strings."), Arguments.of(new String[] { "", "", "" }, "[2147483647,0]", "All entries are empty strings; min stays at Integer.MAX_VALUE, max stays at 0."), Arguments.of(new String[] {}, "[2147483647,0]", "Empty array – loop never runs, same sentinel values as all‑empty case."), Arguments.of(new String[] { "" }, "[2147483647,0]", "Single empty string – treated as sentinel."), Arguments.of(new String[] { "September" }, "[9,9]", "Single non‑empty string; min and max equal its length (9)."), // Group: findMinMaxLengthsInSymbols_additional
        Arguments.of(new String[] { "A", "BB", "CCC", "DD", "E" }, "[1,3]", "Array contains strings of varying lengths (1,2,3)."), Arguments.of(new String[] { "", " ", "  ", "   " }, "[1,3]", "Mix of an empty sentinel and whitespace strings."), Arguments.of(new String[] { "😀", "ab", "" }, "[2,2]", "Emoji (surrogate pair) length 2, \"ab\" length 2, empty ignored."), Arguments.of(new String[] { "January", "Feb", "Mar", "April", "May", "June", "July", "Aug", "Sep", "Oct", "Nov", "Dec", "" }, "[3,7]", "Full month list with varying lengths plus empty sentinel at index 12."), // Corrected expectation for the last case in the JSON (original comment had a mismatch)
        Arguments.of(new String[] { "é", "汉字", "test" }, "[1,4]", "Latin‑1 character length 1, Chinese word length 2, \"test\" length 4."));
    }

    /**
     * Data provider for cases that must throw NullPointerException.
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Null array itself
        Arguments.of(null, "Passing a null array should cause NullPointerException."), // Array containing a null element
        Arguments.of(new String[] { "Jan", null, "February" }, "Array contains a null element; invoking length() should throw NullPointerException."));
    }

    @Test
    void findMinMaxLengthsInSymbolsWithTrivialInputs() {
        String[] symbols = new String[] { "a", "bb", "cde" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(1, result[0], "Minimum length should be 1");
        assertEquals(3, result[1], "Maximum length should be 3");
    }

    @Test
    void emptyStringValuesAreIgnored() {
        String[] symbols = new String[] { "aaa", "", "bb" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // The empty string must be ignored, therefore min = 2 (\"bb\"), max = 3 (\"aaa\")
        assertEquals(2, result[0], "Empty strings should be ignored when computing minimum");
        assertEquals(3, result[1], "Maximum length should reflect the longest non‑empty symbol");
    }

    @Test
    void allStringsAreEmptyReturnsDefaultValues() {
        String[] symbols = new String[] { "", "", "" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // Since every entry is ignored, min stays at Integer.MAX_VALUE and max at 0.
        // The method returns those raw values; the test verifies that behaviour.
        assertEquals(Integer.MAX_VALUE, result[0], "When all entries are empty, min should stay at Integer.MAX_VALUE");
        assertEquals(0, result[1], "When all entries are empty, max should stay at 0");
    }

    @Test
    @Disabled("Locale‑specific behaviour – enable when the environment provides the expected data")
    void noneOfTheSymbolsAreOfZeroLengthForKoreanLocale() {
        Locale.setDefault(new Locale("ko", "KR"));
        assertNoZeroLengthSymbols(DateFormatSymbols.getInstance());
    }

    @Test
    @Disabled("Locale‑specific behaviour – enable when the environment provides the expected data")
    void noneOfTheSymbolsAreOfZeroLengthForSwissFrenchLocale() {
        Locale.setDefault(new Locale("fr", "CH"));
        assertNoZeroLengthSymbols(DateFormatSymbols.getInstance());
    }

    /**
     * Parameterised test that covers all normal (non‑exception) scenarios.
     *
     * @param symbols    input array passed to the method
     * @param expected   string representation of the expected int[2] result,
     *                   e.g. "[1,3]"
     * @param description human‑readable description of the case (used as test name)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideNormalCases")
    void findMinMaxLengthsInSymbols_normalCases(String[] symbols, String expected, String description) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        int[] expectedArray = parseExpectedArray(expected);
        assertArrayEquals(expectedArray, result, () -> "Failed case: " + description + " – expected " + expected + " but got [" + result[0] + "," + result[1] + "]");
    }

    /**
     * Parameterised test that verifies the method throws {@link NullPointerException}
     * for the cases where the input array is {@code null} or contains a {@code null}
     * element.
     *
     * @param symbols    input array that should trigger NPE
     * @param description description of the case (used as test name)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideExceptionCases")
    void findMinMaxLengthsInSymbols_nullPointerException(String[] symbols, String description) {
        assertThrows(NullPointerException.class, () -> CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols), () -> "Expected NullPointerException for case: " + description);
    }
}