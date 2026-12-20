package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive unit tests for {@link CharSequenceToRegexMapper}.
 *
 * The tests cover every branch in {@link CharSequenceToRegexMapper#toRegex(CharSequenceState)}
 * and also verify the helper methods used to build the regular expressions.
 */
public class CharSequenceToRegexMapperTest {

    private final CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

    /**
     * Utility to create a {@link CharSequenceState} with the desired character and
     * occurrence count. The {@code occurrences} field is set via reflection because
     * the public API only exposes a constructor that takes the character.
     */
    private CharSequenceState state(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(css, occurrences);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set occurrences on CharSequenceState", e);
        }
        return css;
    }

    // ------------------------------------------------------------------------
    // Tests for the simple branches that return a static literal
    // ------------------------------------------------------------------------

    @Test
    public void testEraAndTimeZoneReturnWildcard() {
        assertEquals(".*", mapper.toRegex(state('G', 1)));
        assertEquals(".*", mapper.toRegex(state('z', 3)));
    }

    @Test
    public void testLiteralDotAndBackslash() {
        assertEquals("\\.", mapper.toRegex(state('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testBackslashThrows() {
        mapper.toRegex(state('\\', 1));
    }

    @Test
    public void testSingleQuoteSingleOccurrenceReturnsEmpty() {
        assertEquals("", mapper.toRegex(state('\'', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testSingleQuoteMultipleOccurrencesThrows() {
        mapper.toRegex(state('\'', 2));
    }

    // ------------------------------------------------------------------------
    // Tests for numeric pattern generation (year, month, day, hour, etc.)
    // ------------------------------------------------------------------------

    @Test
    public void testNumberPatternsForVariousLetters() {
        // The set of pattern letters that delegate to number(...)
        char[] numericLetters = {
                'y','w','W','D','d','F','H','k','K','h','m','s','S'
        };
        for (char c : numericLetters) {
            // 1 occurrence -> \d{1}
            assertEquals("\\d{1}", mapper.toRegex(state(c, 1)));
            // 4 occurrences -> \d{4}
            assertEquals("\\d{4}", mapper.toRegex(state(c, 4)));
        }
    }

    // ------------------------------------------------------------------------
    // Tests for month handling ('M')
    // ------------------------------------------------------------------------

    @Test
    public void testMonthOneOrTwoDigits() {
        assertEquals("\\d{1}", mapper.toRegex(state('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(state('M', 2)));
    }

    @Test
    public void testMonthShortNamesRegex() {
        // occurrences == 3 should use short month names
        String expected = mapper.getRegexForShortMonths();
        assertEquals(expected, mapper.toRegex(state('M', 3)));
    }

    @Test
    public void testMonthLongNamesRegex() {
        // occurrences >=4 should use long month names
        String expected = mapper.getRegexForLongMonths();
        assertEquals(expected, mapper.toRegex(state('M', 4)));
        assertEquals(expected, mapper.toRegex(state('M', 5)));
    }

    // ------------------------------------------------------------------------
    // Tests for day-of-week handling ('E')
    // ------------------------------------------------------------------------

    @Test
    public void testDayOfWeekShortNamesRegex() {
        // occurrences < 4 -> short weekdays
        String expected = mapper.getRegexForShortDaysOfTheWeek();
        assertEquals(expected, mapper.toRegex(state('E', 1)));
        assertEquals(expected, mapper.toRegex(state('E', 3)));
    }

    @Test
    public void testDayOfWeekLongNamesRegex() {
        // occurrences >= 4 -> long weekdays
        String expected = mapper.getRegexForLongDaysOfTheWeek();
        assertEquals(expected, mapper.toRegex(state('E', 4)));
        assertEquals(expected, mapper.toRegex(state('E', 7)));
    }

    // ------------------------------------------------------------------------
    // Tests for AM/PM handling ('a')
    // ------------------------------------------------------------------------

    @Test
    public void testAmPmRegex() {
        String expected = mapper.getRegexForAmPms();
        assertEquals(expected, mapper.toRegex(state('a', 1)));
    }

    // ------------------------------------------------------------------------
    // Tests for timezone offset ('Z')
    // ------------------------------------------------------------------------

    @Test
    public void testTimezoneRegex() {
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(state('Z', 1)));
    }

    // ------------------------------------------------------------------------
    // Tests for default (literal) handling
    // ------------------------------------------------------------------------

    @Test
    public void testDefaultSingleOccurrenceReturnsLiteral() {
        assertEquals("x", mapper.toRegex(state('x', 1)));
        assertEquals("9", mapper.toRegex(state('9', 1)));
    }

    @Test
    public void testDefaultMultipleOccurrencesReturnsQuantifiedLiteral() {
        assertEquals("x{3}", mapper.toRegex(state('x', 3)));
        assertEquals("9{5}", mapper.toRegex(state('9', 5)));
    }

    // ------------------------------------------------------------------------
    // Tests for the static helper findMinMaxLengthsInSymbols
    // ------------------------------------------------------------------------

    @Test
    public void testFindMinMaxLengthsInSymbolsTypical() {
        String[] symbols = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(new int[]{3, 3}, result);
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsWithVaryingLengths() {
        String[] symbols = {"", "A", "AB", "ABC", "ABCD"};
        // empty string should be ignored
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(new int[]{1, 4}, result);
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsAllEmpty() {
        String[] symbols = {"", "", ""};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // When all are empty, min stays MAX_VALUE, max stays 0 -> we expect {Integer.MAX_VALUE,0}
        // but such a situation is not realistic for real locale data. The method returns those raw values.
        assertEquals(Integer.MAX_VALUE, result[0]);
        assertEquals(0, result[1]);
    }

    // ------------------------------------------------------------------------
    // Integration style test: ensure that regexes produced for months and weekdays
    // actually match at least one concrete locale string.
    // ------------------------------------------------------------------------

    @Test
    public void testGeneratedMonthRegexMatchesActualMonthNames() {
        String regex = mapper.getRegexForShortMonths();
        // The regex should accept any short month name from the current locale.
        // We'll fetch a real short month name and verify.
        String[] shortMonths = mapper.symbols.getShortMonths();
        // Find a non‑empty month name (skip the sentinel at index 12)
        String sample = null;
        for (String m : shortMonths) {
            if (m != null && !m.isEmpty()) {
                sample = m;
                break;
            }
        }
        assertNotNull("Locale must provide at least one short month name", sample);
        assertTrue(sample.matches(regex));
    }

    @Test
    public void testGeneratedWeekdayRegexMatchesActualWeekdayNames() {
        String regex = mapper.getRegexForLongDaysOfTheWeek();
        String[] weekdays = mapper.symbols.getWeekdays();
        // The first element is empty (sentinel), so pick the first non‑empty.
        String sample = null;
        for (int i = 1; i < weekdays.length; i++) {
            if (!weekdays[i].isEmpty()) {
                sample = weekdays[i];
                break;
            }
        }
        assertNotNull("Locale must provide at least one weekday name", sample);
        assertTrue(sample.matches(regex));
    }
}
