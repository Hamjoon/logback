package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceToRegexMapperTest {

    // ----------------------------------------------------------------------
    // Helper to build a CharSequenceState with a given character and occurrence
    // ----------------------------------------------------------------------
    private CharSequenceState state(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        // CharSequenceState is in the same package, so we can set the package‑private field directly
        css.occurrences = occurrences;
        return css;
    }

    // ----------------------------------------------------------------------
    // 1. toRegex – basic (happy‑path) cases
    // ----------------------------------------------------------------------
    @Test
    public void testToRegex_G_and_z_ReturnsWildcard() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        assertEquals(".*", mapper.toRegex(state('G', 1)));
        assertEquals(".*", mapper.toRegex(state('z', 5)));
    }

    @Test
    public void testToRegex_M_NumberAndMonthPatterns() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // occurrences 1 and 2 -> numeric pattern
        assertEquals("\\d{1}", mapper.toRegex(state('M', 1)));
        assertEquals("\\d{2}", mapper.toRegex(state('M', 2)));

        // occurrence 3 -> short month regex (depends on locale, but length range is asserted)
        String shortMonthRegex = mapper.toRegex(state('M', 3));
        assertThat(shortMonthRegex, matchesPattern("^\\.\\{\\d+,\\d+\\}$"));

        // occurrence 4 -> long month regex
        String longMonthRegex = mapper.toRegex(state('M', 4));
        assertThat(longMonthRegex, matchesPattern("^\\.\\{\\d+,\\d+\\}$"));
    }

    @Test
    public void testToRegex_NumericFields() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        char[] numericChars = {'y', 'w', 'W', 'D', 'd', 'F', 'H', 'k', 'K', 'h', 'm', 's', 'S'};
        for (char c : numericChars) {
            assertEquals("\\d{3}", mapper.toRegex(state(c, 3)));
        }
    }

    @Test
    public void testToRegex_E_DayNames() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // 4 or more -> long day names
        assertThat(mapper.toRegex(state('E', 4)), matchesPattern("^\\.\\{\\d+,\\d+\\}$"));
        // less than 4 -> short day names
        assertThat(mapper.toRegex(state('E', 3)), matchesPattern("^\\.\\{\\d+,\\d+\\}$"));
    }

    @Test
    public void testToRegex_a_AmPm() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        String regex = mapper.toRegex(state('a', 1));
        // AM/PM strings are two characters long (e.g., "AM","PM") – length range should be 2,2
        assertEquals(".{2,2}", regex);
    }

    @Test
    public void testToRegex_Z_TimezoneOffset() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(state('Z', 1)));
    }

    @Test
    public void testToRegex_DotEscaped() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        assertEquals("\\.", mapper.toRegex(state('.', 1)));
    }

    @Test(expected = IllegalStateException.class)
    public void testToRegex_BackslashThrows() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        mapper.toRegex(state('\\', 1));
    }

    @Test
    public void testToRegex_SingleQuoteBehaviour() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // one quote -> empty string
        assertEquals("", mapper.toRegex(state('\'', 1)));

        // more than one quote -> exception
        try {
            mapper.toRegex(state('\'', 2));
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertEquals("Too many single quotes", e.getMessage());
        }
    }

    @Test
    public void testToRegex_DefaultCase() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // single occurrence -> literal character
        assertEquals("X", mapper.toRegex(state('X', 1)));

        // multiple occurrences -> character with quantifier
        assertEquals("X{5}", mapper.toRegex(state('X', 5)));
    }

    // ----------------------------------------------------------------------
    // 2. getRegexForShortMonths – indirect test (uses symbolArrayToRegex)
    // ----------------------------------------------------------------------
    @Test
    public void testGetRegexForShortMonths_ProducesLengthRange() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        String regex = mapper.getRegexForShortMonths();

        // The short month names for the default locale are usually 3 characters
        // (e.g., "Jan","Feb"...). The regex should therefore be ".{3,3}"
        assertEquals(".{3,3}", regex);
    }

    // ----------------------------------------------------------------------
    // 3. findMinMaxLengthsInSymbols – normal and edge cases
    // ----------------------------------------------------------------------
    @Test
    public void testFindMinMaxLengthsInSymbols_NormalArray() {
        String[] symbols = {"abc", "de", "fghi", ""}; // empty string should be ignored
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(new int[]{2, 4}, minMax);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_AllEmpty() {
        String[] symbols = {"", "", ""};
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        // No non‑empty symbols -> min stays Integer.MAX_VALUE, max stays 0
        assertEquals(Integer.MAX_VALUE, minMax[0]);
        assertEquals(0, minMax[1]);
    }

    @Test
    public void testFindMinMaxLengthsInSymbols_NullElementsHandledGracefully() {
        String[] symbols = {"Jan", null, "September", ""};
        // The implementation will throw NPE when calling length() on null.
        // This test confirms that such a situation is not silently ignored.
        try {
            CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
            fail("Expected NullPointerException for null element");
        } catch (NullPointerException e) {
            // expected
        }
    }

    // ----------------------------------------------------------------------
    // 4. number (private) – exercised indirectly via toRegex; we verify its exact format
    // ----------------------------------------------------------------------
    @Test
    public void testNumberPatternExactFormat() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        // Use reflection to invoke the private method for a precise check
        try {
            java.lang.reflect.Method m = CharSequenceToRegexMapper.class
                    .getDeclaredMethod("number", int.class);
            m.setAccessible(true);
            String result = (String) m.invoke(mapper, 7);
            assertEquals("\\d{7}", result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    // ----------------------------------------------------------------------
    // 5. symbolArrayToRegex – indirect test through getRegexForLongMonths
    // ----------------------------------------------------------------------
    @Test
    public void testSymbolArrayToRegex_LongMonthsLengthRange() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        // Access the private method via reflection
        try {
            java.lang.reflect.Method m = CharSequenceToRegexMapper.class
                    .getDeclaredMethod("symbolArrayToRegex", String[].class);
            m.setAccessible(true);
            String[] months = DateFormatSymbols.getInstance().getMonths();
            String regex = (String) m.invoke(mapper, (Object) months);
            // In most locales month names range from 3 (May) to 9 (September) characters
            assertEquals(".{3,9}", regex);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
