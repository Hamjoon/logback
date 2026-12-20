package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DatePatternToRegexUtil_toRegex_Test {

    /**
     * Supplies valid pattern / expected regex pairs.
     */
    private static Stream<Arguments> validPatternProvider() {
        return Stream.of(// Empty pattern
        Arguments.of("", "", "Empty pattern should yield empty regex"), // Literal characters only (dash must be escaped)
        Arguments.of("abc-XYZ", "abc\\-XYZ", "Literal characters only – dash escaped"), // Year‑Month‑Day
        Arguments.of("yyyy-MM-dd", "\\d{4}\\-\\d{2}\\-\\d{2}", "Standard ISO‑like date pattern"), // Time (hour, minute, second)
        Arguments.of("HH:mm:ss", "\\d{2}\\:\\d{2}\\:\\d{2}", "Time pattern with hour, minute and second"), // Mixed date‑time with milliseconds
        Arguments.of("yyyy/MM/dd HH:mm:ss.SSS", "\\d{4}\\/(\\d{2})\\/(\\d{2})\\ (\\d{2})\\:(\\d{2})\\:(\\d{2})\\.(\\d{3})", "Mixed date‑time with milliseconds and various separators"), // Single‑quoted literal (T separator)
        Arguments.of("yyyy-MM-dd'T'HH:mm:ss", "\\d{4}\\-\\d{2}\\-\\d{2}T\\d{2}\\:\\d{2}\\:\\d{2}", "Literal 'T' between date and time"), // Escaped single quote inside pattern
        Arguments.of("yyyy-MM-dd''HH:mm", "\\d{4}\\-\\d{2}\\-\\d{2}'\\d{2}\\:\\d{2}", "Two consecutive single quotes represent a literal quote"), // Repeated pattern letters beyond typical length
        Arguments.of("yyyyy", "\\d{5}", "Five consecutive 'y' letters produce \\d{5}"), // Unsupported pattern character treated as literal
        Arguments.of("yyyy-QQ", "\\d{4}\\-QQ", "Unsupported token 'Q' is emitted as literal"), // Pattern with escaped regex meta‑characters
        Arguments.of("yyyy.MM.dd*HH:mm", "\\d{4}\\.(\\d{2})\\.(\\d{2})\\*\\d{2}\\:\\d{2}", "Meta‑characters '.' and '*' are escaped"));
    }

    /**
     * Supplies malformed pattern / expected exception pairs.
     */
    private static Stream<Arguments> exceptionPatternProvider() {
        return Stream.of(// Null pattern – constructor or tokenisation should NPE
        Arguments.of(null, NullPointerException.class, "Null pattern should result in NullPointerException"), // Unclosed single quote
        Arguments.of("yyyy-MM-dd'T", IllegalArgumentException.class, "Unclosed single quote should trigger IllegalArgumentException"), // Unclosed single quote with odd number of quotes
        Arguments.of("yyyy-MM-dd'T''", IllegalArgumentException.class, "Odd number of trailing quotes should trigger IllegalArgumentException"), // Invalid escape character (backslash) – not allowed in SimpleDateFormat
        Arguments.of("yyyy\\MM-dd", IllegalArgumentException.class, "Backslash escape should trigger IllegalArgumentException"), // Trailing backslash without a character to escape
        Arguments.of("yyyy-MM-dd\\", IllegalArgumentException.class, "Trailing backslash should trigger IllegalArgumentException"));
    }

    /**
     * Verify that a typical ISO‑like date pattern is converted to the expected regex.
     *
     * Pattern: {@code yyyy-MM-dd}
     * Expected regex: {@code \d{4}-\d{2}-\d{2}}
     */
    @Test
    void toRegex_givenIsoDatePattern_returnsExpectedRegex() {
        // given
        String pattern = "yyyy-MM-dd";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // when
        String regex = util.toRegex();
        // then
        assertEquals("\\d{4}-\\d{2}-\\d{2}", regex, "The regex generated for pattern '" + pattern + "' is not as expected.");
    }

    /**
     * Verify that a time‑only pattern is converted correctly.
     *
     * Pattern: {@code HH:mm:ss.SSS}
     * Expected regex: {@code \d{2}:\d{2}:\d{2}\.\d{3}}
     */
    @Test
    void toRegex_givenTimePatternWithMillis_returnsExpectedRegex() {
        // given
        String pattern = "HH:mm:ss.SSS";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // when
        String regex = util.toRegex();
        // then
        assertEquals("\\d{2}:\\d{2}:\\d{2}\\.\\d{3}", regex, "The regex generated for pattern '" + pattern + "' is not as expected.");
    }

    /**
     * Verify that a mixed date‑time pattern is handled correctly.
     *
     * Pattern: {@code yyyy/MM/dd HH:mm}
     * Expected regex: {@code \d{4}/\d{2}/\d{2} \d{2}:\d{2}}
     */
    @Test
    void toRegex_givenMixedDateTimePattern_returnsExpectedRegex() {
        // given
        String pattern = "yyyy/MM/dd HH:mm";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // when
        String regex = util.toRegex();
        // then
        assertEquals("\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}", regex, "The regex generated for pattern '" + pattern + "' is not as expected.");
    }

    /**
     * Verify that literals (characters that are not pattern symbols) are escaped
     * correctly in the resulting regex.
     *
     * Pattern: {@code 'Year:' yyyy}
     * Expected regex: {@code Year:\d{4}}
     */
    @Test
    void toRegex_givenPatternWithLiteralText_returnsEscapedLiteralInRegex() {
        // given
        String pattern = "'Year:' yyyy";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // when
        String regex = util.toRegex();
        // then
        assertEquals("Year:\\d{4}", regex, "The regex should contain the literal text 'Year:' followed by the year digits.");
    }

    /**
     * Verify that a variety of valid date patterns are converted to the expected
     * regular‑expression strings.
     *
     * @param pattern   the SimpleDateFormat pattern supplied to the util
     * @param expected  the regex that should be produced
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validPatternProvider")
    void toRegex_givenValidPattern_returnsExpectedRegex(String pattern, String expected, String description) {
        // given
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // when
        String regex = util.toRegex();
        // then
        assertEquals(expected, regex, () -> "Pattern '" + pattern + "' should produce regex '" + expected + "'.");
    }

    /**
     * Verify that malformed patterns cause the expected exceptions.
     *
     * @param pattern   the malformed SimpleDateFormat pattern
     * @param exceptionClass the type of exception that should be thrown
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionPatternProvider")
    void toRegex_givenInvalidPattern_throwsExpectedException(String pattern, Class<? extends Throwable> exceptionClass, String description) {
        // when / then
        assertThrows(exceptionClass, () -> {
            DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
            // tokenisation occurs here
            util.toRegex();
        }, () -> "Pattern '" + pattern + "' should throw " + exceptionClass.getSimpleName());
    }
}
