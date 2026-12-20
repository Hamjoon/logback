package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link CharSequenceToRegexMapper}.
 *
 * The tests cover:
 * <ul>
 *   <li>All branches of {@code toRegex}</li>
 *   <li>Utility methods {@code number}, {@code getRegexForShortMonths},
 *       {@code getRegexForLongMonths}, {@code getRegexForShortDaysOfTheWeek},
 *       {@code getRegexForLongDaysOfTheWeek}, {@code getRegexForAmPms}</li>
 *   <li>Static helper {@code findMinMaxLengthsInSymbols}</li>
 *   <li>Exceptional situations (illegal characters, too many quotes)</li>
 * </ul>
 *
 * The {@link CharSequenceState} class only exposes a constructor that takes the
 * character.  Its {@code occurrences} field is package‑private, therefore the
 * tests set it via reflection to simulate the various repetition counts that
 * {@code toRegex} expects.
 */
public class CharSequenceToRegexMapperTest {

    private final CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

    /**
     * Helper that creates a {@link CharSequenceState} with the given character
     * and the required number of occurrences.
     */
    private CharSequenceState css(char c, int occurrences) throws Exception {
        CharSequenceState css = new CharSequenceState(c);
        // The field is package‑private (default) in the production code,
        // but we use reflection to be safe if it becomes private later.
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);
        occField.setInt(css, occurrences);
        return css;
    }

    /* --------------------------------------------------------------------- */
    /* number() tests                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNumberRegex() {
        // Directly test the private helper via reflection (or simply through toRegex)
        // Use a pattern that triggers the 'number' branch: e.g., year 'y' with 4 occurrences.
        CharSequenceState css = null;
        try {
            css = css('y', 4);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        assertEquals("\\d{4}", mapper.toRegex(css));
    }

    /* --------------------------------------------------------------------- */
    /* Simple literal characters (default branch)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLiteralSingleOccurrence() throws Exception {
        CharSequenceState css = css('X', 1);
        assertEquals("X", mapper.toRegex(css));
    }

    @Test
    public void testLiteralMultipleOccurrences() throws Exception {
        CharSequenceState css = css('X', 3);
        assertEquals("X{3}", mapper.toRegex(css));
    }

    /* --------------------------------------------------------------------- */
    /* Escape characters and illegal characters                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEscapeDot() throws Exception {
        CharSequenceState css = css('.', 1);
        assertEquals("\\.", mapper.toRegex(css));
    }

    @Test(expected = IllegalStateException.class)
    public void testBackslashIllegal() throws Exception {
        CharSequenceState css = css('\\', 1);
        mapper.toRegex(css); // should throw
    }

    /* --------------------------------------------------------------------- */
    /* Single quote handling                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSingleQuoteSingleOccurrence() throws Exception {
        CharSequenceState css = css('\'', 1);
        assertEquals("", mapper.toRegex(css));
    }

    @Test(expected = IllegalStateException.class)
    public void testSingleQuoteTooMany() throws Exception {
        CharSequenceState css = css('\'', 2);
        mapper.toRegex(css);
    }

    /* --------------------------------------------------------------------- */
    /* Era (G) and Timezone (z) – both map to ".*"                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEraAndTimezoneWildcard() throws Exception {
        CharSequenceState era = css('G', 1);
        CharSequenceState tz  = css('z', 4);
        assertEquals(".*", mapper.toRegex(era));
        assertEquals(".*", mapper.toRegex(tz));
    }

    /* --------------------------------------------------------------------- */
    /* Month handling (M) – numeric, short month, long month                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMonthNumericOneOrTwoDigits() throws Exception {
        CharSequenceState m1 = css('M', 1);
        CharSequenceState m2 = css('M', 2);
        assertEquals("\\d{1}", mapper.toRegex(m1));
        assertEquals("\\d{2}", mapper.toRegex(m2));
    }

    @Test
    public void testMonthShortNames() throws Exception {
        CharSequenceState m3 = css('M', 3);
        // short month regex is built from the lengths of DateFormatSymbols.getShortMonths()
        String expected = mapper.getRegexForShortMonths();
        assertEquals(expected, mapper.toRegex(m3));
    }

    @Test
    public void testMonthLongNames() throws Exception {
        CharSequenceState m4 = css('M', 4);
        String expected = mapper.getRegexForLongMonths();
        assertEquals(expected, mapper.toRegex(m4));
    }

    /* --------------------------------------------------------------------- */
    /* Day-of-week handling (E) – short vs long                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDayOfWeekShort() throws Exception {
        CharSequenceState e3 = css('E', 3);
        String expected = mapper.getRegexForShortDaysOfTheWeek();
        assertEquals(expected, mapper.toRegex(e3));
    }

    @Test
    public void testDayOfWeekLong() throws Exception {
        CharSequenceState e4 = css('E', 4);
        String expected = mapper.getRegexForLongDaysOfTheWeek();
        assertEquals(expected, mapper.toRegex(e4));
    }

    /* --------------------------------------------------------------------- */
    /* AM/PM handling (a)                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAmPm() throws Exception {
        CharSequenceState a = css('a', 1);
        String expected = mapper.getRegexForAmPms();
        assertEquals(expected, mapper.toRegex(a));
    }

    /* --------------------------------------------------------------------- */
    /* UTC offset (Z)                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testUtcOffset() throws Exception {
        CharSequenceState z = css('Z', 1);
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(z));
    }

    /* --------------------------------------------------------------------- */
    /* Numeric fields other than month – single and multiple occurrences    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testVariousNumericFields() throws Exception {
        char[] numericChars = {'y','w','W','D','d','F','H','k','K','h','m','s','S'};
        for (char c : numericChars) {
            CharSequenceState one = css(c, 1);
            CharSequenceState two = css(c, 2);
            CharSequenceState three = css(c, 3);
            assertEquals("\\d{1}", mapper.toRegex(one));
            assertEquals("\\d{2}", mapper.toRegex(two));
            assertEquals("\\d{3}", mapper.toRegex(three));
        }
    }

    /* --------------------------------------------------------------------- */
    /* Static helper findMinMaxLengthsInSymbols                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFindMinMaxLengthsInSymbols_Normal() {
        String[] arr = {"Jan", "February", "Mar", "Apr", "", "May", "June"};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        // lengths: 3,8,3,3,0,3,4 -> min 3, max 8
        assertArrayEquals(new int[]{3, 8}, minMax);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_AllEmpty() {
        String[] arr = {"", "", ""};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        // No non‑empty strings → min stays Integer.MAX_VALUE, max stays 0.
        // The method returns those values; callers treat them as min/max.
        assertArrayEquals(new int[]{Integer.MAX_VALUE, 0}, minMax);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_SingleElement() {
        String[] arr = {"X"};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        assertArrayEquals(new int[]{1, 1}, minMax);
    }

    /* --------------------------------------------------------------------- */
    /* Integration checks for the regexes produced by the month/day helpers */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRegexForShortMonthsMatchesAllShortMonthLengths() {
        String regex = mapper.getRegexForShortMonths(); // e.g. ".{3,4}"
        // Build a set of lengths from the actual short month strings.
        DateFormatSymbols symbols = DateFormatSymbols.getInstance();
        String[] shortMonths = symbols.getShortMonths();
        for (String s : shortMonths) {
            if (s.isEmpty()) continue; // sentinel values are ignored
            assertThat("Length of \"" + s + "\" should match regex", s.length(),
                    both(greaterThanOrEqualTo(3)).and(lessThanOrEqualTo(4)));
        }
        // Ensure the regex reflects the observed min/max.
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(shortMonths);
        assertEquals(".{" + minMax[0] + "," + minMax[1] + "}", regex);
    }

    @Test
    public void testRegexForLongDaysOfWeekMatchesAllLengths() {
        String regex = mapper.getRegexForLongDaysOfTheWeek(); // e.g. ".{6,9}"
        String[] days = DateFormatSymbols.getInstance().getWeekdays();
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(days);
        assertEquals(".{" + minMax[0] + "," + minMax[1] + "}", regex);
    }

    @Test
    public void testRegexForAmPmMatchesAllAmPmStrings() {
        String regex = mapper.getRegexForAmPms(); // e.g. ".{2,2}"
        String[] ampm = DateFormatSymbols.getInstance().getAmPmStrings();
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(ampm);
        assertEquals(".{" + minMax[0] + "," + minMax[1] + "}", regex);
    }
}
