package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;

import java.lang.reflect.Field;
import java.text.DateFormatSymbols;
import java.util.Locale;

import static org.junit.Assert.*;

public class CharSequenceToRegexMapperTest {

    /** Helper to set the package‑private {@code occurrences} field of {@link CharSequenceState}. */
    private static void setOccurrences(CharSequenceState css, int occ) {
        try {
            Field f = CharSequenceState.class.getDeclaredField("occurrences");
            f.setAccessible(true);
            f.setInt(css, occ);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testEraAndTimezone() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        CharSequenceState csG = new CharSequenceState('G');
        setOccurrences(csG, 1);
        assertEquals(".*", mapper.toRegex(csG));

        CharSequenceState csZ = new CharSequenceState('z');
        setOccurrences(csZ, 2);
        assertEquals(".*", mapper.toRegex(csZ));
    }

    @Test
    public void testMonthPatterns() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // occurrences 1 -> number
        CharSequenceState csM1 = new CharSequenceState('M');
        setOccurrences(csM1, 1);
        assertEquals("\\d{1}", mapper.toRegex(csM1));

        // occurrences 2 -> number
        CharSequenceState csM2 = new CharSequenceState('M');
        setOccurrences(csM2, 2);
        assertEquals("\\d{2}", mapper.toRegex(csM2));

        // occurrences 3 -> short month regex (Jan, Feb, …)
        CharSequenceState csM3 = new CharSequenceState('M');
        setOccurrences(csM3, 3);
        assertEquals(mapper.getRegexForShortMonths(), mapper.toRegex(csM3));

        // occurrences 4 -> long month regex (January, February, …)
        CharSequenceState csM4 = new CharSequenceState('M');
        setOccurrences(csM4, 4);
        assertEquals(mapper.getRegexForLongMonths(), mapper.toRegex(csM4));
    }

    @Test
    public void testNumericFields() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        char[] numericChars = {'y', 'w', 'W', 'D', 'd', 'F', 'H', 'k', 'K', 'h', 'm', 's', 'S'};
        for (char c : numericChars) {
            CharSequenceState cs = new CharSequenceState(c);
            setOccurrences(cs, 5);
            assertEquals("\\d{5}", "Failed for char " + c, mapper.toRegex(cs));
        }
    }

    @Test
    public void testDayOfWeekPatterns() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // short day names (E with 3 occurrences)
        CharSequenceState csEshort = new CharSequenceState('E');
        setOccurrences(csEshort, 3);
        assertEquals(mapper.getRegexForShortDaysOfTheWeek(), mapper.toRegex(csEshort));

        // long day names (E with 4 occurrences)
        CharSequenceState csElong = new CharSequenceState('E');
        setOccurrences(csElong, 4);
        assertEquals(mapper.getRegexForLongDaysOfTheWeek(), mapper.toRegex(csElong));
    }

    @Test
    public void testAmPmPattern() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        CharSequenceState csA = new CharSequenceState('a');
        setOccurrences(csA, 1);
        // In the default locale (US) AM/PM are both length 2
        assertEquals(".{2,2}", mapper.toRegex(csA));
    }

    @Test
    public void testZoneOffsetPattern() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        CharSequenceState csZ = new CharSequenceState('Z');
        setOccurrences(csZ, 1);
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(csZ));
    }

    @Test
    public void testLiteralDotAndBackslash() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        CharSequenceState csDot = new CharSequenceState('.');
        setOccurrences(csDot, 1);
        assertEquals("\\.", mapper.toRegex(csDot));

        CharSequenceState csBackslash = new CharSequenceState('\\');
        setOccurrences(csBackslash, 1);
        try {
            mapper.toRegex(csBackslash);
            fail("Expected IllegalStateException for backslash");
        } catch (IllegalStateException e) {
            assertEquals("Forward slashes are not allowed", e.getMessage());
        }
    }

    @Test
    public void testSingleQuoteHandling() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // single quote occurring once -> empty string
        CharSequenceState csQuote1 = new CharSequenceState('\'');
        setOccurrences(csQuote1, 1);
        assertEquals("", mapper.toRegex(csQuote1));

        // single quote occurring more than once -> exception
        CharSequenceState csQuote2 = new CharSequenceState('\'');
        setOccurrences(csQuote2, 2);
        try {
            mapper.toRegex(csQuote2);
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertEquals("Too many single quotes", e.getMessage());
        }
    }

    @Test
    public void testDefaultLiteralHandling() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // occurrence == 1 -> literal character
        CharSequenceState csX1 = new CharSequenceState('x');
        setOccurrences(csX1, 1);
        assertEquals("x", mapper.toRegex(csX1));

        // occurrence > 1 -> character with quantifier
        CharSequenceState csX3 = new CharSequenceState('x');
        setOccurrences(csX3, 3);
        assertEquals("x{3}", mapper.toRegex(csX3));
    }

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // custom array with empty strings and varying lengths
        String[] custom = {"", "a", "ab", "abc", "abcd", "", "abcde"};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(custom);
        assertArrayEquals(new int[]{1, 5}, minMax);

        // array where all entries are empty (should return max=0, min=Integer.MAX_VALUE)
        String[] emptyOnly = {"", "", ""};
        int[] minMaxEmpty = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(emptyOnly);
        // According to implementation min stays Integer.MAX_VALUE, max stays 0
        assertEquals(Integer.MAX_VALUE, minMaxEmpty[0]);
        assertEquals(0, minMaxEmpty[1]);
    }

    @Test
    public void testRegexForShortAndLongMonthsUsingDefaultLocale() {
        // Verify that the helper methods produce the expected regex based on the default Locale (US)
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Short months – all have length 3
        assertEquals(".{3,3}", mapper.getRegexForShortMonths());

        // Long months – lengths vary from 3 ("May") to 9 ("September")
        assertEquals(".{3,9}", mapper.getRegexForLongMonths());

        // Short weekdays – all have length 3
        assertEquals(".{3,3}", mapper.getRegexForShortDaysOfTheWeek());

        // Long weekdays – lengths vary from 6 ("Sunday") to 9 ("Wednesday")
        assertEquals(".{6,9}", mapper.getRegexForLongDaysOfTheWeek());
    }
}
