package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link CharSequenceToRegexMapper}.
 *
 * The tests cover:
 * <ul>
 *   <li>all branches of {@code toRegex}</li>
 *   <li>the helper methods that build regular‑expression fragments</li>
 *   <li>edge cases such as illegal characters and empty symbols</li>
 *   <li>the static utility {@code findMinMaxLengthsInSymbols}</li>
 * </ul>
 *
 * No external mocking frameworks are used – the test creates real
 * {@link CharSequenceState} instances and manipulates the {@code occurrences}
 * field via reflection (the field is package‑private in the original source).
 */
public class CharSequenceToRegexMapperTest {

    /** Helper to create a {@link CharSequenceState} with a given character and
     *  a custom {@code occurrences} value. */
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

    /** Shortcut to obtain the mapper instance. */
    private CharSequenceToRegexMapper mapper() {
        return new CharSequenceToRegexMapper();
    }

    // -------------------------------------------------------------------------
    //  Tests for toRegex – one test per distinct branch
    // -------------------------------------------------------------------------

    @Test
    public void testToRegex_EraAndZone() {
        CharSequenceToRegexMapper m = mapper();
        assertEquals(".*", m.toRegex(state('G', 1)));
        assertEquals(".*", m.toRegex(state('z', 2)));
    }

    @Test
    public void testToRegex_MonthNumericOneTwo() {
        CharSequenceToRegexMapper m = mapper();
        assertEquals("\\d{1}", m.toRegex(state('M', 1)));
        assertEquals("\\d{2}", m.toRegex(state('M', 2)));
    }

    @Test
    public void testToRegex_MonthShortAndLong() {
        CharSequenceToRegexMapper m = mapper();

        // short month (occurrences == 3)
        String expectedShort = m.getRegexForShortMonths();
        assertEquals(expectedShort, m.toRegex(state('M', 3)));

        // long month (occurrences >= 4)
        String expectedLong = m.getRegexForLongMonths();
        assertEquals(expectedLong, m.toRegex(state('M', 4)));
        assertEquals(expectedLong, m.toRegex(state('M', 5)));
    }

    @Test
    public void testToRegex_NumericFields() {
        CharSequenceToRegexMapper m = mapper();
        // test a representative subset of the numeric symbols
        assertEquals("\\d{4}", m.toRegex(state('y', 4)));
        assertEquals("\\d{1}", m.toRegex(state('d', 1)));
        assertEquals("\\d{2}", m.toRegex(state('H', 2)));
        assertEquals("\\d{3}", m.toRegex(state('S', 3)));
    }

    @Test
    public void testToRegex_DayOfWeek_ShortAndLong() {
        CharSequenceToRegexMapper m = mapper();

        // short day – any occurrence < 4
        String expectedShort = m.getRegexForShortDaysOfTheWeek();
        assertEquals(expectedShort, m.toRegex(state('E', 3)));

        // long day – 4 or more
        String expectedLong = m.getRegexForLongDaysOfTheWeek();
        assertEquals(expectedLong, m.toRegex(state('E', 4)));
        assertEquals(expectedLong, m.toRegex(state('E', 5)));
    }

    @Test
    public void testToRegex_AmPm() {
        CharSequenceToRegexMapper m = mapper();
        String expected = m.getRegexForAmPms();
        assertEquals(expected, m.toRegex(state('a', 1)));
    }

    @Test
    public void testToRegex_TimezoneOffset() {
        CharSequenceToRegexMapper m = mapper();
        assertEquals("(\\+|-)\\d{4}", m.toRegex(state('Z', 1)));
    }

    @Test
    public void testToRegex_DotEscaped() {
        CharSequenceToRegexMapper m = mapper();
        assertEquals("\\.", m.toRegex(state('.', 1)));
    }

    @Test
    public void testToRegex_BackslashIllegal() {
        CharSequenceToRegexMapper m = mapper();
        try {
            m.toRegex(state('\\', 1));
            fail("Expected IllegalStateException for backslash");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Forward slashes are not allowed"));
        }
    }

    @Test
    public void testToRegex_SingleQuoteAllowedAndIllegal() {
        CharSequenceToRegexMapper m = mapper();

        // one quote -> empty regex
        assertEquals("", m.toRegex(state('\'', 1)));

        // more than one -> exception
        try {
            m.toRegex(state('\'', 2));
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many single quotes"));
        }
    }

    @Test
    public void testToRegex_DefaultLiteralAndRepetition() {
        CharSequenceToRegexMapper m = mapper();

        // single literal
        assertEquals("X", m.toRegex(state('X', 1)));

        // repeated literal
        assertEquals("X{3}", m.toRegex(state('X', 3)));
    }

    // -------------------------------------------------------------------------
    //  Tests for helper methods (indirectly via public API)
    // -------------------------------------------------------------------------

    @Test
    public void testNumberHelperViaToRegex() {
        CharSequenceToRegexMapper m = mapper();
        // 'y' with 2 occurrences should delegate to number(2)
        assertEquals("\\d{2}", m.toRegex(state('y', 2)));
    }

    @Test
    public void testGetRegexForAmPmsMatchesActualAmPmStrings() {
        CharSequenceToRegexMapper m = mapper();
        String regex = m.getRegexForAmPms();

        // Build a pattern that matches any of the actual AM/PM strings
        String[] amPm = java.text.DateFormatSymbols.getInstance().getAmPmStrings();
        for (String s : amPm) {
            assertTrue("Regex should accept \"" + s + "\"", s.matches(regex));
        }
    }

    @Test
    public void testGetRegexForLongDaysOfTheWeekMatchesActualWeekdays() {
        CharSequenceToRegexMapper m = mapper();
        String regex = m.getRegexForLongDaysOfTheWeek();

        String[] days = java.text.DateFormatSymbols.getInstance().getWeekdays();
        for (String d : days) {
            if (d.isEmpty()) continue; // skip sentinel
            assertTrue("Regex should accept \"" + d + "\"", d.matches(regex));
        }
    }

    @Test
    public void testGetRegexForShortDaysOfTheWeekMatchesActualShortWeekdays() {
        CharSequenceToRegexMapper m = mapper();
        String regex = m.getRegexForShortDaysOfTheWeek();

        String[] shortDays = java.text.DateFormatSymbols.getInstance().getShortWeekdays();
        for (String d : shortDays) {
            if (d.isEmpty()) continue;
            assertTrue("Regex should accept \"" + d + "\"", d.matches(regex));
        }
    }

    @Test
    public void testGetRegexForLongMonthsMatchesActualMonths() {
        CharSequenceToRegexMapper m = mapper();
        String regex = m.getRegexForLongMonths();

        String[] months = java.text.DateFormatSymbols.getInstance().getMonths();
        for (String mth : months) {
            if (mth.isEmpty()) continue;
            assertTrue("Regex should accept \"" + mth + "\"", mth.matches(regex));
        }
    }

    @Test
    public void testGetRegexForShortMonthsMatchesActualShortMonths() {
        CharSequenceToRegexMapper m = mapper();
        String regex = m.getRegexForShortMonths();

        String[] shortMonths = java.text.DateFormatSymbols.getInstance().getShortMonths();
        for (String sm : shortMonths) {
            if (sm.isEmpty()) continue;
            assertTrue("Regex should accept \"" + sm + "\"", sm.matches(regex));
        }
    }

    // -------------------------------------------------------------------------
    //  Tests for the private symbolArrayToRegex via its public callers
    // -------------------------------------------------------------------------

    @Test
    public void testSymbolArrayToRegex_ProducesCorrectMinMax() {
        CharSequenceToRegexMapper m = mapper();

        // Use a custom array to make min/max obvious
        String[] custom = new String[] { "A", "BBBB", "CC", "" };
        // We cannot call symbolArrayToRegex directly, but we can invoke the private
        // method via reflection.
        try {
            java.lang.reflect.Method method = CharSequenceToRegexMapper.class
                    .getDeclaredMethod("symbolArrayToRegex", String[].class);
            method.setAccessible(true);
            String regex = (String) method.invoke(m, (Object) custom);
            assertEquals(".{1,4}", regex);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -------------------------------------------------------------------------
    //  Tests for static utility findMinMaxLengthsInSymbols
    // -------------------------------------------------------------------------

    @Test
    public void testFindMinMaxLengthsInSymbols_NormalCase() {
        String[] arr = { "Jan", "Feb", "Mar", "Apr", "May" };
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        assertArrayEquals(new int[] {3, 3}, minMax);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_WithEmptyAndSentinelValues() {
        // Include empty strings that should be ignored
        String[] arr = { "", "January", "Feb", "Mar", "", "December" };
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        // lengths 3 (Feb) and 8 (December)
        assertArrayEquals(new int[] {3, 8}, minMax);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_AllEmpty() {
        String[] arr = { "", "", "" };
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        // No non‑empty symbols -> min stays Integer.MAX_VALUE, max stays 0.
        // The method returns those values; callers treat them as min/max.
        assertEquals(Integer.MAX_VALUE, minMax[0]);
        assertEquals(0, minMax[1]);
    }

    // -------------------------------------------------------------------------
    //  Additional sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void testToRegex_DoesNotAlterMapperState() {
        CharSequenceToRegexMapper m = mapper();
        CharSequenceState css = state('y', 4);
        String first = m.toRegex(css);
        String second = m.toRegex(css);
        assertEquals(first, second);
    }

    @Test
    public void testNumberMethodDirectlyViaReflection() throws Exception {
        CharSequenceToRegexMapper m = mapper();
        java.lang.reflect.Method numberMethod = CharSequenceToRegexMapper.class
                .getDeclaredMethod("number", int.class);
        numberMethod.setAccessible(true);
        String result = (String) numberMethod.invoke(m, 5);
        assertEquals("\\d{5}", result);
    }
}
