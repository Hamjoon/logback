package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.text.DateFormatSymbols;

// Mockito not actually required, but kept per template
@ExtendWith(MockitoExtension.class)
class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_Test {

    private static Locale originalDefaultLocale;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original default locale so we can restore it later.
        originalDefaultLocale = Locale.getDefault();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any locale changes performed by a test are reverted.
        Locale.setDefault(originalDefaultLocale);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original locale as a safety net.
        Locale.setDefault(originalDefaultLocale);
    }

    private void assertNoEmptyStrings(String[] array, String category) {
        for (String s : array) {
            assertNotNull(s, category + " contains a null entry");
            assertTrue(s.length() > 0, () -> category + " contains an empty string: \"" + s + "\"");
        }
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// All entries are empty strings
        Arguments.of(new String[] { "", "", "" }, new int[] { Integer.MAX_VALUE, 0 }), // Mixed empty and non‑empty strings where all non‑empty strings have length 3
        Arguments.of(new String[] { "Jan", "Feb", "Mar", "" }, new int[] { 3, 3 }), // Empty string + strings of different lengths
        Arguments.of(new String[] { "", "September", "May", "Oct" }, new int[] { 3, 9 }), // Single non‑empty element
        Arguments.of(new String[] { "January" }, new int[] { 7, 7 }), // Single empty string
        Arguments.of(new String[] { "" }, new int[] { Integer.MAX_VALUE, 0 }));
    }

    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(// The whole array reference is null
        Arguments.of((String[]) null), // Array contains a null element
        Arguments.of(new String[] { null, "Jan", "" }));
    }

    private static String arrayToString(int[] arr) {
        if (arr == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
            if (i < arr.length - 1)
                sb.append(", ");
        }
        sb.append(']');
        return sb.toString();
    }

    private static String arrayToString(String[] arr) {
        if (arr == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i] == null ? "null" : "\"" + arr[i] + "\"");
            if (i < arr.length - 1)
                sb.append(", ");
        }
        sb.append(']');
        return sb.toString();
    }

    @Test
    void findMinMaxLengthsInSymbolsWithTypicalValues() {
        String[] symbols = { "Jan", "Feb", "Mar", "Apr" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(3, result[0], "Minimum length should be 3");
        assertEquals(3, result[1], "Maximum length should be 3");
    }

    @Test
    void findMinMaxLengthsInSymbolsWithVaryingLengths() {
        String[] symbols = { "a", "bb", "ccc", "dddd" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(1, result[0], "Minimum length should be 1");
        assertEquals(4, result[1], "Maximum length should be 4");
    }

    @Test
    void emptyStringValuesAreIgnored() {
        String[] symbols = { "hello", "", "world", "" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(5, result[0], "Empty strings must be ignored, min length = 5");
        assertEquals(5, result[1], "Empty strings must be ignored, max length = 5");
    }

    @Test
    void allElementsEmptyShouldReturnSentinelValues() {
        String[] symbols = { "", "", "" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // According to the implementation, min stays Integer.MAX_VALUE and max stays 0.
        assertEquals(Integer.MAX_VALUE, result[0], "When all entries are empty, min should stay at sentinel");
        assertEquals(0, result[1], "When all entries are empty, max should stay at sentinel");
    }

    @Test
    void singleNonEmptyElement() {
        String[] symbols = { "singleton" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertEquals(9, result[0]);
        assertEquals(9, result[1]);
    }

    @Test
    void localeSpecificSymbolsDoNotContainEmptyStrings() {
        // This test mirrors the disabled tests in the original suite but keeps it enabled.
        // It verifies that for a non‑English locale the DateFormatSymbols arrays contain
        // no empty strings, which indirectly confirms that the method will never see
        // an empty string coming from those sources.
        // Swiss French
        Locale.setDefault(new Locale("fr", "CH"));
        DateFormatSymbols dfs = DateFormatSymbols.getInstance();
        // Short weekdays, weekdays, AM/PM strings – all should be non‑empty.
        assertAll(() -> assertNoEmptyStrings(dfs.getShortWeekdays(), "ShortWeekdays"), () -> assertNoEmptyStrings(dfs.getWeekdays(), "Weekdays"), () -> assertNoEmptyStrings(dfs.getAmPmStrings(), "AmPmStrings"));
    }

    /**
     * Normal (non‑exceptional) cases covering empty strings, mixed lengths,
     * and single‑element arrays.
     */
    @ParameterizedTest(name = "{index} => symbols={0}, expected={1}")
    @MethodSource("normalCasesProvider")
    @DisplayName("Normal Cases for findMinMaxLengthsInSymbols")
    void findMinMaxLengthsInSymbols_NormalCases(String[] symbols, int[] expected) {
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(expected, result, () -> "Expected " + arrayToString(expected) + " but got " + arrayToString(result));
    }

    /**
     * Cases where the method is expected to throw a {@link NullPointerException}.
     */
    @ParameterizedTest(name = "{index} => symbols={0}")
    @MethodSource("nullInputProvider")
    @DisplayName("Null Input Cases for findMinMaxLengthsInSymbols")
    void findMinMaxLengthsInSymbols_NullInputCases(String[] symbols) {
        assertThrows(NullPointerException.class, () -> CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols), "Expected NullPointerException for input: " + arrayToString(symbols));
    }
}