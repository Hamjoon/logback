package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link CharSequenceToRegexMapper}.
 *
 * The test class follows the collaborative steps described in the prompt:
 *   1. List public (and package‑private) methods.
 *   2. Provide a basic test for each method.
 *   3. Identify edge‑cases / exception scenarios.
 *   4. Add dedicated tests for those edge‑cases.
 *   5. Merge everything into a single test file.
 *
 * NOTE: {@link CharSequenceState} only exposes a constructor that takes a
 * single character.  The {@code occurrences} field used by
 * {@code CharSequenceToRegexMapper} is package‑private, therefore the tests
 * set it via reflection.
 */
public class CharSequenceToRegexMapperTest {

    /* --------------------------------------------------------------------- *
     *  Helper utilities
     * --------------------------------------------------------------------- */

    /**
     * Creates a {@link CharSequenceState} with the supplied character and
     * occurrences count.  The {@code occurrences} field is set via reflection
     * because it is not part of the public API.
     */
    private CharSequenceState createState(char c, int occurrences) {
        CharSequenceState state = new CharSequenceState(c);
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(state, occurrences);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to set occurrences via reflection", e);
        }
        return state;
    }

    /* --------------------------------------------------------------------- *
     *  1. List of methods (extracted from the source)
     *
     *  - String toRegex(CharSequenceState css)               (package‑private)
     *  - private String number(int occurrences)
     *  - private String getRegexForAmPms()
     *  - private String getRegexForLongDaysOfTheWeek()
     *  - private String getRegexForShortDaysOfTheWeek()
     *  - private String getRegexForLongMonths()
     *  - String getRegexForShortMonths()                     (package‑private)
     *  - private String symbolArrayToRegex(String[] symbolArray)
     *  - static int[] findMinMaxLengthsInSymbols(String[] symbols)
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  2. Basic functionality tests
     * --------------------------------------------------------------------- */

    @Test
    public void testNumberHelperViaToRegex() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        // 'y' triggers the numeric branch; 4 occurrences → \d{4}
        CharSequenceState state = createState('y', 4);
        assertEquals("\\d{4}", mapper.toRegex(state));
    }

    @Test
    public void testGetRegexForShortMonths() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        // The result depends on the default locale, but for the standard
        // English locale the shortest short month name is 3 chars (Jan) and
        // the longest is 4 chars (Sept).  The regex therefore should be
        // ".{3,4}".
        String regex = mapper.getRegexForShortMonths();
        assertEquals(".{3,4}", regex);
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsBasic() {
        String[] symbols = { "aa", "bbbb", "c", "" };
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(new int[]{1, 4}, minMax);
    }

    @Test
    public void testToRegexDefaultLiteralSingleOccurrence() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        CharSequenceState state = createState('X', 1);
        assertEquals("X", mapper.toRegex(state));
    }

    @Test
    public void testToRegexDefaultLiteralMultipleOccurrences() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        CharSequenceState state = createState('X', 3);
        assertEquals("X{3}", mapper.toRegex(state));
    }

    /* --------------------------------------------------------------------- *
     *  3. Edge cases & exception handling identification
     *
     *  a) Backslash character '\\' → IllegalStateException
     *  b) Single quote '\'' with occurrences > 1 → IllegalStateException
     *  c) Empty or sentinel strings in symbol arrays for findMinMaxLengthsInSymbols
     *  d) Very large occurrence count (e.g., 0 or negative) – not allowed by
     *     the formatter, but we verify that the method still builds a regex.
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  4. Tests for identified edge cases / exceptions
     * --------------------------------------------------------------------- */

    @Test
    public void testToRegexBackslashThrowsException() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        CharSequenceState state = createState('\\', 1);
        try {
            mapper.toRegex(state);
            fail("Expected IllegalStateException for backslash character");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Forward slashes are not allowed"));
        }
    }

    @Test
    public void testToRegexSingleQuoteTooManyOccurrencesThrowsException() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        CharSequenceState state = createState('\'', 2);
        try {
            mapper.toRegex(state);
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many single quotes"));
        }
    }

    @Test
    public void testFindMinMaxLengthsIgnoresEmptyStrings() {
        // Include empty strings that should be ignored (sentinel values)
        String[] symbols = { "", "A", "BB", "", "CCCC", "" };
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(new int[]{1, 4}, minMax);
    }

    @Test
    public void testToRegexMonthShortAndLong() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Short month: occurrences == 3 → short month regex
        CharSequenceState shortMonthState = createState('M', 3);
        String shortMonthRegex = mapper.toRegex(shortMonthState);
        // For English locale short month names are 3 characters (Jan) to 4 (Sept)
        assertEquals(".{3,4}", shortMonthRegex);

        // Long month: occurrences >= 4 → long month regex
        CharSequenceState longMonthState = createState('M', 4);
        String longMonthRegex = mapper.toRegex(longMonthState);
        // Long month names range from 3 (May) to 9 (September)
        assertEquals(".{3,9}", longMonthRegex);
    }

    @Test
    public void testToRegexDayOfWeekShortAndLong() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Short day (occurrences 3) → short weekday regex
        CharSequenceState shortDayState = createState('E', 3);
        String shortDayRegex = mapper.toRegex(shortDayState);
        // Short weekday names are 2 (Su) to 3 (Tue) characters in English
        assertEquals(".{2,3}", shortDayRegex);

        // Long day (occurrences 4) → long weekday regex
        CharSequenceState longDayState = createState('E', 4);
        String longDayRegex = mapper.toRegex(longDayState);
        // Long weekday names range from 6 (Monday) to 9 (Wednesday) in English
        assertEquals(".{6,9}", longDayRegex);
    }

    @Test
    public void testToRegexAmPm() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        CharSequenceState state = createState('a', 1);
        String regex = mapper.toRegex(state);
        // AM/PM strings are usually 2 characters → ".{2,2}"
        assertEquals(".{2,2}", regex);
    }

    @Test
    public void testToRegexZoneOffset() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        CharSequenceState state = createState('Z', 1);
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(state));
    }

    @Test
    public void testToRegexLiteralDotEscaped() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        CharSequenceState state = createState('.', 1);
        assertEquals("\\.", mapper.toRegex(state));
    }

    @Test
    public void testNumberMethodDirectlyViaReflection() throws Exception {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        java.lang.reflect.Method numberMethod = CharSequenceToRegexMapper.class
                .getDeclaredMethod("number", int.class);
        numberMethod.setAccessible(true);
        String result = (String) numberMethod.invoke(mapper, 5);
        assertEquals("\\d{5}", result);
    }

    @Test
    public void testSymbolArrayToRegexDirectlyViaReflection() throws Exception {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        java.lang.reflect.Method method = CharSequenceToRegexMapper.class
                .getDeclaredMethod("symbolArrayToRegex", String[].class);
        method.setAccessible(true);
        // Use a custom array where min length = 2, max length = 6
        String[] custom = { "aa", "bbbbbb", "ccc" };
        String regex = (String) method.invoke(mapper, (Object) custom);
        assertEquals(".{2,6}", regex);
    }

    /* --------------------------------------------------------------------- *
     *  5. Merged comprehensive test file – all tests above are part of the
     *     final suite.
     * --------------------------------------------------------------------- */
}
