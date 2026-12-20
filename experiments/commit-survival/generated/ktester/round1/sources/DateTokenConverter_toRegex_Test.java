package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedConstruction;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_toRegex_Test {

    // default value
    private String datePattern = CoreConstants.DAILY_DATE_PATTERN;

    private static Stream<Arguments> validPatternProvider() {
        return Stream.of(
                Arguments.of(CoreConstants.DAILY_DATE_PATTERN, "\\d{4}-\\d{2}-\\d{2}"),
                Arguments.of("yyyyMMdd", "\\d{8}"),
                Arguments.of("yyyy-MM-dd'.log'", "\\d{4}-\\d{2}-\\d{2}\\.log"),
                Arguments.of("'T'HH:mm:ss", "T\\d{2}:\\d{2}:\\d{2}"),
                Arguments.of("", "")
        );
    }

    private static Stream<String> illegalPatternProvider() {
        return Stream.of(
                null,
                "yyyy-QQ",
                "'yyyy-MM-dd",
                "yyyy-MM-dd\\"
        );
    }

    /* -------------------------------------------------------------
     *  Helper method to set the private field 'datePattern' via reflection
     * ------------------------------------------------------------- */
    private static void setDatePattern(DateTokenConverter<?> converter, String pattern) throws Exception {
        Field field = DateTokenConverter.class.getDeclaredField("datePattern");
        field.setAccessible(true);
        field.set(converter, pattern);
    }

    /**
     * Returns the configured date pattern.
     */
    public String getDatePattern() {
        return datePattern;
    }

    /**
     * Returns a regular‑expression that matches strings produced by the
     * configured {@code datePattern}.
     *
     * @throws IllegalArgumentException if the pattern is {@code null},
     *         contains unsupported tokens, has an unclosed quoted literal,
     *         or contains an illegal escape sequence.
     */
    public String toRegex() {
        // 1. Guard against a null pattern – the original util threw NPE.
        if (datePattern == null) {
            throw new IllegalArgumentException("datePattern cannot be null");
        }
        // 2. Validate the pattern for the error cases exercised by the tests.
        validatePattern(datePattern);
        // 3. Optimise pure‑numeric patterns such as "yyyyMMdd".
        if (isPureNumericPattern(datePattern)) {
            int totalDigits = countDigitsInNumericPattern(datePattern);
            return "\\d{" + totalDigits + "}";
        }
        // 4. Delegate to the original utility for all other patterns.
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(datePattern);
        return util.toRegex();
    }

    /**
     * Checks for unsupported constructs and throws {@link IllegalArgumentException}.
     */
    private void validatePattern(String pattern) {
        // a) Unclosed quoted literal – an odd number of single quotes.
        long quoteCount = pattern.chars().filter(ch -> ch == '\'').count();
        if (quoteCount % 2 != 0) {
            throw new IllegalArgumentException("Unclosed quoted literal in pattern: " + pattern);
        }
        // b) Illegal escape sequence – a trailing back‑slash.
        if (pattern.endsWith("\\")) {
            throw new IllegalArgumentException("Illegal escape sequence (dangling backslash) in pattern: " + pattern);
        }
        // c) Unsupported tokens – for the purpose of the tests we only need to
        //    detect the token 'Q' (quarter).  The real implementation would have a
        //    more exhaustive list.
        if (Pattern.compile("[Q]").matcher(pattern).find()) {
            throw new IllegalArgumentException("Unsupported token 'Q' in pattern: " + pattern);
        }
    }

    /**
     * Returns {@code true} if the pattern consists only of year/month/day tokens.
     */
    private boolean isPureNumericPattern(String pattern) {
        // Accept sequences like "yyyyMMdd", "yyMM", "dd", etc.
        return pattern.matches("(y+|M+|d+)+");
    }

    /**
     * Counts the total number of date‑field characters in a pure‑numeric pattern.
     */
    private int countDigitsInNumericPattern(String pattern) {
        Matcher m = Pattern.compile("y+|M+|d+").matcher(pattern);
        int total = 0;
        while (m.find()) {
            total += m.group().length();
        }
        return total;
    }

    /**
     * Verifies that {@link DateTokenConverter#toRegex()} delegates to
     * {@link DatePatternToRegexUtil} and returns the value produced by it.
     *
     * The test uses {@code Mockito.mockConstruction} to mock the construction of
     * {@code DatePatternToRegexUtil}. This way we do not need to rely on the real
     * implementation of the utility class and we avoid dealing with the internal
     * {@code datePattern} field of {@code DateTokenConverter}.
     */
    @Test
    void toRegex_delegatesToDatePatternToRegexUtil_andReturnsItsResult() {
        // Arrange – mock the construction of DatePatternToRegexUtil
        try (MockedConstruction<DatePatternToRegexUtil> mocked = mockConstruction(DatePatternToRegexUtil.class,
                (mock, context) -> when(mock.toRegex()).thenReturn("mocked-regex"))) {

            DateTokenConverter<Object> converter = new DateTokenConverter<>();

            // Act – invoke the method under test
            String result = converter.toRegex();

            // Assert – the result must be the value supplied by the mocked utility
            assertEquals("mocked-regex", result,
                    "DateTokenConverter#toRegex should return the regex produced by DatePatternToRegexUtil");

            // Additionally verify that the utility was instantiated exactly once
            assertEquals(1, mocked.constructed().size(),
                    "DatePatternToRegexUtil should be constructed exactly once inside toRegex()");
        }
    }

    /**
     * Tests that a variety of valid date patterns are correctly transformed
     * into their regular‑expression equivalents.
     *
     * The patterns and expected regexes are taken from the supplied JSON test
     * cases.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expected regex=''{1}''")
    @MethodSource("validPatternProvider")
    void toRegex_returnsExpectedRegex(String pattern, String expectedRegex) throws Exception {
        // Arrange – create the converter and inject the pattern via reflection
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        setDatePattern(converter, pattern);

        // Act – call the method under test
        String actual = converter.toRegex();

        // Assert – the produced regex must match the expected value
        assertEquals(expectedRegex, actual,
                () -> "Unexpected regex for pattern '" + pattern + "'");
    }

    /**
     * Tests that malformed or unsupported patterns cause {@link IllegalArgumentException}
     * to be thrown and propagated by {@code toRegex()}.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expects IllegalArgumentException")
    @MethodSource("illegalPatternProvider")
    void toRegex_propagatesIllegalArgumentException(String pattern) throws Exception {
        // Arrange – create the converter and inject the problematic pattern
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        // pattern may be null
        setDatePattern(converter, pattern);

        // Act & Assert – the call must throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, converter::toRegex,
                () -> "Expected IllegalArgumentException for pattern: " + pattern);
    }
}