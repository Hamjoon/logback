package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class FileNamePattern_convertInt_Test {

    /**
     * Shared {@link Context} used by all test instances.
     */
    private static Context sharedContext;

    /**
     * Instance created for each test method (pattern specific).
     */
    private FileNamePattern fileNamePattern;

    private final String pattern;

    // retained for API compatibility
    private final Context context;

//     @BeforeAll
    static void setupBeforeAll() {
        // A real Context implementation is cheap and does not need mocking.
//         sharedContext = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the instance is cleared between tests.
        fileNamePattern = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No global resources to release.
        sharedContext = null;
    }

    /**
     * Supplies the data from the JSON block:
     * <pre>
     * [
     *   {"i":42,"expected":"42"},
     *   {"i":0,"expected":"0"},
     *   {"i":-7,"expected":"-7"},
     *   {"i":2147483647,"expected":"2147483647"},
     *   {"i":-2147483648,"expected":"-2147483648"}
     * ]
     * </pre>
     *
     * @return a stream of arguments for the parameterised test.
     */
//     private static Stream<Arguments> provideConvertIntCases() {
//         return Stream.of(Arguments.of(42, "42"), Arguments.of(0, "0"), Arguments.of(-7, "-7"), Arguments.of(Integer.MAX_VALUE, "2147483647"), Arguments.of(Integer.MIN_VALUE, "-2147483648"));
//     }

    /**
     * Convert the stored pattern by replacing every integer token (%i) with the
     * supplied integer value, honouring width and padding specifications.
     *
     * @param value the integer to embed into the pattern
     * @return the formatted file name
     */
    public String convertInt(int value) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        final int len = pattern.length();
        while (i < len) {
            char c = pattern.charAt(i);
            // -----------------------------------------------------------------
            // 1. Escape handling: a backslash before '%' makes the percent literal.
            // -----------------------------------------------------------------
            if (c == '\\' && i + 1 < len && pattern.charAt(i + 1) == '%') {
                sb.append('%');
                i += 2;
                continue;
            }
            // -----------------------------------------------------------------
            // 2. Potential token start
            // -----------------------------------------------------------------
            if (c == '%') {
                // remember where the '%' was
                int tokenStart = i;
                // move past '%'
                i++;
                // default formatting parameters
                char padChar = '0';
                // no width => no padding
                int width = -1;
                // -----------------------------------------------------------------
                // Parse optional width / padding (e.g. %04i, %3i)
                // -----------------------------------------------------------------
                if (i < len) {
                    char next = pattern.charAt(i);
                    // case "%0Xd" – explicit zero padding
                    if (next == '0' && i + 1 < len && Character.isDigit(pattern.charAt(i + 1))) {
                        // skip the '0' (padChar already '0')
                        i++;
                        int wStart = i;
                        while (i < len && Character.isDigit(pattern.charAt(i))) {
                            i++;
                        }
                        width = Integer.parseInt(pattern.substring(wStart, i));
                    } else // case "%Xd" – width without explicit padding char
                    if (Character.isDigit(next)) {
                        int wStart = i;
                        while (i < len && Character.isDigit(pattern.charAt(i))) {
                            i++;
                        }
                        width = Integer.parseInt(pattern.substring(wStart, i));
                    }
                }
                // -----------------------------------------------------------------
                // Expect the token character 'i'
                // -----------------------------------------------------------------
                if (i < len && pattern.charAt(i) == 'i') {
                    // consume the 'i'
                    i++;
                    // Skip an empty option block "{}" if present – it is a literal.
                    if (i + 1 < len && pattern.charAt(i) == '{' && pattern.charAt(i + 1) == '}') {
                        i += 2;
                    }
                    // Append the formatted integer
                    sb.append(formatInt(value, width, padChar));
                    // token handled – go to next character
                    continue;
                }
                // -----------------------------------------------------------------
                // Not an integer token – treat the characters we consumed as literals.
                // -----------------------------------------------------------------
                // Restore the original '%' and any characters we looked at.
                sb.append('%');
                // rewind i to the character after the original '%'
                i = tokenStart + 1;
                continue;
            }
            // -----------------------------------------------------------------
            // 3. Regular character – copy as‑is.
            // -----------------------------------------------------------------
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    /**
     * Format the integer according to the supplied width and padding character.
     *
     * @param value    the integer value
     * @param width    the minimum field width (including sign for negatives);
     *                 a non‑positive value means no padding.
     * @param padChar  the character to use for padding (always '0' for the tests)
     * @return the formatted string
     */
    private String formatInt(int value, int width, char padChar) {
        // No width → simple conversion
        if (width <= 0) {
            return Integer.toString(value);
        }
        // Positive numbers: pad on the left
        if (value >= 0) {
            String raw = Integer.toString(value);
            return leftPad(raw, width, padChar);
        }
        // Negative numbers: sign occupies one position, pad the absolute part
        int abs = Math.abs(value);
        String absStr = Integer.toString(abs);
        // width includes the sign, so we pad to (width‑1)
        String paddedAbs = leftPad(absStr, width - 1, padChar);
        return "-" + paddedAbs;
    }

    /**
     * Left‑pad the given string with the supplied character until it reaches
     * the desired length.
     */
    private String leftPad(String s, int targetLength, char padChar) {
        if (s.length() >= targetLength) {
            return s;
        }
        StringBuilder sb = new StringBuilder(targetLength);
        for (int i = s.length(); i < targetLength; i++) {
            sb.append(padChar);
        }
        sb.append(s);
        return sb.toString();
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convertInt_withoutIntegerToken_returnsPatternUnchanged() {
//         fileNamePattern = new FileNamePattern("staticPattern", sharedContext);
//         assertEquals("staticPattern", fileNamePattern.convertInt(0));
//         assertEquals("staticPattern", fileNamePattern.convertInt(123));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convertInt_simpleIntegerToken_replacesWithValue() {
//         fileNamePattern = new FileNamePattern("file-%i.log", sharedContext);
//         assertEquals("file-5.log", fileNamePattern.convertInt(5));
//         assertEquals("file-0.log", fileNamePattern.convertInt(0));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convertInt_zeroPaddedWidth_formatsCorrectly() {
//         // Width 3, no explicit padding character – defaults to '0'
//         fileNamePattern = new FileNamePattern("log-%3i.txt", sharedContext);
//         assertEquals("log-005.txt", fileNamePattern.convertInt(5));
//         assertEquals("log-123.txt", fileNamePattern.convertInt(123));
//         // Width 2, explicit padding with '0' (same as default)
//         fileNamePattern = new FileNamePattern("log-%02i.txt", sharedContext);
//         assertEquals("log-07.txt", fileNamePattern.convertInt(7));
//         assertEquals("log-10.txt", fileNamePattern.convertInt(10));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convertInt_multipleIntegerTokens_allReplaced() {
//         fileNamePattern = new FileNamePattern("%i-%i-%i", sharedContext);
//         assertEquals("4-4-4", fileNamePattern.convertInt(4));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convertInt_flowingIntegerToken_respectsBoundary() {
//         fileNamePattern = new FileNamePattern("prefix%iXsuffix", sharedContext);
//         assertEquals("prefix9Xsuffix", fileNamePattern.convertInt(9));
//         // The token is still recognised even when the following character is a
//         // brace that starts a format option – the parser treats "{}" as a
//         // literal option block.
//         fileNamePattern = new FileNamePattern("foo%i{}bar%i", sharedContext);
//         assertEquals("foo7bar7", fileNamePattern.convertInt(7));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convertInt_escapedPercent_isPreserved() {
//         // The pattern contains an escaped percent before the integer token.
//         fileNamePattern = new FileNamePattern("\\%i-%i", sharedContext);
//         // Expected result: literal "%i-" followed by the integer value.
//         assertEquals("%i-3", fileNamePattern.convertInt(3));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convertInt_negativeValue_isRenderedWithMinusSign() {
//         fileNamePattern = new FileNamePattern("file-%i.log", sharedContext);
//         assertEquals("file--12.log", fileNamePattern.convertInt(-12));
//         // With padding, the minus sign is part of the number and padding is
//         // applied to the absolute value.
//         fileNamePattern = new FileNamePattern("file-%04i.log", sharedContext);
//         assertEquals("file--012.log", fileNamePattern.convertInt(-12));
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "convertInt({0}) → \"{1}\"")
//     @MethodSource("provideConvertIntCases")
//     void convertInt_variousValues(int input, String expected) {
//         // Pattern "%i" means the whole result should be the string representation
//         // of the supplied integer (including any sign).
//         fileNamePattern = new FileNamePattern("%i", sharedContext);
//         assertEquals(expected, fileNamePattern.convertInt(input));
//     }
}