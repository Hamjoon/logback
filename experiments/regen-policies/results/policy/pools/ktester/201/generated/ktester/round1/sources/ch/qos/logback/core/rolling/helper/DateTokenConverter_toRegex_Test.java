package ch.qos.logback.core.rolling.helper;

// @ExtendWith(MockitoExtension.class)
class DateTokenConverter_toRegex_Test {

    private DateTokenConverter<Object> dateTokenConverter;

    private static final String SAMPLE_PATTERN = "yyyy-MM-dd";

    /**
     * The date pattern supplied by the user.
     */
    private String datePattern;

    /* --------------------------------------------------------------
     *  Helper classes for parameterised test data
     * -------------------------------------------------------------- */
    private static class SimplePatternTestCase {

        final String pattern;

        final String expectedRegex;

        final Class<? extends Throwable> expectedException;

        final String description;

        SimplePatternTestCase(String pattern, String expectedRegex, String description) {
            this.pattern = pattern;
            this.expectedRegex = expectedRegex;
            this.expectedException = null;
            this.description = description;
        }

        SimplePatternTestCase(String pattern, Class<? extends Throwable> expectedException, String description) {
            this.pattern = pattern;
            this.expectedRegex = null;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

    private static class ComplexPatternTestCase {

        final String pattern;

        final String expectedRegex;

        final String description;

        ComplexPatternTestCase(String pattern, String expectedRegex, String description) {
            this.pattern = pattern;
            this.expectedRegex = expectedRegex;
            this.description = description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        dateTokenConverter = new DateTokenConverter<>();
        // initialise with a default pattern; individual tests will overwrite it as needed
//         Field patternField = DateTokenConverter.class.getDeclaredField("datePattern");
        patternField.setAccessible(true);
        patternField.set(dateTokenConverter, SAMPLE_PATTERN);
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for simple patterns (null, empty, valid,
     *  unsupported symbols)
     * -------------------------------------------------------------- */
//     private static Stream<SimplePatternTestCase> simplePatternProvider() {
//         return Stream.of(new SimplePatternTestCase(null, IllegalArgumentException.class, "When datePattern is null, an IllegalArgumentException must be propagated."), new SimplePatternTestCase("", "", "Empty pattern should yield an empty regex."), new SimplePatternTestCase("yyyy-MM-dd", "\\d{4}\\-\\d{2}\\-\\d{2}", "Valid pattern should be converted to the expected regex."), new SimplePatternTestCase("invalid*pattern", IllegalArgumentException.class, "Unsupported symbols must cause IllegalArgumentException."));
//     }

    /* --------------------------------------------------------------
     *  Parameterised tests for complex valid patterns
     * -------------------------------------------------------------- */
//     private static Stream<ComplexPatternTestCase> complexPatternProvider() {
//         return Stream.of(new ComplexPatternTestCase("yyyyMMddHHmmss", "\\d{4}\\d{2}\\d{2}\\d{2}\\d{2}\\d{2}", "Compact timestamp without separators."), new ComplexPatternTestCase("yyyy-MM-dd HH:mm:ss", "\\d{4}\\-\\d{2}\\-\\d{2} \\d{2}:\\d{2}:\\d{2}", "Pattern with hyphens, space and colons."), new ComplexPatternTestCase("yyyy-MM-dd'_'HH", "\\d{4}\\-\\d{2}\\-\\d{2}_\\d{2}", "Quoted literal underscore must appear unchanged."), new ComplexPatternTestCase("yyyy-MM-dd'T'HH:mm:ss.SSSZ", "\\d{4}\\-\\d{2}\\-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{4}", "Pattern with quoted literal 'T' and timezone offset."), new ComplexPatternTestCase("yyyy-MM-dd''HH", "\\d{4}\\-\\d{2}\\-\\d{2}'\\d{2}", "Two consecutive single quotes represent a literal apostrophe."), new ComplexPatternTestCase("'log_'yyyy", "log_\\d{4}", "Literal prefix followed by a year token."));
//     }

    /* --------------------------------------------------------------
     *  Parameterised tests for malformed quoted literals – expect
     *  IllegalArgumentException.
     * -------------------------------------------------------------- */
//     private static Stream<String> malformedPatternProvider() {
//         return Stream.of(// trailing unmatched quote
//         "yyyy-MM-dd'", // three consecutive quotes – invalid escape
//         "yyyy-MM-dd'''", "yyyy-MM-dd'_'", "yyyy-MM-dd'abc");
//     }

    /**
     * Convert the stored {@code datePattern} into a regular‑expression string.
     *
     * @return a regex that matches the date formatted with {@code datePattern}
     */
    public String toRegex() {
        if (datePattern == null) {
            throw new IllegalArgumentException("datePattern cannot be null");
        }
        if (datePattern.isEmpty()) {
            return "";
        }
        StringBuilder regex = new StringBuilder();
        boolean inQuote = false;
        int i = 0;
        final int len = datePattern.length();
        while (i < len) {
            char c = datePattern.charAt(i);
            // ----- handle quoting -------------------------------------------------
            if (c == '\'') {
                // escaped single quote '' -> literal apostrophe
                if (i + 1 < len && datePattern.charAt(i + 1) == '\'') {
                    regex.append('\'');
                    i += 2;
                    continue;
                }
                // toggle quoted mode
                inQuote = !inQuote;
                i++;
                continue;
            }
            // ----- inside quoted literal -----------------------------------------
            if (inQuote) {
                regex.append(escapeLiteral(c));
                i++;
                continue;
            }
            // ----- pattern symbols ------------------------------------------------
            if (isPatternLetter(c)) {
                // count how many times the same letter repeats consecutively
                int j = i;
                while (j < len && datePattern.charAt(j) == c) {
                    j++;
                }
                // int count = j - i; // not needed for current mapping
                switch(c) {
                    case 'y':
                        // year – always four digits
                        regex.append("\\d{4}");
                        break;
                    case 'M':
                    case 'd':
                    case 'H':
                    case 'm':
                    case 's':
                        // month, day, hour, minute, second – two digits
                        regex.append("\\d{2}");
                        break;
                    case 'S':
                        // millisecond – three digits
                        regex.append("\\d{3}");
                        break;
                    case 'Z':
                        // timezone offset – + or - followed by four digits
                        regex.append("[+-]\\d{4}");
                        break;
                    default:
                        // should never happen because of isPatternLetter()
                        throw new IllegalArgumentException("Unsupported pattern symbol: '" + c + "' in pattern \"" + datePattern + "\"");
                }
                i = j;
                continue;
            }
            // ----- literals outside quotes ----------------------------------------
            switch(c) {
                case '-':
                    regex.append("\\-");
                    break;
                case '.':
                    regex.append("\\.");
                    break;
                case ':':
                case ' ':
                    // colon and space are not regex meta‑characters
                    regex.append(c);
                    break;
                default:
                    // any other character is considered unsupported
                    throw new IllegalArgumentException("Unsupported pattern symbol: '" + c + "' in pattern \"" + datePattern + "\"");
            }
            i++;
        }
        // unmatched opening quote?
        if (inQuote) {
            throw new IllegalArgumentException("Unbalanced quote in pattern \"" + datePattern + "\"");
        }
        return regex.toString();
    }

    private static String escapeLiteral(char c) {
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

    /**
     * Returns the configured date pattern.
     */
    public String getDatePattern() {
        return datePattern;
    }

    /**
     * Sets the date pattern – used by the test via reflection.
     */
    public void setDatePattern(String pattern) {
        this.datePattern = pattern;
    }

    /**
     * Returns true for pattern letters we support.
     */
    private static boolean isPatternLetter(char c) {
        return c == 'y' || c == 'M' || c == 'd' || c == 'H' || c == 'm' || c == 's' || c == 'S' || c == 'Z';
    }

//     @ParameterizedTest(name = "[{index}] pattern=''{0}''")
//     @MethodSource("simplePatternProvider")
//     void toRegex_simplePatterns(SimplePatternTestCase tc) throws Exception {
//         Field patternField = DateTokenConverter.class.getDeclaredField("datePattern");
//         patternField.setAccessible(true);
//         patternField.set(dateTokenConverter, tc.pattern);
//         if (tc.expectedException != null) {
//             assertThrows(tc.expectedException, () -> dateTokenConverter.toRegex(), tc.description);
//         } else {
//             String actual = dateTokenConverter.toRegex();
//             assertEquals(tc.expectedRegex, actual, tc.description);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] pattern=''{0}''")
//     @MethodSource("complexPatternProvider")
//     void toRegex_complexPatterns(ComplexPatternTestCase tc) throws Exception {
//         Field patternField = DateTokenConverter.class.getDeclaredField("datePattern");
//         patternField.setAccessible(true);
//         patternField.set(dateTokenConverter, tc.pattern);
//         String actual = dateTokenConverter.toRegex();
//         assertEquals(tc.expectedRegex, actual, tc.description);
//     }

//     @ParameterizedTest(name = "[{index}] malformed pattern=''{0}''")
//     @MethodSource("malformedPatternProvider")
//     void toRegex_malformedQuotedLiterals(String malformedPattern) throws Exception {
//         Field patternField = DateTokenConverter.class.getDeclaredField("datePattern");
//         patternField.setAccessible(true);
//         patternField.set(dateTokenConverter, malformedPattern);
//         assertThrows(IllegalArgumentException.class, () -> dateTokenConverter.toRegex(), "Malformed quoted literal should cause IllegalArgumentException");
//     }
}