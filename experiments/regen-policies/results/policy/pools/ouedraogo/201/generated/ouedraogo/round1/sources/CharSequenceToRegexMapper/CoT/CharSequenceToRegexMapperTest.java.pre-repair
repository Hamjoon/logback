package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * JUnit‑4 test suite for {@link CharSequenceToRegexMapper}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic behaviour of every branch inside {@code toRegex}</li>
 *   <li>edge‑case handling (illegal characters, too many quotes, null arguments)</li>
 *   <li>the utility method {@code findMinMaxLengthsInSymbols}</li>
 * </ul>
 *
 * The test class lives in the same package as the class under test so that
 * package‑private members (the mapper itself and the helper methods) are
 * directly accessible.
 */
public class CharSequenceToRegexMapperTest {

    /** Helper that creates a {@link CharSequenceState} with the required
     *  occurrence count using reflection (the field is package‑private). */
    private CharSequenceState createState(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(css, occurrences);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set occurrences on CharSequenceState", e);
        }
        return css;
    }

    /** --------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS – one test per logical branch of toRegex
     *  --------------------------------------------------------------
     */

    @Test
    public void testEraAndTimeZoneReturnWildcard() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals(".*", mapper.toRegex(createState('G', 1)));
        assertEquals(".*", mapper.toRegex(createState('z', 4)));
    }

    @Test
    public void testMonthNumericOneOrTwoOccurrences() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("\\d{1}", mapper.toRegex(createState('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(createState('M', 2)));
    }

    @Test
    public void testMonthShortAndLongNames() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // short months – usually three‑letter abbreviations => .{3,3}
        assertEquals(".{3,3}", mapper.toRegex(createState('M', 3)));

        // long months – e.g. "January" (7) … "September" (9) => .{7,9}
        assertEquals(".{7,9}", mapper.toRegex(createState('M', 4)));
    }

    @Test
    public void testNumericFieldsReturnNumberPattern() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // pick a few representative symbols that fall into the numeric branch
        assertEquals("\\d{2}", mapper.toRegex(createState('y', 2)));
        assertEquals("\\d{1}", mapper.toRegex(createState('d', 1)));
        assertEquals("\\d{3}", mapper.toRegex(createState('S', 3)));
    }

    @Test
    public void testDayOfWeekShortAndLong() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // short day names – typically three letters => .{3,3}
        assertEquals(".{3,3}", mapper.toRegex(createState('E', 3)));

        // long day names – e.g. "Wednesday" (9) … "Tuesday" (7) => .{7,9}
        assertEquals(".{7,9}", mapper.toRegex(createState('E', 4)));
    }

    @Test
    public void testAmPmPattern() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // "AM"/"PM" => length 2 each => .{2,2}
        assertEquals(".{2,2}", mapper.toRegex(createState('a', 1)));
    }

    @Test
    public void testTimeZoneOffset() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(createState('Z', 1)));
    }

    @Test
    public void testLiteralDotEscaped() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("\\.", mapper.toRegex(createState('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testBackslashThrowsException() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        mapper.toRegex(createState('\\', 1));
    }

    @Test
    public void testSingleQuoteSingleOccurrenceReturnsEmpty() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("", mapper.toRegex(createState('\'', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testSingleQuoteMultipleOccurrencesThrows() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        mapper.toRegex(createState('\'', 2));
    }

    @Test
    public void testDefaultBranchSingleOccurrence() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("x", mapper.toRegex(createState('x', 1)));
    }

    @Test
    public void testDefaultBranchMultipleOccurrences() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("x{5}", mapper.toRegex(createState('x', 5)));
    }

    /** --------------------------------------------------------------
     *  EDGE‑CASE & EXCEPTION TESTS
     *  --------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testToRegexWithNullState() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        mapper.toRegex(null);
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsWithEmptyAndMixedLengths() {
        String[] mixed = new String[] { "", "A", "BB", "CCC", "DD", "" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(mixed);
        assertArrayEquals(new int[] {1, 3}, result);
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsAllEmpty() {
        String[] empty = new String[] { "", "", "" };
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(empty);
        // When all entries are empty, min stays Integer.MAX_VALUE and max stays 0.
        // The method returns those raw values; the test documents the current contract.
        assertArrayEquals(new int[] { Integer.MAX_VALUE, 0 }, result);
    }

    /** --------------------------------------------------------------
     *  VERIFICATION OF PUBLIC (package‑private) HELPER METHODS
     *  --------------------------------------------------------------
     */

    @Test
    public void testGetRegexForShortMonthsViaPublicMethod() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Short months are three characters each → .{3,3}
        assertEquals(".{3,3}", mapper.getRegexForShortMonths());
    }

    @Test
    public void testSymbolArrayToRegexUsesMinMaxFromArray() throws Exception {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Use reflection to invoke the private method
        java.lang.reflect.Method method = CharSequenceToRegexMapper.class
                .getDeclaredMethod("symbolArrayToRegex", String[].class);
        method.setAccessible(true);

        String[] symbols = new String[] { "aa", "bbbb", "c" };
        String regex = (String) method.invoke(mapper, (Object) symbols);
        assertEquals(".{1,4}", regex);
    }
}
