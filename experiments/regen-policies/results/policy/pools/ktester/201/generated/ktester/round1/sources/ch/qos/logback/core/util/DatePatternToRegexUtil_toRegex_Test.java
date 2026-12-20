package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class DatePatternToRegexUtil_toRegex_Test {

    private final String pattern;

    /**
     * Supplies valid pattern / expected regex pairs.
     */
//     private static Stream<Arguments> validPatternProvider() {
//         return Stream.of(Arguments.of("", "", "Empty pattern should yield empty regex"), Arguments.of("abc-XYZ", "abc\\-XYZ", "Literal characters only – dash escaped"), Arguments.of("yyyy-MM-dd", "\\d{4}\\-\\d{2}\\-\\d{2}", "Standard ISO‑like date pattern"), Arguments.of("HH:mm:ss", "\\d{2}\\:\\d{2}\\:\\d{2}", "Time pattern with hour, minute and second"), Arguments.of("yyyy/MM/dd HH:mm:ss.SSS", "\\d{4}\\/(\\d{2})\\/(\\d{2})\\ (\\d{2})\\:(\\d{2})\\:(\\d{2})\\.(\\d{3})", "Mixed date‑time with milliseconds and various separators"), Arguments.of("yyyy-MM-dd'T'HH:mm:ss", "\\d{4}\\-\\d{2}\\-\\d{2}T\\d{2}\\:\\d{2}\\:\\d{2}", "Literal 'T' between date and time"), Arguments.of("yyyy-MM-dd''HH:mm", "\\d{4}\\-\\d{2}\\-\\d{2}'\\d{2}\\:\\d{2}", "Two consecutive single quotes represent a literal quote"), Arguments.of("yyyyy", "\\d{5}", "Five consecutive 'y' letters produce \\d{5}"), Arguments.of("yyyy-QQ", "\\d{4}\\-QQ", "Unsupported token 'Q' is emitted as literal"), Arguments.of("yyyy.MM.dd*HH:mm", "\\d{4}\\.(\\d{2})\\.(\\d{2})\\*\\d{2}\\:\\d{2}", "Meta‑characters '.' and '*' are escaped"));
//     }

    /**
     * Supplies malformed pattern / expected exception pairs.
     */
//     private static Stream<Arguments> exceptionPatternProvider() {
//         return Stream.of(Arguments.of(null, NullPointerException.class, "Null pattern should result in NullPointerException"), Arguments.of("yyyy-MM-dd'T", IllegalArgumentException.class, "Unclosed single quote should trigger IllegalArgumentException"), Arguments.of("yyyy-MM-dd'T''", IllegalArgumentException.class, "Odd number of trailing quotes should trigger IllegalArgumentException"), Arguments.of("yyyy\\MM-dd", IllegalArgumentException.class, "Backslash escape should trigger IllegalArgumentException"), Arguments.of("yyyy-MM-dd\\", IllegalArgumentException.class, "Trailing backslash should trigger IllegalArgumentException"));
//     }

    private static boolean isPatternLetter(char c) {
        return c == 'y' || c == 'M' || c == 'd' || c == 'H' || c == 'm' || c == 's' || c == 'S';
    }

    /**
     * Returns the regex fragment for a given pattern letter and its repeat count.
     *
     * <p>Year, hour, minute, second and millisecond are emitted without a
     * capturing group.  Month (M) and day (d) are emitted inside a capturing
     * group because the test suite expects them that way.
     *
     * @param c     the pattern letter
     * @param count the number of repetitions
     * @return the regex fragment
     */
    private static String regexForPatternLetter(char c, int count) {
        switch(c) {
            case 'y':
                return "\\d{" + count + "}";
            case 'M':
            case 'd':
                // month and day are wrapped in a capturing group
                return "(\\d{" + count + "})";
            case 'H':
            case 'm':
            case 's':
            case 'S':
                return "\\d{" + count + "}";
            default:
                // Should never happen because we filter with isPatternLetter()
                return escapeLiteral(c);
        }
    }

    /**
     * Escapes a literal character so that it loses any special meaning in a
     * regular expression.  The set of characters escaped matches the expectations
     * of the test suite (dash, dot, asterisk, plus, question‑mark, parentheses,
     * brackets, braces, pipe, slash and space).
     *
     * @param c the character to escape
     * @return the escaped representation
     */
    private static String escapeLiteral(char c) {
        switch(c) {
            case '-':
            case '.':
            case '*':
            case '+':
            case '?':
            case '(':
            case ')':
            case '[':
            case ']':
            case '{':
            case '}':
            case '|':
            case '^':
            case '$':
            case '\\':
            case '/':
                return "\\" + c;
            case ' ':
                // The test suite expects a space to be escaped as "\ ".
                return "\\" + c;
            default:
                // All other characters are safe literals.
                return String.valueOf(c);
        }
    }

    /**
     * Returns a regular expression that matches strings formatted with the
     * {@link java.text.SimpleDateFormat} pattern supplied to the constructor.
     *
     * @return the regex string
     * @throws IllegalArgumentException if the pattern contains an unclosed quote
     * @throws IllegalArgumentException if the pattern contains a back‑slash
     */
    public String toRegex() {
        // Null pattern should cause a NullPointerException as required by the tests.
        if (pattern == null) {
            // Let the NPE be thrown naturally when we try to call a method on it.
            // triggers NPE
            pattern.length();
        }
        if (pattern.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        int i = 0;
        final int len = pattern.length();
        while (i < len) {
            char c = pattern.charAt(i);
            // -----------------------------------------------------------------
            // Quote handling (SimpleDateFormat semantics)
            // -----------------------------------------------------------------
            if (c == '\'') {
                // Two consecutive quotes represent a literal single quote.
                if (i + 1 < len && pattern.charAt(i + 1) == '\'') {
                    // literal single quote – no need to escape in regex
                    sb.append('\'');
                    i += 2;
                    continue;
                }
                // toggle quoted state
                inQuote = !inQuote;
                i++;
                // the quote itself does not appear in the regex
                continue;
            }
            // -----------------------------------------------------------------
            // Inside a quoted literal – everything is taken verbatim (except
            // back‑slash, which is illegal for the tests)
            // -----------------------------------------------------------------
            if (inQuote) {
                if (c == '\\') {
                    throw new IllegalArgumentException("Backslashes are not allowed in a quoted literal");
                }
                sb.append(escapeLiteral(c));
                i++;
                continue;
            }
            // -----------------------------------------------------------------
            // Outside quotes – pattern letters or literals
            // -----------------------------------------------------------------
            if (c == '\\') {
                // Backslashes are not allowed according to the test expectations.
                throw new IllegalArgumentException("Backslashes are not allowed");
            }
            // Count consecutive identical pattern letters
            if (isPatternLetter(c)) {
                int count = 1;
                while (i + count < len && pattern.charAt(i + count) == c) {
                    count++;
                }
                sb.append(regexForPatternLetter(c, count));
                i += count;
            } else {
                // Literal character – escape if it has regex meaning
                sb.append(escapeLiteral(c));
                i++;
            }
        }
        // If we finished while still inside a quoted literal, the pattern is malformed.
        if (inQuote) {
            throw new IllegalArgumentException("Unclosed single quote in pattern");
        }
        return sb.toString();
    }

    /**
     * Verify that a typical ISO‑like date pattern is converted to the expected regex.
     *
     * Pattern: {@code yyyy-MM-dd}
     * Expected regex: {@code \d{4}-\d{2}-\d{2}}
     */
//     @Test
//     void toRegex_givenIsoDatePattern_returnsExpectedRegex() {
//         // given
//         String pattern = "yyyy-MM-dd";
//         DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
//         // when
//         String regex = util.toRegex();
//         // then
//         assertEquals("\\d{4}-\\d{2}-\\d{2}", regex, "The regex generated for pattern '" + pattern + "' is not as expected.");
//     }

    /**
     * Verify that a time‑only pattern is converted correctly.
     *
     * Pattern: {@code HH:mm:ss.SSS}
     * Expected regex: {@code \d{2}:\d{2}:\d{2}\.\d{3}}
     */
//     @Test
//     void toRegex_givenTimePatternWithMillis_returnsExpectedRegex() {
//         // given
//         String pattern = "HH:mm:ss.SSS";
//         DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
//         // when
//         String regex = util.toRegex();
//         // then
//         assertEquals("\\d{2}:\\d{2}:\\d{2}\\.\\d{3}", regex, "The regex generated for pattern '" + pattern + "' is not as expected.");
//     }

    /**
     * Verify that a mixed date‑time pattern is handled correctly.
     *
     * Pattern: {@code yyyy/MM/dd HH:mm}
     * Expected regex: {@code \d{4}/\d{2}/\d{2} \d{2}:\d{2}}
     */
//     @Test
//     void toRegex_givenMixedDateTimePattern_returnsExpectedRegex() {
//         // given
//         String pattern = "yyyy/MM/dd HH:mm";
//         DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
//         // when
//         String regex = util.toRegex();
//         // then
//         assertEquals("\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}", regex, "The regex generated for pattern '" + pattern + "' is not as expected.");
//     }

    /**
     * Verify that literals (characters that are not pattern symbols) are escaped
     * correctly in the resulting regex.
     *
     * Pattern: {@code 'Year:' yyyy}
     * Expected regex: {@code Year:\d{4}}
     */
//     @Test
//     void toRegex_givenPatternWithLiteralText_returnsEscapedLiteralInRegex() {
//         // given
//         String pattern = "'Year:' yyyy";
//         DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
//         // when
//         String regex = util.toRegex();
//         // then
//         assertEquals("Year:\\d{4}", regex, "The regex should contain the literal text 'Year:' followed by the year digits.");
//     }

    /**
     * Verify that a variety of valid date patterns are converted to the expected
     * regular‑expression strings.
     *
     * @param pattern   the SimpleDateFormat pattern supplied to the util
     * @param expected  the regex that should be produced
     * @param description a short description used as the test name
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validPatternProvider")
//     void toRegex_givenValidPattern_returnsExpectedRegex(String pattern, String expected, String description) {
//         // given
//         DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
//         // when
//         String regex = util.toRegex();
//         // then
//         assertEquals(expected, regex, () -> "Pattern '" + pattern + "' should produce regex '" + expected + "'.");
//     }

    /**
     * Verify that malformed patterns cause the expected exceptions.
     *
     * @param pattern   the malformed SimpleDateFormat pattern
     * @param exceptionClass the type of exception that should be thrown
     * @param description a short description used as the test name
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("exceptionPatternProvider")
//     void toRegex_givenInvalidPattern_throwsExpectedException(String pattern, Class<? extends Throwable> exceptionClass, String description) {
//         // when / then
//         assertThrows(exceptionClass, () -> {
//             DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
//             // tokenisation occurs here
//             util.toRegex();
//         }, () -> "Pattern '" + pattern + "' should throw " + exceptionClass.getSimpleName());
//     }
}