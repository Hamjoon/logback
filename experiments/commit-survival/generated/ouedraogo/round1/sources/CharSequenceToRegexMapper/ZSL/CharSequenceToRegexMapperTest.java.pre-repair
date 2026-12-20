package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit4 test suite for {@link CharSequenceToRegexMapper}.
 * Every branch in {@code toRegex} and the helper methods are exercised.
 */
public class CharSequenceToRegexMapperTest {

    private final CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

    /** Helper to create a {@link CharSequenceState} with the desired character and occurrence count. */
    private CharSequenceState state(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        // The original class accesses css.occurrences directly, therefore the field is
        // package‑private (or public) and we can set it here.
        css.occurrences = occurrences;
        return css;
    }

    // -------------------------------------------------------------------------
    // Switch‑case branches that return a constant pattern
    // -------------------------------------------------------------------------

    @Test
    public void testEraAndTimeZone_G_and_z_ReturnWildcard() {
        assertEquals(".*", mapper.toRegex(state('G', 1)));
        assertEquals(".*", mapper.toRegex(state('z', 3)));
    }

    @Test
    public void testLiteralDot_ReturnEscapedDot() {
        assertEquals("\\.", mapper.toRegex(state('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testBackslash_ThrowsException() {
        mapper.toRegex(state('\\', 1));
    }

    @Test
    public void testSingleQuote_OneOccurrence_ReturnsEmptyString() {
        assertEquals("", mapper.toRegex(state('\'', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testSingleQuote_TooManyOccurrences_ThrowsException() {
        mapper.toRegex(state('\'', 2));
    }

    @Test
    public void testZoneOffsetZ_ReturnsSpecificPattern() {
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(state('Z', 1)));
    }

    // -------------------------------------------------------------------------
    // Number‑related fields (year, month numbers, day numbers, hour, minute, etc.)
    // -------------------------------------------------------------------------

    @Test
    public void testNumberFields_ReturnDigitPattern() {
        char[] numberChars = {
                'y','w','W','D','d','F','H','k','K','h','m','s','S'
        };
        for (char c : numberChars) {
            // test with 2 occurrences – the exact count is not important, just that we get \d{n}
            CharSequenceState css = state(c, 2);
            assertEquals("\\d{2}", mapper.toRegex(css));
        }
    }

    // -------------------------------------------------------------------------
    // Month handling – numeric, short name and long name
    // -------------------------------------------------------------------------

    @Test
    public void testMonthNumeric_OneAndTwoOccurrences() {
        assertEquals("\\d{1}", mapper.toRegex(state('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(state('M', 2)));
    }

    @Test
    public void testMonthShortNames_ThreeOccurrences() {
        // Expected regex is built by the same helper the class uses.
        String expected = mapper.getRegexForShortMonths();
        assertEquals(expected, mapper.toRegex(state('M', 3)));
    }

    @Test
    public void testMonthLongNames_FourOrMoreOccurrences() {
        // Use 4 occurrences – any value >=4 should delegate to long‑month regex.
        String expected = mapper.getRegexForLongMonths();
        assertEquals(expected, mapper.toRegex(state('M', 4)));
    }

    // -------------------------------------------------------------------------
    // Day‑of‑week handling – short vs long names
    // -------------------------------------------------------------------------

    @Test
    public void testDayOfWeekShort_OneToThreeOccurrences() {
        // 3 occurrences should trigger short‑day regex.
        String expected = mapper.getRegexForShortDaysOfTheWeek();
        assertEquals(expected, mapper.toRegex(state('E', 3)));
    }

    @Test
    public void testDayOfWeekLong_FourOrMoreOccurrences() {
        // 4 occurrences should trigger long‑day regex.
        String expected = mapper.getRegexForLongDaysOfTheWeek();
        assertEquals(expected, mapper.toRegex(state('E', 4)));
    }

    // -------------------------------------------------------------------------
    // AM/PM handling
    // -------------------------------------------------------------------------

    @Test
    public void testAmPm_ReturnsRegexForAmPmStrings() {
        String expected = mapper.getRegexForAmPms();
        assertEquals(expected, mapper.toRegex(state('a', 1)));
    }

    // -------------------------------------------------------------------------
    // Default (literal) handling
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultSingleOccurrence_ReturnsLiteralChar() {
        CharSequenceState css = state('X', 1);
        assertEquals("X", mapper.toRegex(css));
    }

    @Test
    public void testDefaultMultipleOccurrences_ReturnsQuantifiedLiteral() {
        CharSequenceState css = state('Q', 5);
        assertEquals("Q{5}", mapper.toRegex(css));
    }

    // -------------------------------------------------------------------------
    // Helper static method findMinMaxLengthsInSymbols
    // -------------------------------------------------------------------------

    @Test
    public void testFindMinMaxLengthsInSymbols_VariousLengths() {
        String[] symbols = {
                "",        // sentinel – should be ignored
                "A",       // length 1
                "BB",      // length 2
                "CCC",     // length 3
                "DDDD",    // length 4
                "EEEE",    // length 4 (max stays 4)
                ""         // another sentinel
        };
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertThat(minMax, is(arrayContaining(1, 4)));
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_AllEmpty_ShouldReturnMaxZeroAndMinMaxValue() {
        String[] symbols = {"", "", ""};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // According to implementation, min stays Integer.MAX_VALUE, max stays 0.
        assertEquals(Integer.MAX_VALUE, minMax[0]);
        assertEquals(0, minMax[1]);
    }
}
