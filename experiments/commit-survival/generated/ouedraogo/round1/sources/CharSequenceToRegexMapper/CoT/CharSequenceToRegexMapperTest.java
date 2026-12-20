package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link CharSequenceToRegexMapper}.
 * The tests cover:
 * <ul>
 *   <li>normal behaviour of each switch branch in {@code toRegex}</li>
 *   <li>exceptional paths (illegal back‑slash and too many single quotes)</li>
 *   <li>utility methods {@code findMinMaxLengthsInSymbols} and {@code symbolArrayToRegex}</li>
 * </ul>
 */
public class CharSequenceToRegexMapperTest {

    /** Helper to create a {@link CharSequenceState} with a given number of occurrences. */
    private CharSequenceState createState(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(css, occurrences);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set occurrences via reflection", e);
        }
        return css;
    }

    // -------------------------------------------------------------------------
    // Tests for toRegex(...)
    // -------------------------------------------------------------------------

    @Test
    public void testToRegex_EraAndTimezone_ReturnsWildcard() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals(".*", mapper.toRegex(createState('G', 1)));
        assertEquals(".*", mapper.toRegex(createState('z', 2)));
    }

    @Test
    public void testToRegex_Month_NumberOccurrences() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("\\d{1}", mapper.toRegex(createState('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(createState('M', 2)));
    }

    @Test
    public void testToRegex_Month_ShortAndLong() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // short month (occurrences == 3)
        String expectedShort = mapper.getRegexForShortMonths();
        assertEquals(expectedShort, mapper.toRegex(createState('M', 3)));

        // long month (occurrences > 3)
        String expectedLong = mapper.getRegexForLongMonths();
        assertEquals(expectedLong, mapper.toRegex(createState('M', 4)));
    }

    @Test
    public void testToRegex_NumericFields() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // pick a few representative numeric pattern letters
        assertEquals("\\d{4}", mapper.toRegex(createState('y', 4))); // year
        assertEquals("\\d{2}", mapper.toRegex(createState('d', 2))); // day of month
        assertEquals("\\d{3}", mapper.toRegex(createState('S', 3))); // milliseconds
    }

    @Test
    public void testToRegex_DayOfWeek_ShortAndLong() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // short day (occurrences < 4)
        String shortExpected = mapper.getRegexForShortDaysOfTheWeek();
        assertEquals(shortExpected, mapper.toRegex(createState('E', 3)));

        // long day (occurrences >= 4)
        String longExpected = mapper.getRegexForLongDaysOfTheWeek();
        assertEquals(longExpected, mapper.toRegex(createState('E', 4)));
    }

    @Test
    public void testToRegex_AmPm() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        String expected = mapper.getRegexForAmPms();
        assertEquals(expected, mapper.toRegex(createState('a', 1)));
    }

    @Test
    public void testToRegex_ZoneOffset() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(createState('Z', 1)));
    }

    @Test
    public void testToRegex_LiteralDot() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("\\.", mapper.toRegex(createState('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testToRegex_Backslash_ThrowsException() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        mapper.toRegex(createState('\\', 1));
    }

    @Test
    public void testToRegex_SingleQuote_SingleOccurrence() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("", mapper.toRegex(createState('\'', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testToRegex_SingleQuote_MultipleOccurrences_ThrowsException() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        mapper.toRegex(createState('\'', 2));
    }

    @Test
    public void testToRegex_DefaultSingleOccurrence() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("x", mapper.toRegex(createState('x', 1)));
    }

    @Test
    public void testToRegex_DefaultMultipleOccurrences() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("x{5}", mapper.toRegex(createState('x', 5)));
    }

    // -------------------------------------------------------------------------
    // Tests for findMinMaxLengthsInSymbols(...)
    // -------------------------------------------------------------------------

    @Test
    public void testFindMinMaxLengths_NormalArray() {
        String[] symbols = {"", "Jan", "February", "Mar", ""};

        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);

        assertThat(minMax, is(arrayContaining(3, 8)));
    }

    @Test
    public void testFindMinMaxLengths_AllEmptyStrings() {
        String[] symbols = {"", "", ""};

        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);

        // According to implementation, empty strings are ignored, leaving min at MAX_VALUE and max at 0
        assertEquals(Integer.MAX_VALUE, minMax[0]);
        assertEquals(0, minMax[1]);
    }

    @Test
    public void testFindMinMaxLengths_MixedLengths() {
        String[] symbols = {"A", "AB", "ABC", "ABCD", ""};

        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);

        assertArrayEquals(new int[]{1, 4}, minMax);
    }

    // -------------------------------------------------------------------------
    // Tests for symbolArrayToRegex (indirectly via public getters)
    // -------------------------------------------------------------------------

    @Test
    public void testGetRegexForShortMonths_ProducesCorrectPattern() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        String regex = mapper.getRegexForShortMonths();

        // The pattern must be of the form .{min,max}
        assertTrue(regex.matches("^\\.\\{\\d+,\\d+\\}$"));
    }

    @Test
    public void testGetRegexForLongMonths_ProducesCorrectPattern() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Access via reflection because the method is private; we reuse the public getter for long months
        // which is private, so we call the private method through reflection.
        try {
            java.lang.reflect.Method m = CharSequenceToRegexMapper.class.getDeclaredMethod("getRegexForLongMonths");
            m.setAccessible(true);
            String regex = (String) m.invoke(mapper);
            assertTrue(regex.matches("^\\.\\{\\d+,\\d+\\}$"));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testGetRegexForAmPms_ConsistentWithSymbolArrayToRegex() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        String regex = mapper.getRegexForAmPms();

        // Verify that the regex length bounds correspond to the actual AM/PM strings
        String[] amPm = mapper.symbols.getAmPmStrings();
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(amPm);
        String expected = ".{" + minMax[0] + "," + minMax[1] + "}";
        assertEquals(expected, regex);
    }

    // -------------------------------------------------------------------------
    // Helper assertions
    // -------------------------------------------------------------------------

    private void assertArrayEquals(int[] expected, int[] actual) {
        assertEquals("Array length differs", expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Element at index " + i + " differs", expected[i], actual[i]);
        }
    }
}
