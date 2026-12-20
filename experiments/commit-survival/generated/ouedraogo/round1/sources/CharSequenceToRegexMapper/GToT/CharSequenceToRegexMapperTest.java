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
 *   <li>All accessible methods (package‑private and static) of the class.</li>
 *   <li>Typical usage for each supported pattern character.</li>
 *   <li>Edge‑cases such as illegal characters and too many single quotes.</li>
 *   <li>Correct handling of the {@link CharSequenceState} occurrences field via reflection.</li>
 *   <li>Verification of the {@code findMinMaxLengthsInSymbols} utility method.</li>
 * </ul>
 */
public class CharSequenceToRegexMapperTest {

    private final CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

    /**
     * Helper that creates a {@link CharSequenceState} with the given character
     * and forces the {@code occurrences} field to the supplied value.
     */
    private CharSequenceState createState(char c, int occurrences) {
        CharSequenceState state = new CharSequenceState(c);
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(state, occurrences);
        } catch (NoSuchFieldException e) {
            // The real CharSequenceState in Logback actually stores the count in a
            // package‑private field named "occurrences". If the field name changes,
            // the test will fail – this is intentional because the mapper logic
            // depends on it.
            throw new RuntimeException("Unable to set occurrences on CharSequenceState", e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return state;
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for the public toRegex()                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToRegex_G_and_z_ReturnsWildcard() {
        assertEquals(".*", mapper.toRegex(createState('G', 1)));
        assertEquals(".*", mapper.toRegex(createState('z', 3)));
    }

    @Test
    public void testToRegex_M_NumberAndMonthNames() {
        // 1 or 2 occurrences → numeric month
        assertEquals("\\d{1}", mapper.toRegex(createState('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(createState('M', 2)));

        // 3 occurrences → short month names (e.g., Jan)
        String shortMonthRegex = mapper.getRegexForShortMonths();
        assertEquals(shortMonthRegex, mapper.toRegex(createState('M', 3)));

        // 4+ occurrences → long month names (e.g., January)
        String longMonthRegex = mapper.getRegexForLongMonths();
        assertEquals(longMonthRegex, mapper.toRegex(createState('M', 4)));
        assertEquals(longMonthRegex, mapper.toRegex(createState('M', 5)));
    }

    @Test
    public void testToRegex_NumberBasedPatterns() {
        // All these characters delegate to number(int)
        char[] chars = {'y','w','W','D','d','F','H','k','K','h','m','s','S'};
        for (char c : chars) {
            for (int occ = 1; occ <= 4; occ++) {
                String expected = "\\d{" + occ + "}";
                assertEquals("Failed for char " + c + " with occ " + occ,
                        expected, mapper.toRegex(createState(c, occ)));
            }
        }
    }

    @Test
    public void testToRegex_E_DayNames() {
        // 4 or more → long day names
        String longDayRegex = mapper.getRegexForLongDaysOfTheWeek();
        assertEquals(longDayRegex, mapper.toRegex(createState('E', 4)));
        assertEquals(longDayRegex, mapper.toRegex(createState('E', 5)));

        // 1‑3 → short day names
        String shortDayRegex = mapper.getRegexForShortDaysOfTheWeek();
        assertEquals(shortDayRegex, mapper.toRegex(createState('E', 1)));
        assertEquals(shortDayRegex, mapper.toRegex(createState('E', 3)));
    }

    @Test
    public void testToRegex_a_AmPm() {
        String amPmRegex = mapper.getRegexForAmPms();
        assertEquals(amPmRegex, mapper.toRegex(createState('a', 1)));
    }

    @Test
    public void testToRegex_Z_Offset() {
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(createState('Z', 1)));
    }

    @Test
    public void testToRegex_DotEscaped() {
        assertEquals("\\.", mapper.toRegex(createState('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testToRegex_Backslash_Throws() {
        mapper.toRegex(createState('\\', 1));
    }

    @Test
    public void testToRegex_SingleQuote_OccurrenceOne_ReturnsEmpty() {
        assertEquals("", mapper.toRegex(createState('\'', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testToRegex_SingleQuote_OccurrenceTwo_Throws() {
        mapper.toRegex(createState('\'', 2));
    }

    @Test
    public void testToRegex_DefaultLiteral_OneOccurrence() {
        assertEquals("x", mapper.toRegex(createState('x', 1)));
    }

    @Test
    public void testToRegex_DefaultLiteral_MultipleOccurrences() {
        assertEquals("x{3}", mapper.toRegex(createState('x', 3)));
    }

    /* --------------------------------------------------------------------- */
    /*               Tests for the package‑private getRegexForShortMonths()   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetRegexForShortMonths_MatchesFindMinMax() {
        String[] shortMonths = DateFormatSymbols.getInstance().getShortMonths();
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(shortMonths);
        String expected = ".{" + minMax[0] + "," + minMax[1] + "}";
        assertEquals(expected, mapper.getRegexForShortMonths());
    }

    /* --------------------------------------------------------------------- */
    /*               Tests for the static utility findMinMaxLengthsInSymbols   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFindMinMaxLengthsInSymbols_NormalArray() {
        String[] arr = {"a", "bb", "ccc", "dd"};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        assertArrayEquals(new int[]{1, 3}, result);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_WithEmptyStrings() {
        // Empty strings must be ignored (sentinel values)
        String[] arr = {"", "ab", "", "cde", "f"};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        assertArrayEquals(new int[]{1, 3}, result);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_AllEmpty() {
        // If every entry is empty, min stays MAX_VALUE and max stays 0.
        // The method will return {Integer.MAX_VALUE, 0}. This is the contract
        // of the original implementation.
        String[] arr = {"", "", ""};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        assertEquals(Integer.MAX_VALUE, result[0]);
        assertEquals(0, result[1]);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_NullArrayElement() {
        // The real DateFormatSymbols never returns null, but we verify that a
        // null element would cause a NullPointerException – this is the
        // documented behaviour of the method (it does not guard against null).
        String[] arr = {"abc", null, "de"};
        try {
            CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
