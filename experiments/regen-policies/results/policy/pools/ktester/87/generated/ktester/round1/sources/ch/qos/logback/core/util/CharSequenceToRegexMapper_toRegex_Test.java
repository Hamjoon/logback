package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;

class CharSequenceToRegexMapper_toRegex_Test {

    private CharSequenceToRegexMapper mapper;

    @BeforeEach
    void setupBeforeEach() {
        mapper = new CharSequenceToRegexMapper();
    }

    /**
     * Supplies the normal mapping cases.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>a {@link CharSequenceState} instance,
     *   <li>the expected regex string,
     *   <li>a textual description (used only for the test name).
     * </ul>
     */
    private static Stream<Arguments> provideToRegexNormalCases() throws Exception {
        CharSequenceToRegexMapper tmpMapper = new CharSequenceToRegexMapper();
        // Helper to invoke private/package‑private methods via reflection
        java.util.function.BiFunction<String, Integer, String> invokeNumber = (methodName, occ) -> {
            try {
                Method m = CharSequenceToRegexMapper.class.getDeclaredMethod(methodName, int.class);
                m.setAccessible(true);
                return (String) m.invoke(tmpMapper, occ);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        java.util.function.Function<String, String> invokeNoArg = (methodName) -> {
            try {
                Method m = CharSequenceToRegexMapper.class.getDeclaredMethod(methodName);
                m.setAccessible(true);
                return (String) m.invoke(tmpMapper);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        return Stream.of(// Wildcard mappings
        Arguments.of(new CharSequenceState('G'), ".*", "Character 'G' should map to the wildcard regex \".*\" regardless of occurrences."), Arguments.of(new CharSequenceState('z'), ".*", "Character 'z' (time zone) should also map to the wildcard regex \".*\"."), // Month mappings
        // occurrences = 1 -> number(1)
        Arguments.of(state('M', 1), invokeNumber.apply("number", 1), "Month pattern with a single occurrence should be a single digit (e.g., \"1\")."), Arguments.of(state('M', 2), invokeNumber.apply("number", 2), "Month pattern with two occurrences should be exactly two digits (e.g., \"12\")."), Arguments.of(state('M', 3), invokeNoArg.apply("getRegexForShortMonths"), "Three occurrences of 'M' should return the regex for short month names."), Arguments.of(state('M', 5), invokeNoArg.apply("getRegexForLongMonths"), "More than three occurrences of 'M' should return the regex for full month names."), // Year / day / hour etc. – all use number()
        Arguments.of(state('y', 4), invokeNumber.apply("number", 4), "Year pattern should be a four‑digit number."), Arguments.of(state('d', 2), invokeNumber.apply("number", 2), "Day of month with two occurrences should be a two‑digit number."), // Day‑of‑week mappings
        Arguments.of(state('E', 3), invokeNoArg.apply("getRegexForShortDaysOfTheWeek"), "Three occurrences of 'E' should return the regex for short day names."), Arguments.of(state('E', 4), invokeNoArg.apply("getRegexForLongDaysOfTheWeek"), "Four or more occurrences of 'E' should return the regex for full day names."), // AM/PM, timezone, dot
        Arguments.of(new CharSequenceState('a'), invokeNoArg.apply("getRegexForAmPms"), "Pattern 'a' should return the regex that matches AM/PM strings."), Arguments.of(new CharSequenceState('Z'), "(\\+|-)\\d{4}", "Time‑zone offset pattern should be a sign followed by four digits."), Arguments.of(new CharSequenceState('.'), "\\.", "Literal dot should be escaped in the resulting regex."), // Single‑quote handling
        Arguments.of(state('\'', 1), "", "A single quote with one occurrence is ignored (empty string)."), // Default literal handling
        Arguments.of(state('X', 1), "X", "A literal character with a single occurrence should be returned unchanged."), Arguments.of(state('X', 5), "X{5}", "A literal character repeated more than once should be expressed with a quantifier."));
    }

    /**
     * Small factory method to create a {@link CharSequenceState} with the given
     * character and occurrence count.
     */
    private static CharSequenceState state(char c, int occurrences) {
        CharSequenceState css = new CharSequenceState(c);
        css.occurrences = occurrences;
        return css;
    }

    /**
     * Supplies the exceptional test cases.
     */
    private static Stream<Arguments> provideToRegexExceptionCases() {
        return Stream.of(// null argument
        Arguments.of(null, NullPointerException.class, null, "Passing a null CharSequenceState should result in a NullPointerException."), // backslash – always illegal regardless of occurrences
        Arguments.of(state('\\', 1), IllegalStateException.class, "Forward slashes are not allowed", "A backslash character must cause an IllegalStateException."), Arguments.of(state('\\', 3), IllegalStateException.class, "Forward slashes are not allowed", "Backslash with any occurrence count should always cause IllegalStateException."), // single quote with zero occurrences – treated as “too many”
        Arguments.of(state('\'', 0), IllegalStateException.class, "Too many single quotes", "Single quote with zero occurrences is considered too many and should raise IllegalStateException."));
    }

    /**
     * Utility to invoke a private method on the mapper via reflection.
     *
     * @param methodName name of the method
     * @param paramTypes parameter type array
     * @param args       arguments for the method
     * @return the result of the method invocation
     */
    private static String invokePrivateMethod(CharSequenceToRegexMapper mapper, String methodName, Class<?>[] paramTypes, Object... args) {
        try {
            Method method = CharSequenceToRegexMapper.class.getDeclaredMethod(methodName, paramTypes);
            method.setAccessible(true);
            return (String) method.invoke(mapper, args);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke method " + methodName, e);
        }
    }

    @Test
    void returnsWildcardForG() {
        CharSequenceState css = new CharSequenceState('G');
        assertEquals(".*", mapper.toRegex(css));
    }

    @Test
    void returnsWildcardForZ() {
        CharSequenceState css = new CharSequenceState('z');
        assertEquals(".*", mapper.toRegex(css));
    }

    @Test
    void returnsEscapedDot() {
        CharSequenceState css = new CharSequenceState('.');
        assertEquals("\\.", mapper.toRegex(css));
    }

    @Test
    void returnsAmPmRegex() {
        CharSequenceState css = new CharSequenceState('a');
        String expected = invokePrivateMethod(mapper, "getRegexForAmPms", new Class<?>[0]);
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void returnsTimezoneRegex() {
        CharSequenceState css = new CharSequenceState('Z');
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(css));
    }

    @Test
    void returnsNumberPatternForYear() {
        CharSequenceState css = new CharSequenceState('y');
        // e.g. "yyyy"
        css.occurrences = 4;
        String expected = invokePrivateMethod(mapper, "number", new Class<?>[] { int.class }, 4);
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void returnsNumberPatternForMonthWhenOccurrencesTwo() {
        CharSequenceState css = new CharSequenceState('M');
        // "MM"
        css.occurrences = 2;
        String expected = invokePrivateMethod(mapper, "number", new Class<?>[] { int.class }, 2);
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void returnsShortMonthRegexWhenThreeOccurrences() {
        CharSequenceState css = new CharSequenceState('M');
        // "MMM"
        css.occurrences = 3;
        String expected = invokePrivateMethod(mapper, "getRegexForShortMonths", new Class<?>[0]);
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void returnsLongMonthRegexWhenFourOrMoreOccurrences() {
        CharSequenceState css = new CharSequenceState('M');
        // "MMMMM"
        css.occurrences = 5;
        String expected = invokePrivateMethod(mapper, "getRegexForLongMonths", new Class<?>[0]);
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void returnsShortDayOfWeekRegexWhenTwoOccurrences() {
        CharSequenceState css = new CharSequenceState('E');
        // "EE"
        css.occurrences = 2;
        String expected = invokePrivateMethod(mapper, "getRegexForShortDaysOfTheWeek", new Class<?>[0]);
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void returnsLongDayOfWeekRegexWhenFourOccurrences() {
        CharSequenceState css = new CharSequenceState('E');
        // "EEEE"
        css.occurrences = 4;
        String expected = invokePrivateMethod(mapper, "getRegexForLongDaysOfTheWeek", new Class<?>[0]);
        assertEquals(expected, mapper.toRegex(css));
    }

    @Test
    void singleQuoteWithOneOccurrenceReturnsEmptyString() {
        CharSequenceState css = new CharSequenceState('\'');
        css.occurrences = 1;
        assertEquals("", mapper.toRegex(css));
    }

    @Test
    void singleQuoteWithMultipleOccurrencesThrows() {
        CharSequenceState css = new CharSequenceState('\'');
        css.occurrences = 2;
        assertThrows(IllegalStateException.class, () -> mapper.toRegex(css));
    }

    @Test
    void backslashThrowsIllegalStateException() {
        CharSequenceState css = new CharSequenceState('\\');
        assertThrows(IllegalStateException.class, () -> mapper.toRegex(css));
    }

    @Test
    void defaultSingleOccurrenceReturnsLiteral() {
        CharSequenceState css = new CharSequenceState('X');
        css.occurrences = 1;
        assertEquals("X", mapper.toRegex(css));
    }

    @Test
    void defaultMultipleOccurrencesReturnsQuantifier() {
        CharSequenceState css = new CharSequenceState('X');
        css.occurrences = 3;
        assertEquals("X{3}", mapper.toRegex(css));
    }

    /**
     * Parameterised test that iterates over all normal mapping cases defined in the
     * JSON test data. Expected values that are placeholders (e.g. {@code SHORT_MONTHS_REGEX})
     * are resolved via reflection against the mapper instance.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideToRegexNormalCases")
    void toRegex_normalCases(CharSequenceState css, String expected, String description) {
        // Act
        String actual = mapper.toRegex(css);
        // Assert
        assertEquals(expected, actual, description);
    }

    /**
     * Parameterised test for inputs that must cause an exception.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideToRegexExceptionCases")
    void toRegex_exceptions(CharSequenceState css, Class<? extends Throwable> expectedException, String expectedMessage, String description) {
        // Act & Assert
        Throwable thrown = assertThrows(expectedException, () -> mapper.toRegex(css), description);
        if (expectedMessage != null) {
            assertEquals(expectedMessage, thrown.getMessage(), description);
        }
    }
}
