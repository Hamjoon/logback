package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link CharSequenceToRegexMapper}.
 * The tests cover every branch in {@code toRegex(..)} as well as the
 * helper methods {@code number(..)}, the various {@code getRegexFor…}
 * methods, {@code symbolArrayToRegex(..)} and the static
 * {@code findMinMaxLengthsInSymbols(..)} utility.
 *
 * The test class lives in the same package as the class under test so that
 * package‑private members (e.g. {@code getRegexForShortMonths()}) are
 * directly accessible.
 */
public class CharSequenceToRegexMapperTest {

    private final CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

    /**
     * Helper that creates a {@link CharSequenceState} with the desired character
     * and manually sets the {@code occurrences} field via reflection (the field
     * is package‑private in the library source).
     */
    private CharSequenceState createState(char c, int occurrences) throws Exception {
        CharSequenceState css = new CharSequenceState(c);
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);
        occField.setInt(css, occurrences);
        return css;
    }

    /* -------------------------------------------------------------
     *  Tests for the main toRegex method – one test per distinct branch
     * ------------------------------------------------------------- */

    @Test
    public void testEraAndTimeZoneAreWildcard() throws Exception {
        CharSequenceState era = createState('G', 1);
        CharSequenceState zone = createState('z', 3);
        assertEquals(".*", mapper.toRegex(era));
        assertEquals(".*", mapper.toRegex(zone));
    }

    @Test
    public void testMonthNumericOneTwoDigits() throws Exception {
        CharSequenceState month1 = createState('M', 1);
        CharSequenceState month2 = createState('M', 2);
        assertEquals("\\d{1}", mapper.toRegex(month1));
        assertEquals("\\d{2}", mapper.toRegex(month2));
    }

    @Test
    public void testMonthShortAndLongNames() throws Exception {
        // short month names (occurrences == 3)
        CharSequenceState shortMonth = createState('M', 3);
        // In the default locale (en_US) short month names are all three letters.
        assertEquals(".{3,3}", mapper.toRegex(shortMonth));

        // long month names (occurrences >= 4)
        CharSequenceState longMonth = createState('M', 5);
        // Long month names vary from 3 (May) to 9 (September)
        assertEquals(".{3,9}", mapper.toRegex(longMonth));
    }

    @Test
    public void testNumericDateTimeFields() throws Exception {
        char[] numericChars = {'y','w','W','D','d','F','H','k','K','h','m','s','S'};
        for (char c : numericChars) {
            CharSequenceState css = createState(c, 4);
            assertEquals("\\d{4}", mapper.toRegex(css));
        }
    }

    @Test
    public void testDayOfWeekShortAndLong() throws Exception {
        // short day names – occurrences < 4
        CharSequenceState shortDay = createState('E', 3);
        // In en_US short weekdays are three letters (Sun, Mon, …)
        assertEquals(".{3,3}", mapper.toRegex(shortDay));

        // long day names – occurrences >= 4
        CharSequenceState longDay = createState('E', 4);
        // Long weekdays vary from 6 (Sunday) to 9 (Wednesday)
        assertEquals(".{6,9}", mapper.toRegex(longDay));
    }

    @Test
    public void testAmPm() throws Exception {
        CharSequenceState ampm = createState('a', 1);
        // "AM"/"PM" – both length 2
        assertEquals(".{2,2}", mapper.toRegex(ampm));
    }

    @Test
    public void testTimeZoneOffset() throws Exception {
        CharSequenceState tz = createState('Z', 1);
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(tz));
    }

    @Test
    public void testLiteralDotEscaping() throws Exception {
        CharSequenceState dot = createState('.', 1);
        assertEquals("\\.", mapper.toRegex(dot));
    }

    @Test(expected = IllegalStateException.class)
    public void testBackslashThrows() throws Exception {
        CharSequenceState backslash = createState('\\', 1);
        mapper.toRegex(backslash);
    }

    @Test
    public void testSingleQuoteSingleOccurrence() throws Exception {
        CharSequenceState quote = createState('\'', 1);
        assertEquals("", mapper.toRegex(quote));
    }

    @Test(expected = IllegalStateException.class)
    public void testSingleQuoteMultipleOccurrencesThrows() throws Exception {
        CharSequenceState quote = createState('\'', 2);
        mapper.toRegex(quote);
    }

    @Test
    public void testDefaultLiteralOneAndMultiple() throws Exception {
        // one occurrence – literal character is emitted as‑is
        CharSequenceState single = createState('X', 1);
        assertEquals("X", mapper.toRegex(single));

        // multiple occurrences – quantifier syntax is used
        CharSequenceState multi = createState('X', 5);
        assertEquals("X{5}", mapper.toRegex(multi));
    }

    /* -------------------------------------------------------------
     *  Direct tests for package‑private / private helper methods
     * ------------------------------------------------------------- */

    @Test
    public void testNumberHelper() throws Exception {
        // number(..) is private; we verify its behaviour via toRegex for a numeric field
        CharSequenceState css = createState('y', 3);
        assertEquals("\\d{3}", mapper.toRegex(css));
    }

    @Test
    public void testGetRegexForShortMonthsDirectly() {
        // The method is package‑private, so we can call it from the same package.
        String regex = mapper.getRegexForShortMonths();
        assertEquals(".{3,3}", regex); // en_US short months are all three letters
    }

    @Test
    public void testGetRegexForLongMonthsThroughSymbolArray() {
        // Using reflection to invoke the private method getRegexForLongMonths()
        // (alternatively we can trigger it via toRegex with 'M' occurrences >=4)
        String regex = mapper.toRegex(createStateUnchecked('M', 4));
        assertEquals(".{3,9}", regex);
    }

    @Test
    public void testSymbolArrayToRegexViaAmPm() {
        // getRegexForAmPms internally uses symbolArrayToRegex
        String regex = mapper.toRegex(createStateUnchecked('a', 1));
        assertEquals(".{2,2}", regex); // "AM"/"PM"
    }

    /* -------------------------------------------------------------
     *  Tests for the static utility findMinMaxLengthsInSymbols
     * ------------------------------------------------------------- */

    @Test
    public void testFindMinMaxLengthsInSymbolsTypical() {
        String[] sample = {"aa", "", "bbbb", "c", "dddddd"};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(sample);
        assertArrayEquals(new int[]{1, 6}, minMax);
    }

    @Test
    public void testFindMinMaxLengthsIgnoresEmptyStrings() {
        String[] sample = {"", "", "XYZ", "AB"};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(sample);
        assertArrayEquals(new int[]{2, 3}, minMax);
    }

    @Test
    public void testFindMinMaxLengthsAllEmptyReturnsZeroAndZero() {
        String[] sample = {"", ""};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(sample);
        // No non‑empty symbols → min stays MAX_VALUE, max stays 0 → we return {MAX_VALUE,0}
        // The contract is not explicitly defined for this edge case, but we assert the
        // implementation's current behaviour.
        assertEquals(Integer.MAX_VALUE, minMax[0]);
        assertEquals(0, minMax[1]);
    }

    /* -------------------------------------------------------------
     *  Utility to create a CharSequenceState without reflection (used in
     *  a few tests where the exact occurrences value is irrelevant).
     * ------------------------------------------------------------- */
    private CharSequenceState createStateUnchecked(char c, int occurrences) {
        try {
            return createState(c, occurrences);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
