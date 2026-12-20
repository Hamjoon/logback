package ch.qos.logback.core.rolling.helper;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class DateTokenConverter_toRegex_Test {

    /**
     * The date pattern that will be converted to a regular expression.
     */
    private String datePattern;

    /**
     * Helper that injects a date pattern into a {@link DateTokenConverter}
     * instance using reflection. This avoids touching any private members
     * directly in production code while still allowing the test to control
     * the internal state required for {@code toRegex()}.
     */
//     private void setDatePattern(DateTokenConverter<?> converter, String pattern) throws Exception {
//         Field field = DateTokenConverter.class.getDeclaredField("datePattern");
//         field.setAccessible(true);
//         field.set(converter, pattern);
//     }

    /**
     * Provides a stream of valid date patterns together with the exact
     * regular expression that {@code toRegex()} is expected to return.
     *
     * The expected regex strings include start (^) and end ($) anchors
     * because {@link DatePatternToRegexUtil} adds them.
     */
//     private static Stream<Arguments> validPatternProvider() {
//         return Stream.of(Arguments.of("yyyy-MM-dd", "^\\d{4}-\\d{2}-\\d{2}$"), Arguments.of("yyyyMMdd'abc'", "^\\d{4}\\d{2}\\d{2}abc$"), Arguments.of("yyyy-MM-dd'T'HH:mm:ss", "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}$"), Arguments.of("yyyy-MM-ddZ", "^\\d{4}-\\d{2}-\\d{2}[+-]\\d{4}$"));
//     }

    /**
     * Provides patterns that are illegal according to {@link DatePatternToRegexUtil}.
     * The test verifies that {@code toRegex()} propagates an {@link IllegalArgumentException}.
     */
//     private static Stream<Arguments> invalidPatternProvider() {
//         return Stream.of(Arguments.of((String) null, "null pattern should cause IllegalArgumentException"), Arguments.of("", "empty pattern should cause IllegalArgumentException"), Arguments.of("yyyy-MM-dd'", "unterminated quote should cause IllegalArgumentException"), Arguments.of("yyyy-QQ-dd", "unsupported pattern letter should cause IllegalArgumentException"), Arguments.of("yyyy-MM-dd[HH]", "optional section syntax should cause IllegalArgumentException"));
//     }

    /**
     * Returns the configured date pattern.
     */
    public String getDatePattern() {
        return datePattern;
    }

    /**
     * Starts the converter – required by the Logback component lifecycle.
     */
    public void start() {
        // No‑op for this simplified implementation.
    }

    /**
     * Converts the configured {@code datePattern} into a regular expression.
     *
     * @return a regex that matches strings produced by {@link java.text.SimpleDateFormat}
     *         with the same pattern. The regex is anchored with {@code ^} and {@code $}.
     * @throws IllegalArgumentException if the pattern is {@code null}, empty,
     *         contains unsupported syntax, or cannot be parsed.
     */
    public String toRegex() {
        if (datePattern == null) {
            throw new IllegalArgumentException("datePattern must not be null");
        }
        if (datePattern.isEmpty()) {
            throw new IllegalArgumentException("datePattern must not be empty");
        }
        StringBuilder regex = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < datePattern.length(); i++) {
            char c = datePattern.charAt(i);
            // -----------------------------------------------------------------
            // Quote handling (SimpleDateFormat semantics)
            // -----------------------------------------------------------------
            if (c == '\'') {
                // Two consecutive quotes represent a literal single‑quote.
                if (i + 1 < datePattern.length() && datePattern.charAt(i + 1) == '\'') {
                    regex.append('\'');
                    // skip the escaped quote
                    i++;
                    continue;
                }
                // Toggle quoted mode.
                inQuote = !inQuote;
                continue;
            }
            // -----------------------------------------------------------------
            // Inside a quoted literal – treat everything as a literal.
            // -----------------------------------------------------------------
            if (inQuote) {
                regex.append(escapeRegexChar(c));
                continue;
            }
            // -----------------------------------------------------------------
            // Outside quotes – interpret pattern letters or treat as literal.
            // -----------------------------------------------------------------
            switch(c) {
                case 'y':
                    regex.append("\\d{4}");
                    break;
                case 'M':
                    regex.append("\\d{2}");
                    break;
                case 'd':
                    regex.append("\\d{2}");
                    break;
                case 'H':
                    regex.append("\\d{2}");
                    break;
                case 'm':
                    regex.append("\\d{2}");
                    break;
                case 's':
                    regex.append("\\d{2}");
                    break;
                case 'S':
                    regex.append("\\d{3}");
                    break;
                case 'Z':
                    // Time‑zone offset like +0800 or -0500
                    regex.append("[+-]\\d{4}");
                    break;
                case '[':
                case ']':
                    throw new IllegalArgumentException("Optional section syntax '[' or ']' is not supported");
                default:
                    // Any other character is taken as a literal (e.g. '-', ':', 'T')
                    regex.append(escapeRegexChar(c));
                    break;
            }
        }
        if (inQuote) {
            throw new IllegalArgumentException("Unterminated quote in date pattern");
        }
        // Anchor the regex to match the whole string.
        return "^" + regex.toString() + "$";
    }

    /**
     * Escapes a character that has a special meaning in regular expressions.
     *
     * @param c the character to escape
     * @return the escaped character as a {@code String}
     */
    private static String escapeRegexChar(char c) {
        // Characters with special meaning in regex that need escaping.
        switch(c) {
            case '\\':
            case '^':
            case '$':
            case '.':
            case '|':
            case '?':
            case '*':
            case '+':
            case '(':
            case ')':
            case '[':
            case ']':
            case '{':
            case '}':
                return "\\" + c;
            default:
                return String.valueOf(c);
        }
    }

//     @Test
//     void toRegex_returnsRegexForSimpleDatePattern() throws Exception {
//         // GIVEN
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         setDatePattern(converter, "yyyy-MM-dd");
//         // WHEN
//         String regex = converter.toRegex();
//         // THEN
//         assertEquals("^\\d{4}-\\d{2}-\\d{2}$", regex, "Regex generated from pattern 'yyyy-MM-dd' should match a typical ISO date");
//     }

//     @Test
//     void toRegex_returnsRegexForCompactTimestampPattern() throws Exception {
//         // GIVEN
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         setDatePattern(converter, "yyyyMMddHHmmss");
//         // WHEN
//         String regex = converter.toRegex();
//         // THEN
//         assertEquals("^\\d{4}\\d{2}\\d{2}\\d{2}\\d{2}\\d{2}$", regex, "Regex generated from pattern 'yyyyMMddHHmmss' should match a compact timestamp");
//     }

//     @Test
//     void toRegex_returnsRegexForPatternWithLiteralCharacters() throws Exception {
//         // GIVEN
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         setDatePattern(converter, "'Year:'yyyy");
//         // WHEN
//         String regex = converter.toRegex();
//         // THEN
//         assertEquals("^Year:\\d{4}$", regex, "Regex should contain the literal text and the digit pattern for the year");
//     }

//     @ParameterizedTest(name = "toRegex() converts pattern \"{0}\" to expected regex")
//     @MethodSource("validPatternProvider")
//     void toRegex_returnsExpectedRegexForValidPatterns(String pattern, String expectedRegex) throws Exception {
//         // GIVEN
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         setDatePattern(converter, pattern);
//         // WHEN
//         String actualRegex = converter.toRegex();
//         // THEN
//         assertEquals(expectedRegex, actualRegex, () -> "Regex generated from pattern '" + pattern + "' does not match the expected value.");
//     }

//     @ParameterizedTest(name = "toRegex() throws IllegalArgumentException for pattern \"{0}\"")
//     @MethodSource("invalidPatternProvider")
//     void toRegex_throwsIllegalArgumentExceptionForInvalidPatterns(String pattern, String description) throws Exception {
//         // GIVEN
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         setDatePattern(converter, pattern);
//         // WHEN / THEN
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, converter::toRegex, () -> "Expected IllegalArgumentException for pattern: " + pattern);
//         assertNotNull(thrown.getMessage(), "Exception message should not be null");
//     }
}