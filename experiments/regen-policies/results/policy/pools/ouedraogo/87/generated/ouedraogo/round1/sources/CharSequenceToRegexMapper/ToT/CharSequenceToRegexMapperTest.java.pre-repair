package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceToRegexMapperTest {

    private final CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

    // -------------------------------------------------------------------------
    // Helper to create a CharSequenceState with a given character and occurrences
    // -------------------------------------------------------------------------
    private CharSequenceState state(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        // CharSequenceState lives in the same package, so we can set the package‑private field directly
        css.occurrences = occurrences;
        return css;
    }

    // -------------------------------------------------------------------------
    // 1. Simple literals that map to ".*"
    // -------------------------------------------------------------------------
    @Test
    public void testEraAndTimeZoneMapToWildcard() {
        assertEquals(".*", mapper.toRegex(state('G', 1)));
        assertEquals(".*", mapper.toRegex(state('z', 5)));
    }

    // -------------------------------------------------------------------------
    // 2. Numeric fields – should produce a \d{n} pattern
    // -------------------------------------------------------------------------
    @Test
    public void testNumericFieldsProduceDigitRegex() {
        char[] numericChars = { 'y', 'w', 'W', 'D', 'd', 'F', 'H', 'k', 'K', 'h', 'm', 's', 'S' };
        for (char c : numericChars) {
            assertEquals("\\d{2}", mapper.toRegex(state(c, 2)));
            assertEquals("\\d{4}", mapper.toRegex(state(c, 4)));
        }
    }

    // -------------------------------------------------------------------------
    // 3. Month field – different behaviours depending on occurrences
    // -------------------------------------------------------------------------
    @Test
    public void testMonthFieldShortNumeric() {
        // 1 or 2 occurrences → numeric month
        assertEquals("\\d{1}", mapper.toRegex(state('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(state('M', 2)));
    }

    @Test
    public void testMonthFieldShortTextual() {
        // 3 occurrences → short month names (e.g., Jan, Feb, Sep)
        String regex = mapper.toRegex(state('M', 3));
        // Typical short month lengths are 3 or 4 (Sept)
        assertEquals(".{3,4}", regex);
        // Verify that a known short month matches the regex
        assertTrue("Jan".matches(regex));
        assertTrue("Sept".matches(regex));
    }

    @Test
    public void testMonthFieldLongTextual() {
        // 4 or more occurrences → long month names (e.g., January, September)
        String regex = mapper.toRegex(state('M', 4));
        // Long month lengths are usually 7‑9
        assertEquals(".{7,9}", regex);
        assertTrue("January".matches(regex));
        assertTrue("September".matches(regex));
    }

    // -------------------------------------------------------------------------
    // 4. Day of week field – short vs long names
    // -------------------------------------------------------------------------
    @Test
    public void testDayOfWeekShort() {
        // 1‑3 occurrences → short weekdays
        String regex = mapper.toRegex(state('E', 3));
        assertEquals(".{3,3}", regex);
        assertTrue("Mon".matches(regex));
        assertTrue("Sun".matches(regex));
    }

    @Test
    public void testDayOfWeekLong() {
        // 4 or more occurrences → long weekdays
        String regex = mapper.toRegex(state('E', 4));
        // Long weekday names vary from 6 (Sunday) to 9 (Wednesday)
        assertEquals(".{6,9}", regex);
        assertTrue("Wednesday".matches(regex));
        assertTrue("Sunday".matches(regex));
    }

    // -------------------------------------------------------------------------
    // 5. AM/PM field
    // -------------------------------------------------------------------------
    @Test
    public void testAmPmField() {
        String regex = mapper.toRegex(state('a', 1));
        // In most locales AM/PM are two characters long
        assertEquals(".{2,2}", regex);
        assertTrue("AM".matches(regex));
        assertTrue("PM".matches(regex));
    }

    // -------------------------------------------------------------------------
    // 6. Time‑zone offset field
    // -------------------------------------------------------------------------
    @Test
    public void testTimeZoneOffsetField() {
        String regex = mapper.toRegex(state('Z', 1));
        assertEquals("(\\+|-)\\d{4}", regex);
        assertTrue("+0800".matches(regex));
        assertTrue("-0530".matches(regex));
    }

    // -------------------------------------------------------------------------
    // 7. Literal punctuation
    // -------------------------------------------------------------------------
    @Test
    public void testLiteralDot() {
        assertEquals("\\.", mapper.toRegex(state('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testIllegalBackslashThrows() {
        mapper.toRegex(state('\\', 1));
    }

    // -------------------------------------------------------------------------
    // 8. Single quote handling
    // -------------------------------------------------------------------------
    @Test
    public void testSingleQuoteSingleOccurrenceReturnsEmpty() {
        assertEquals("", mapper.toRegex(state('\'', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testSingleQuoteMultipleOccurrencesThrows() {
        mapper.toRegex(state('\'', 2));
    }

    // -------------------------------------------------------------------------
    // 9. Default handling – literal characters and repetitions
    // -------------------------------------------------------------------------
    @Test
    public void testDefaultSingleOccurrenceReturnsLiteral() {
        assertEquals("X", mapper.toRegex(state('X', 1)));
    }

    @Test
    public void testDefaultMultipleOccurrencesReturnsCurlyBraceQuantifier() {
        assertEquals("X{5}", mapper.toRegex(state('X', 5)));
    }

    // -------------------------------------------------------------------------
    // 10. Static utility – findMinMaxLengthsInSymbols
    // -------------------------------------------------------------------------
    @Test
    public void testFindMinMaxLengthsInSymbolsTypical() {
        String[] months = { "Jan", "February", "Mar", "April", "", "June" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(months);
        // lengths: 3,8,3,5,0(skip),4 => min=3, max=8
        assertArrayEquals(new int[]{3,8}, result);
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsAllEmpty() {
        String[] empty = { "", "", "" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(empty);
        // No non‑empty strings: min stays Integer.MAX_VALUE, max stays 0
        assertArrayEquals(new int[]{Integer.MAX_VALUE, 0}, result);
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsWithSentinelValues() {
        // The first element (index 0) of weekdays array is empty per the JDK spec
        String[] weekdays = { "", "Sunday", "Monday", "Tue", "Wednesday", "Thu", "Friday", "Sat" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(weekdays);
        // lengths considered: 6,6,3,9,3,6,3 => min=3, max=9
        assertArrayEquals(new int[]{3,9}, result);
    }
}
