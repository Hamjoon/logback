package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive tests for {@link CharSequenceToRegexMapper}.
 */
public class CharSequenceToRegexMapperTest {

    private final CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

    /**
     * Helper that creates a {@link CharSequenceState} with the desired character
     * and occurrences count. The {@code occurrences} field is package‑private in
     * the real library, therefore we set it via reflection.
     */
    private CharSequenceState state(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(css, occurrences);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return css;
    }

    // -----------------------------------------------------------------------
    // Tests for the switch branches of toRegex()
    // -----------------------------------------------------------------------

    @Test
    public void testEraAndTimeZone() {
        assertEquals(".*", mapper.toRegex(state('G', 1)));
        assertEquals(".*", mapper.toRegex(state('z', 2)));
    }

    @Test
    public void testMonthNumericAndText() {
        // numeric month (1 or 2 occurrences)
        assertEquals("\\d{1}", mapper.toRegex(state('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(state('M', 2)));

        // short month names (3 occurrences)
        String expectedShort = mapper.getRegexForShortMonths();
        assertEquals(expectedShort, mapper.toRegex(state('M', 3)));

        // long month names (4 or more occurrences)
        String expectedLong = mapper.getRegexForLongMonths();
        assertEquals(expectedLong, mapper.toRegex(state('M', 4)));
        assertEquals(expectedLong, mapper.toRegex(state('M', 5)));
    }

    @Test
    public void testNumericDateFields() {
        // choose a representative numeric pattern: year with 4 digits
        assertEquals("\\d{4}", mapper.toRegex(state('y', 4)));
        // week in year (2 digits)
        assertEquals("\\d{2}", mapper.toRegex(state('w', 2)));
        // day of month (2 digits)
        assertEquals("\\d{2}", mapper.toRegex(state('d', 2)));
        // hour (24‑hour clock, 2 digits)
        assertEquals("\\d{2}", mapper.toRegex(state('H', 2)));
        // minute (2 digits)
        assertEquals("\\d{2}", mapper.toRegex(state('m', 2)));
        // second (2 digits)
        assertEquals("\\d{2}", mapper.toRegex(state('s', 2)));
        // millisecond (3 digits)
        assertEquals("\\d{3}", mapper.toRegex(state('S', 3)));
    }

    @Test
    public void testDayOfWeekShortAndLong() {
        // short day names (E with 3 occurrences)
        String shortRegex = mapper.getRegexForShortDaysOfTheWeek();
        assertEquals(shortRegex, mapper.toRegex(state('E', 3)));

        // long day names (E with 4 occurrences)
        String longRegex = mapper.getRegexForLongDaysOfTheWeek();
        assertEquals(longRegex, mapper.toRegex(state('E', 4)));
    }

    @Test
    public void testAmPm() {
        String amPmRegex = mapper.getRegexForAmPms();
        assertEquals(amPmRegex, mapper.toRegex(state('a', 1)));
    }

    @Test
    public void testTimeZoneOffset() {
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(state('Z', 1)));
    }

    @Test
    public void testLiteralDot() {
        assertEquals("\\.", mapper.toRegex(state('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testIllegalBackslash() {
        mapper.toRegex(state('\\', 1));
    }

    @Test
    public void testSingleQuoteHandling() {
        // one single quote -> empty string
        assertEquals("", mapper.toRegex(state('\'', 1)));

        // more than one single quote -> exception
        try {
            mapper.toRegex(state('\'', 2));
            fail("Expected IllegalStateException for multiple single quotes");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many single quotes"));
        }
    }

    @Test
    public void testDefaultCase() {
        // occurrence == 1 returns the literal character
        assertEquals("X", mapper.toRegex(state('X', 1)));

        // occurrence > 1 returns the character with a quantifier
        assertEquals("X{3}", mapper.toRegex(state('X', 3)));
        assertEquals("Y{5}", mapper.toRegex(state('Y', 5)));
    }

    // -----------------------------------------------------------------------
    // Tests for helper methods (public where possible, static otherwise)
    // -----------------------------------------------------------------------

    @Test
    public void testGetRegexForShortMonthsDirectly() {
        // The direct method must match the value produced via toRegex()
        String viaToRegex = mapper.toRegex(state('M', 3));
        assertEquals(viaToRegex, mapper.getRegexForShortMonths());
    }

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Normal case
        String[] months = { "Jan", "February", "Mar", "Apr" };
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(months);
        assertArrayEquals(new int[]{3, 8}, minMax);

        // With empty sentinel values (should be ignored)
        String[] withEmpty = { "", "May", "", "September", "" };
        int[] minMax2 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(withEmpty);
        assertArrayEquals(new int[]{3, 9}, minMax2);

        // All entries empty – the method returns MAX_VALUE and 0 per its contract
        String[] allEmpty = { "", "" };
        int[] minMax3 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(allEmpty);
        assertEquals(Integer.MAX_VALUE, minMax3[0]);
        assertEquals(0, minMax3[1]);
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks for the generated regex patterns
    // -----------------------------------------------------------------------

    @Test
    public void testRegexPatternLengthsAreReasonable() {
        // The regex for short weekdays should accept at least 2 characters (e.g., "Mo")
        String shortWeekDays = mapper.getRegexForShortDaysOfTheWeek();
        assertThat(shortWeekDays, matchesPattern("^\\.\\{\\d+,\\d+\\}$"));
    }

    @Test
    public void testNumberHelperProducesCorrectPattern() throws Exception {
        // Use reflection to invoke the private number method for extra confidence
        java.lang.reflect.Method m = CharSequenceToRegexMapper.class.getDeclaredMethod("number", int.class);
        m.setAccessible(true);
        String result = (String) m.invoke(mapper, 4);
        assertEquals("\\d{4}", result);
    }
}
