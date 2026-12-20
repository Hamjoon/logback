package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_toRegex_Test {

    /**
     * Helper that injects a date pattern into a {@link DateTokenConverter}
     * instance using reflection. This avoids touching any private members
     * directly in production code while still allowing the test to control
     * the internal state required for {@code toRegex()}.
     */
    private void setDatePattern(DateTokenConverter<?> converter, String pattern) throws Exception {
        Field field = DateTokenConverter.class.getDeclaredField("datePattern");
        field.setAccessible(true);
        field.set(converter, pattern);
    }

    /**
     * Provides a stream of valid date patterns together with the exact
     * regular expression that {@code toRegex()} is expected to return.
     *
     * The expected regex strings include start (^) and end ($) anchors
     * because {@link DatePatternToRegexUtil} adds them.
     */
    private static Stream<Arguments> validPatternProvider() {
        return Stream.of(// simple ISO date
        Arguments.of("yyyy-MM-dd", "^\\d{4}-\\d{2}-\\d{2}$"), // compact timestamp with a quoted literal
        Arguments.of("yyyyMMdd'abc'", "^\\d{4}\\d{2}\\d{2}abc$"), // date‑time separator literal 'T'
        Arguments.of("yyyy-MM-dd'T'HH:mm:ss", "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}$"), // timezone offset (Z) – util translates to signed four‑digit offset
        Arguments.of("yyyy-MM-ddZ", "^\\d{4}-\\d{2}-\\d{2}[+-]\\d{4}$"));
    }

    /**
     * Provides patterns that are illegal according to {@link DatePatternToRegexUtil}.
     * The test verifies that {@code toRegex()} propagates an {@link IllegalArgumentException}.
     */
    private static Stream<Arguments> invalidPatternProvider() {
        return Stream.of(// null pattern
        Arguments.of((String) null, "null pattern should cause IllegalArgumentException"), // empty string
        Arguments.of("", "empty pattern should cause IllegalArgumentException"), // unterminated quoted literal
        Arguments.of("yyyy-MM-dd'", "unterminated quote should cause IllegalArgumentException"), // unsupported pattern letter 'Q' (quarter)
        Arguments.of("yyyy-QQ-dd", "unsupported pattern letter should cause IllegalArgumentException"), // unsupported optional section syntax
        Arguments.of("yyyy-MM-dd[HH]", "optional section syntax should cause IllegalArgumentException"));
    }

    @Test
    void toRegex_returnsRegexForSimpleDatePattern() throws Exception {
        // GIVEN
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        // CoreConstants.DAILY_DATE_PATTERN
        setDatePattern(converter, "yyyy-MM-dd");
        // WHEN
        String regex = converter.toRegex();
        // THEN
        // Expected regex: four digits, dash, two digits, dash, two digits
        assertEquals("\\d{4}-\\d{2}-\\d{2}", regex, "Regex generated from pattern 'yyyy-MM-dd' should match a typical ISO date");
    }

    @Test
    void toRegex_returnsRegexForCompactTimestampPattern() throws Exception {
        // GIVEN
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        setDatePattern(converter, "yyyyMMddHHmmss");
        // WHEN
        String regex = converter.toRegex();
        // THEN
        // Expected regex: 4 digits year, 2 digits month, 2 digits day,
        // 2 digits hour, 2 digits minute, 2 digits second
        assertEquals("\\d{4}\\d{2}\\d{2}\\d{2}\\d{2}\\d{2}", regex, "Regex generated from pattern 'yyyyMMddHHmmss' should match a compact timestamp");
    }

    @Test
    void toRegex_returnsRegexForPatternWithLiteralCharacters() throws Exception {
        // GIVEN
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        // Pattern includes literal characters (e.g., quotes) – DatePatternToRegexUtil
        // escapes them appropriately. For this test we use a simple example.
        setDatePattern(converter, "'Year:'yyyy");
        // WHEN
        String regex = converter.toRegex();
        // THEN
        // Expected regex: literal "Year:" followed by four digits
        assertEquals("Year:\\d{4}", regex, "Regex should contain the literal text and the digit pattern for the year");
    }

    @ParameterizedTest(name = "toRegex() converts pattern \"{0}\" to expected regex")
    @MethodSource("validPatternProvider")
    void toRegex_returnsExpectedRegexForValidPatterns(String pattern, String expectedRegex) throws Exception {
        // GIVEN
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        setDatePattern(converter, pattern);
        // WHEN
        String actualRegex = converter.toRegex();
        // THEN
        assertEquals(expectedRegex, actualRegex, () -> "Regex generated from pattern '" + pattern + "' does not match the expected value.");
    }

    @ParameterizedTest(name = "toRegex() throws IllegalArgumentException for pattern \"{0}\"")
    @MethodSource("invalidPatternProvider")
    void toRegex_throwsIllegalArgumentExceptionForInvalidPatterns(String pattern, String description) throws Exception {
        // GIVEN
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        setDatePattern(converter, pattern);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, converter::toRegex, () -> "Expected IllegalArgumentException for pattern: " + pattern);
        // Optional: verify the exception message contains some hint (depends on util implementation)
        assertNotNull(thrown.getMessage(), "Exception message should not be null");
    }
}
