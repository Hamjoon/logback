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
 *   <li>All public (package‑private) methods and their normal behaviour</li>
 *   <li>Branch coverage for the {@code toRegex} switch statement</li>
 *   <li>Edge‑case handling and expected {@link IllegalStateException}s</li>
 *   <li>Utility method {@code findMinMaxLengthsInSymbols}</li>
 * </ul>
 *
 * The {@link CharSequenceState} class does not expose a way to set the
 * {@code occurrences} field, therefore the tests use reflection to initialise
 * the required state.
 */
public class CharSequenceToRegexMapperTest {

    /** Helper to create a {@link CharSequenceState} with the desired character and occurrence count. */
    private CharSequenceState createState(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(css, occurrences);
            // the constructor already stores the character, but we set it explicitly for safety
            Field cField = CharSequenceState.class.getDeclaredField("c");
            cField.setAccessible(true);
            cField.setChar(css, c);
        } catch (Exception e) {
            throw new RuntimeException("Unable to initialise CharSequenceState", e);
        }
        return css;
    }

    /** Shortcut to obtain the private {@code symbols} field from a mapper instance. */
    private DateFormatSymbols getSymbols(CharSequenceToRegexMapper mapper) {
        try {
            Field f = CharSequenceToRegexMapper.class.getDeclaredField("symbols");
            f.setAccessible(true);
            return (DateFormatSymbols) f.get(mapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----------------------------------------------------------------------
    //  List of public (package‑private) methods in CharSequenceToRegexMapper
    // ----------------------------------------------------------------------
    //  String toRegex(CharSequenceState css)
    //  String getRegexForShortMonths()
    //  static int[] findMinMaxLengthsInSymbols(String[] symbols)

    // ----------------------------------------------------------------------
    //  Basic functionality tests for toRegex(...)
    // ----------------------------------------------------------------------

    @Test
    public void testToRegexEraAndTimeZone() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // 'G' – era designator
        assertEquals(".*", mapper.toRegex(createState('G', 1)));
        // 'z' – generic time zone
        assertEquals(".*", mapper.toRegex(createState('z', 3)));
    }

    @Test
    public void testToRegexMonthNumber() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // occurrences = 1  -> \\d{1}
        assertEquals("\\d{1}", mapper.toRegex(createState('M', 1)));
        // occurrences = 2  -> \\d{2}
        assertEquals("\\d{2}", mapper.toRegex(createState('M', 2)));
    }

    @Test
    public void testToRegexMonthShortName() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // occurrences = 3  -> short month names
        String expected = mapper.getRegexForShortMonths(); // public package‑private method
        assertEquals(expected, mapper.toRegex(createState('M', 3)));
    }

    @Test
    public void testToRegexMonthLongName() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // occurrences >=4  -> long month names
        String expected = ".{" + 
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getMonths())[0] + "," +
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getMonths())[1] + "}";
        assertEquals(expected, mapper.toRegex(createState('M', 5)));
    }

    @Test
    public void testToRegexNumberFields() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // test a few numeric pattern letters with various occurrence counts
        char[] numericLetters = {'y', 'w', 'W', 'D', 'd', 'F', 'H', 'k', 'K', 'h', 'm', 's', 'S'};
        for (char c : numericLetters) {
            assertEquals("\\d{4}", mapper.toRegex(createState(c, 4)));
            assertEquals("\\d{2}", mapper.toRegex(createState(c, 2)));
        }
    }

    @Test
    public void testToRegexDayOfWeekShortAndLong() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Short form (occurrences 1‑3)
        String shortExpected = ".{" + 
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getShortWeekdays())[0] + "," +
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getShortWeekdays())[1] + "}";
        assertEquals(shortExpected, mapper.toRegex(createState('E', 3)));

        // Long form (occurrences >=4)
        String longExpected = ".{" + 
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getWeekdays())[0] + "," +
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getWeekdays())[1] + "}";
        assertEquals(longExpected, mapper.toRegex(createState('E', 4)));
    }

    @Test
    public void testToRegexAmPm() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        String expected = ".{" + 
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getAmPmStrings())[0] + "," +
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getAmPmStrings())[1] + "}";
        assertEquals(expected, mapper.toRegex(createState('a', 1)));
    }

    @Test
    public void testToRegexZoneOffset() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(createState('Z', 1)));
    }

    @Test
    public void testToRegexLiteralDot() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        assertEquals("\\.", mapper.toRegex(createState('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testToRegexBackslashThrows() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        mapper.toRegex(createState('\\', 1));
    }

    @Test
    public void testToRegexSingleQuoteSingleOccurrence() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        assertEquals("", mapper.toRegex(createState('\'', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testToRegexSingleQuoteMultipleOccurrencesThrows() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        mapper.toRegex(createState('\'', 2));
    }

    @Test
    public void testToRegexDefaultSingleChar() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        assertEquals("x", mapper.toRegex(createState('x', 1)));
    }

    @Test
    public void testToRegexDefaultRepeatedChar() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        assertEquals("x{5}", mapper.toRegex(createState('x', 5)));
    }

    // ----------------------------------------------------------------------
    //  Tests for the utility method findMinMaxLengthsInSymbols(...)
    // ----------------------------------------------------------------------

    @Test
    public void testFindMinMaxLengthsInSymbolsTypical() {
        String[] symbols = {"Jan", "February", "Mar", "Apr", ""}; // includes an empty sentinel
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(new int[]{3, 8}, result); // "Jan"/"Mar"/"Apr" =3, "February" =8
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsAllEmpty() {
        String[] symbols = {"", "", ""};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // When all entries are empty the algorithm never updates min (remains MAX_VALUE) and max stays 0.
        // This is the behaviour of the original implementation.
        assertArrayEquals(new int[]{Integer.MAX_VALUE, 0}, result);
    }

    @Test
    public void testFindMinMaxLengthsInSymbolsSingleElement() {
        String[] symbols = {"Hello"};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(new int[]{5, 5}, result);
    }

    // ----------------------------------------------------------------------
    //  Direct test of the public package‑private method getRegexForShortMonths()
    // ----------------------------------------------------------------------
    @Test
    public void testGetRegexForShortMonths() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        String expected = ".{" +
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getShortMonths())[0] + "," +
                CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                        getSymbols(mapper).getShortMonths())[1] + "}";
        assertEquals(expected, mapper.getRegexForShortMonths());
    }
}
