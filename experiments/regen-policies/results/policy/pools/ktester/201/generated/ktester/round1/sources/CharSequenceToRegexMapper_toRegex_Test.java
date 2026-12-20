package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CharSequenceToRegexMapper_toRegex_Test {

    private CharSequenceToRegexMapper mapper;

    //     @BeforeEach
    void setupBeforeEach() {
        mapper = new CharSequenceToRegexMapper();
    }

    /**
     * Invokes the private {@code number(int)} method using reflection.
     *
     * @param occurrences the number of occurrences
     * @return the regex string produced by {@code number}
     */
    private String invokeNumber(int occurrences) {
        try {
            Method m = CharSequenceToRegexMapper.class.getDeclaredMethod("number", int.class);
            m.setAccessible(true);
            return (String) m.invoke(mapper, occurrences);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Unable to invoke private number()", e);
        }
    }

    /**
     * Helper to invoke private {@code getRegexForLongMonths()}
     */
    private String invokeLongMonths() {
        try {
            Method m = CharSequenceToRegexMapper.class.getDeclaredMethod("getRegexForLongMonths");
            m.setAccessible(true);
            return (String) m.invoke(mapper);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to invoke private {@code getRegexForShortDaysOfTheWeek()}
     */
    private String invokeShortDaysOfWeek() {
        try {
            Method m = CharSequenceToRegexMapper.class.getDeclaredMethod("getRegexForShortDaysOfTheWeek");
            m.setAccessible(true);
            return (String) m.invoke(mapper);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to invoke private {@code getRegexForLongDaysOfTheWeek()}
     */
    private String invokeLongDaysOfWeek() {
        try {
            Method m = CharSequenceToRegexMapper.class.getDeclaredMethod("getRegexForLongDaysOfTheWeek");
            m.setAccessible(true);
            return (String) m.invoke(mapper);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to invoke private {@code getRegexForAmPms()}
     */
    private String invokeAmPms() {
        try {
            Method m = CharSequenceToRegexMapper.class.getDeclaredMethod("getRegexForAmPms");
            m.setAccessible(true);
            return (String) m.invoke(mapper);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldReturnWildcardForGAndZ() {
        CharSequenceState css = new CharSequenceState('G');
        assertEquals(".*", mapper.toRegex(css));
        css = new CharSequenceState('z');
        assertEquals(".*", mapper.toRegex(css));
    }

    @Test
    void shouldReturnNumberPatternForMWhenOccurrencesLessOrEqualTwo() {
        CharSequenceState css = new CharSequenceState('M');
        // 1 occurrence
        css.occurrences = 1;
        String regex1 = mapper.toRegex(css);
        assertNotNull(regex1);
        assertTrue(regex1.matches(".*\\d.*") || regex1.equals("\\d") || regex1.equals("\\d{1}"), "Expected a numeric pattern for a single 'M'");
        // 2 occurrences
        css.occurrences = 2;
        String regex2 = mapper.toRegex(css);
        assertNotNull(regex2);
        assertTrue(regex2.matches(".*\\d{2}.*") || regex2.equals("\\d{2}"), "Expected a numeric pattern for two 'M's");
    }

    @Test
    void shouldReturnShortMonthRegexForMWhenOccurrencesIsThree() {
        CharSequenceState css = new CharSequenceState('M');
        css.occurrences = 3;
        // public method
        String expected = mapper.getRegexForShortMonths();
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void shouldReturnLongMonthRegexForMWhenOccurrencesGreaterThanThree() {
        CharSequenceState css = new CharSequenceState('M');
        css.occurrences = 5;
        String expected = invokeLongMonths();
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void shouldReturnNumberPatternForYearAndOtherNumericFields() {
        CharSequenceState css = new CharSequenceState('y');
        css.occurrences = 2;
        String regex = mapper.toRegex(css);
        assertNotNull(regex);
        assertTrue(regex.matches(".*\\d{2}.*") || regex.equals("\\d{2}"));
    }

    @Test
    void shouldReturnShortDayOfWeekRegexForEWhenOccurrencesLessThanFour() {
        CharSequenceState css = new CharSequenceState('E');
        css.occurrences = 3;
        String expected = invokeShortDaysOfWeek();
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void shouldReturnLongDayOfWeekRegexForEWhenOccurrencesFourOrMore() {
        CharSequenceState css = new CharSequenceState('E');
        css.occurrences = 4;
        String expected = invokeLongDaysOfWeek();
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void shouldReturnAmPmRegexForA() {
        CharSequenceState css = new CharSequenceState('a');
        String expected = invokeAmPms();
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void shouldReturnTimezoneRegexForZ() {
        CharSequenceState css = new CharSequenceState('Z');
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(css));
    }

    @Test
    void shouldEscapeDotCharacter() {
        CharSequenceState css = new CharSequenceState('.');
        assertEquals("\\.", mapper.toRegex(css));
    }

    @Test
    void shouldThrowOnBackslashCharacter() {
        CharSequenceState css = new CharSequenceState('\\');
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> mapper.toRegex(css));
        assertTrue(ex.getMessage().contains("Forward slashes are not allowed"));
    }

    @Test
    void shouldReturnEmptyStringForSingleQuoteWhenSingleOccurrence() {
        CharSequenceState css = new CharSequenceState('\'');
        css.occurrences = 1;
        assertEquals("", mapper.toRegex(css));
    }

    @Test
    void shouldThrowOnSingleQuoteWhenMultipleOccurrences() {
        CharSequenceState css = new CharSequenceState('\'');
        css.occurrences = 2;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> mapper.toRegex(css));
        assertTrue(ex.getMessage().contains("Too many single quotes"));
    }

    @Test
    void defaultCaseSingleOccurrenceReturnsLiteralCharacter() {
        CharSequenceState css = new CharSequenceState('x');
        css.occurrences = 1;
        assertEquals("x", mapper.toRegex(css));
    }

    @Test
    void defaultCaseMultipleOccurrencesReturnsQuantifiedPattern() {
        CharSequenceState css = new CharSequenceState('x');
        css.occurrences = 4;
        assertEquals("x{4}", mapper.toRegex(css));
    }
}
