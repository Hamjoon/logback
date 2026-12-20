package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link CharSequenceToRegexMapper}.
 *
 * The tests cover every branch in {@code toRegex(..)} and also verify the
 * behaviour of the helper methods {@code number(..)},
 * {@code getRegexForShortMonths()}, {@code findMinMaxLengthsInSymbols(..)} and
 * the exception‑throwing paths.
 *
 * The test class lives in the same package as the class under test, therefore
 * it can access package‑private members without reflection.
 */
public class CharSequenceToRegexMapperTest {

    /** Utility to create a {@link CharSequenceState} with a given character and
     *  a specific number of occurrences (the latter is a package‑private field). */
    private CharSequenceState state(char c, int occurrences) {
        try {
            CharSequenceState css = new CharSequenceState(c);
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(css, occurrences);
            return css;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper to invoke a private method on {@link CharSequenceToRegexMapper}. */
    private String invokePrivate(String methodName, Class<?>[] paramTypes, Object... args) {
        try {
            Method m = CharSequenceToRegexMapper.class.getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            return (String) m.invoke(new CharSequenceToRegexMapper(), args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----------------------------------------------------------------------
    // Tests for the public toRegex(..) method – one test per distinct branch
    // ----------------------------------------------------------------------

    @Test
    public void testEraAndTimeZoneAreWildcard() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals(".*", mapper.toRegex(state('G', 1)));
        assertEquals(".*", mapper.toRegex(state('z', 3)));
    }

    @Test
    public void testMonthNumericOneOrTwoDigits() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("\\d{1}", mapper.toRegex(state('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(state('M', 2)));
    }

    @Test
    public void testMonthShortNames() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        String expected = mapper.getRegexForShortMonths(); // package‑private, accessible
        assertEquals(expected, mapper.toRegex(state('M', 3)));
    }

    @Test
    public void testMonthLongNames() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Build the expected regex using the same logic as the private method
        String[] longMonths = mapper.symbols.getMonths();
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(longMonths);
        String expected = ".{" + minMax[0] + "," + minMax[1] + "}";

        assertEquals(expected, mapper.toRegex(state('M', 4)));
        assertEquals(expected, mapper.toRegex(state('M', 5))); // any occurrences >=4 behave the same
    }

    @Test
    public void testNumericDateFields() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        char[] numericChars = new char[] {
                'y','w','W','D','d','F','H','k','K','h','m','s','S'
        };
        for (char c : numericChars) {
            assertEquals("\\d{3}", mapper.toRegex(state(c, 3)));
            assertEquals("\\d{1}", mapper.toRegex(state(c, 1)));
        }
    }

    @Test
    public void testDayOfWeekShortAndLong() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Short form (occurrences < 4)
        String shortExpected = invokePrivate("getRegexForShortDaysOfTheWeek",
                new Class<?>[0]);
        assertEquals(shortExpected, mapper.toRegex(state('E', 3)));

        // Long form (occurrences >= 4)
        String longExpected = invokePrivate("getRegexForLongDaysOfTheWeek",
                new Class<?>[0]);
        assertEquals(longExpected, mapper.toRegex(state('E', 4)));
    }

    @Test
    public void testAmPm() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        String expected = invokePrivate("getRegexForAmPms", new Class<?>[0]);
        assertEquals(expected, mapper.toRegex(state('a', 1)));
    }

    @Test
    public void testTimeZoneOffset() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(state('Z', 1)));
    }

    @Test
    public void testLiteralDotEscapes() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("\\.", mapper.toRegex(state('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testBackslashNotAllowed() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        mapper.toRegex(state('\\', 1));
    }

    @Test
    public void testSingleQuoteSingleOccurrence() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("", mapper.toRegex(state('\'', 1)));
    }

    @Test
    public void testSingleQuoteTooManyOccurrences() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        try {
            mapper.toRegex(state('\'', 2));
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many single quotes"));
        }
    }

    @Test
    public void testDefaultSingleOccurrence() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("x", mapper.toRegex(state('x', 1)));
    }

    @Test
    public void testDefaultMultipleOccurrences() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals("x{5}", mapper.toRegex(state('x', 5)));
    }

    // ----------------------------------------------------------------------
    // Tests for helper methods that are visible (public/static) or reachable
    // via reflection.
    // ----------------------------------------------------------------------

    @Test
    public void testNumberHelper() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // number(1) -> "\d{1}"
        assertEquals("\\d{1}", invokePrivate("number", new Class<?>[]{int.class}, 1));
        assertEquals("\\d{4}", invokePrivate("number", new Class<?>[]{int.class}, 4));
    }

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Normal case
        String[] arr = new String[] {"aa", "b", "cccc", ""};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(arr);
        assertArrayEquals(new int[]{1,4}, result);

        // All empty strings – should return {Integer.MAX_VALUE,0} (no change)
        String[] emptyArr = new String[] {"", "", ""};
        int[] emptyResult = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(emptyArr);
        assertArrayEquals(new int[]{Integer.MAX_VALUE,0}, emptyResult);
    }

    @Test
    public void testSymbolArrayToRegexUsesMinMaxLengths() throws Exception {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Use reflection to call the private method directly
        Method method = CharSequenceToRegexMapper.class
                .getDeclaredMethod("symbolArrayToRegex", String[].class);
        method.setAccessible(true);

        String[] symbols = new String[] {"Jan", "Feb", "Mar", "April"};
        // Expected min = 3 (Jan...), max = 5 (April)
        String expected = ".{3,5}";
        assertEquals(expected, (String) method.invoke(mapper, (Object) symbols));
    }

    @Test
    public void testGetRegexForShortMonthsMatchesSymbolLengths() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        String regex = mapper.getRegexForShortMonths(); // package‑private
        String[] shortMonths = mapper.symbols.getShortMonths();
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(shortMonths);
        String expected = ".{" + minMax[0] + "," + minMax[1] + "}";
        assertEquals(expected, regex);
    }
}
