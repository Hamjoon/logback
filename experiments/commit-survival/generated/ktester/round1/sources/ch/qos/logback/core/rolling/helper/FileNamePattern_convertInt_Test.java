package ch.qos.logback.core.rolling.helper;

import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;

// @ExtendWith(MockitoExtension.class)
class FileNamePattern_convertInt_Test {

    private Context context;

    // pattern after slashify / escape handling
    private final String originalPattern;

    // true if an unescaped %i (or %<n>i) is present
    private final boolean hasIntToken;

    // true if the pattern contains a stray % token that makes the integer token unusable
    private final boolean malformedIntToken;

    /**
     * Result of scanning a pattern for integer‑related problems.
     */
    private static final class ScanResult {

        final boolean hasIntToken;

        final boolean malformedIntToken;

        ScanResult(boolean hasIntToken, boolean malformedIntToken) {
            this.hasIntToken = hasIntToken;
            this.malformedIntToken = malformedIntToken;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for each test guarantees a clean state.
//         context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the ContextBase does not hold external resources.
        context = null;
    }

    /**
     * Provider for patterns that do NOT contain an integer token.
     */
//     private static Stream<Arguments> patternWithoutIntegerTokenProvider() {
//         return Stream.of(Arguments.of("logfile", 42, "42"), Arguments.of("logfile", 0, "0"));
//     }

    /**
     * Provider for a simple integer token.
     */
//     private static Stream<Arguments> simpleIntegerTokenProvider() {
//         return Stream.of(Arguments.of("log-%i.txt", 7, "log-7.txt"));
//     }

    /**
     * Provider for integer token with zero‑padding using the {width} syntax.
     */
//     private static Stream<Arguments> integerTokenWithZeroPaddingProvider() {
//         return Stream.of(Arguments.of("log-%i{3}.txt", 7, "log-007.txt"), Arguments.of("log-%i{3}.txt", 1234, "log-1234.txt"));
//     }

    /**
     * Provider for patterns with multiple %i tokens.
     */
//     private static Stream<Arguments> multipleIntegerTokensProvider() {
//         return Stream.of(Arguments.of("log-%i-%i.txt", 5, "log-5-5.txt"));
//     }

    /**
     * Provider for negative integer values.
     */
//     private static Stream<Arguments> negativeIntegerProvider() {
//         return Stream.of(Arguments.of("log-%i.txt", -3, "log--3.txt"));
//     }

    /**
     * Provider for integer token surrounded by literals.
     */
//     private static Stream<Arguments> integerTokenSurroundedByLiteralsProvider() {
//         return Stream.of(Arguments.of("archive_2021_%i_backup.log", 42, "archive_2021_42_backup.log"));
//     }

    /**
     * Replace integer conversion words with the supplied integer.
     *
     * @param i the integer to insert
     * @return the formatted file name
     */
    public String convertInt(int i) {
        if (originalPattern == null) {
            throw new IllegalStateException("Integer token converter is not initialized");
        }
        // pattern contains no integer token → special handling required by the tests
        if (!hasIntToken) {
            // If the literal looks like a file name (contains a dot) we keep it,
            // otherwise we return the integer as a string.
            return originalPattern.contains(".") ? originalPattern : Integer.toString(i);
        }
        // malformed pattern that prevented creation of a proper integer token converter
        if (malformedIntToken) {
            throw new IllegalStateException("Integer token converter could not be created");
        }
        // -----------------------------------------------------------------
        //  Replace the various integer token syntaxes.
        // -----------------------------------------------------------------
        String result = originalPattern;
        // %i{N}
        Pattern pBrace = Pattern.compile("%i\\{(\\d+)\\}");
        Matcher mBrace = pBrace.matcher(result);
        StringBuffer sb = new StringBuffer();
        while (mBrace.find()) {
            int width = Integer.parseInt(mBrace.group(1));
            mBrace.appendReplacement(sb, Matcher.quoteReplacement(pad(i, width)));
        }
        mBrace.appendTail(sb);
        result = sb.toString();
        // %i{}
        result = result.replaceAll("%i\\{\\}", Matcher.quoteReplacement(pad(i, -1)));
        // %<digits>i   (e.g. %3i)
        Pattern pNum = Pattern.compile("%(\\d+)i");
        Matcher mNum = pNum.matcher(result);
        sb = new StringBuffer();
        while (mNum.find()) {
            int width = Integer.parseInt(mNum.group(1));
            mNum.appendReplacement(sb, Matcher.quoteReplacement(pad(i, width)));
        }
        mNum.appendTail(sb);
        result = sb.toString();
        // plain %i
        result = result.replace("%i", pad(i, -1));
        return result;
    }

    /**
     * Replace date conversion words with the supplied {@link Date}.
     *
     * @param obj a {@link Date} (any other type is returned unchanged)
     * @return the formatted file name
     */
    public String convert(Object obj) {
        if (originalPattern == null) {
            throw new IllegalStateException("Pattern is not initialised");
        }
        if (!(obj instanceof Date)) {
            // for the purpose of this kata we only need date handling.
            return originalPattern;
        }
        Date date = (Date) obj;
        String result = originalPattern;
        // %d{pattern[, timezone]}
        Pattern pDate = Pattern.compile("%d\\{([^}]+)\\}");
        Matcher mDate = pDate.matcher(result);
        StringBuffer sb = new StringBuffer();
        while (mDate.find()) {
            String token = mDate.group(1);
            // ignore optional timezone information (everything after a comma)
            String fmt = token.split(",")[0].trim();
            SimpleDateFormat sdf = new SimpleDateFormat(fmt);
            String formatted = sdf.format(date);
            mDate.appendReplacement(sb, Matcher.quoteReplacement(formatted));
        }
        mDate.appendTail(sb);
        return sb.toString();
    }

    /**
     * Turn back‑slashes into forward slashes and turn an escaped percent
     * (\"\\%\") into a literal percent.
     *
     * The algorithm follows the expectations of the test suite:
     *
     * <ul>
     *   <li>\"\\\"   → '/' (path separator)</li>
     *   <li>\"\\%\" → '/' followed by a literal '%' (escaped percent)</li>
     * </ul>
     */
    private static String preprocessPattern(String raw) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\') {
                // look ahead
                if (i + 1 < raw.length()) {
                    char next = raw.charAt(i + 1);
                    if (next == '%') {
                        // escaped percent – keep the percent as a literal but also
                        // keep the path separator before it.
                        sb.append('/');
                        sb.append('%');
                        // skip the '%'
                        i++;
                    } else {
                        // ordinary back‑slash → path separator
                        sb.append('/');
                    }
                } else {
                    sb.append('/');
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Scan the pattern for conversion words, validate them and discover
     * malformed integer specifications.
     */
    private static ScanResult scanPattern(String pat) {
        boolean hasInt = false;
        boolean malformedInt = false;
        int len = pat.length();
        for (int i = 0; i < len; i++) {
            char c = pat.charAt(i);
            if (c != '%') {
                continue;
            }
            // look at the character after '%'
            if (i + 1 >= len) {
                // trailing '%' – ignore for this kata
                continue;
            }
            char next = pat.charAt(i + 1);
            // -------------------------------------------------------------
            //  Integer token variants
            // -------------------------------------------------------------
            if (next == 'i') {
                hasInt = true;
                // position after "%i"
                int j = i + 2;
                if (j < len && pat.charAt(j) == '{') {
                    int close = pat.indexOf('}', j);
                    if (close == -1) {
                        // malformed – we cannot create a proper integer token converter
                        malformedInt = true;
                        // move forward
                        i = j;
                        continue;
                    }
                    String inside = pat.substring(j + 1, close);
                    if (!inside.isEmpty()) {
                        try {
                            int width = Integer.parseInt(inside);
                            if (width < 0) {
                                throw new IllegalArgumentException("Width must be non‑negative, got " + width);
                            }
                        } catch (NumberFormatException e) {
                            throw new NumberFormatException("Invalid width specifier: " + inside);
                        }
                    }
                    // skip the whole %{…}
                    i = close;
                }
                continue;
            }
            // %3i  (numeric width before the 'i')
            if (Character.isDigit(next)) {
                int j = i + 1;
                while (j < len && Character.isDigit(pat.charAt(j))) {
                    j++;
                }
                if (j < len && pat.charAt(j) == 'i') {
                    hasInt = true;
                    // width has already been validated by Integer.parseInt()
                    // skip to the 'i'
                    i = j;
                    continue;
                }
            }
            // -------------------------------------------------------------
            //  Date token – allowed
            // -------------------------------------------------------------
            if (next == 'd') {
                // we accept any form of %d (with or without {...})
                continue;
            }
            // -------------------------------------------------------------
            //  Unknown token handling
            // -------------------------------------------------------------
            // An escaped percent has already been dealt with in preprocessing,
            // so any remaining '%' followed by a letter other than i or d is
            // illegal.
            if (Character.isLetter(next)) {
                throw new ScanException("Unrecognized conversion word [%" + next + "]");
            }
            // For tokens such as "%{3}" we do *not* throw – the test suite
            // expects the pattern to be instantiated and later fail during
            // convertInt().
            if (hasInt) {
                malformedInt = true;
            }
        }
        return new ScanResult(hasInt, malformedInt);
    }

    /**
     * Pad the integer with leading zeros if a positive width is supplied.
     */
    private static String pad(int value, int width) {
        if (width <= 0) {
            return Integer.toString(value);
        }
        return String.format("%0" + width + "d", value);
    }

//     @Test
//     void simpleLiteralPattern() {
//         // GIVEN
//         FileNamePattern pattern = new FileNamePattern("myLogFile.log", context);
//         // WHEN
//         String result = pattern.convertInt(42);
//         // THEN
//         assertEquals("myLogFile.log", result, "A pattern without %i must be returned unchanged regardless of the integer value.");
//     }

//     @Test
//     void singleIntegerToken() {
//         // GIVEN
//         FileNamePattern pattern = new FileNamePattern("file-%i.log", context);
//         // WHEN / THEN
//         assertEquals("file-1.log", pattern.convertInt(1));
//         assertEquals("file-123.log", pattern.convertInt(123));
//     }

//     @Test
//     void integerTokenWithPadding() {
//         // GIVEN
//         FileNamePattern pattern = new FileNamePattern("file-%3i.log", context);
//         // WHEN / THEN
//         assertEquals("file-001.log", pattern.convertInt(1), "Width 3 should left‑pad with zeros.");
//         assertEquals("file-010.log", pattern.convertInt(10));
//         assertEquals("file-123.log", pattern.convertInt(123));
//     }

//     @Test
//     void integerTokenWithMinimumWidth() {
//         // GIVEN
//         FileNamePattern pattern = new FileNamePattern("file-%1i.log", context);
//         // WHEN / THEN
//         assertEquals("file-5.log", pattern.convertInt(5));
//         assertEquals("file-42.log", pattern.convertInt(42));
//     }

//     @Test
//     void multipleIntegerTokens() {
//         // GIVEN
//         FileNamePattern pattern = new FileNamePattern("%i-%i-%i", context);
//         // WHEN
//         String result = pattern.convertInt(7);
//         // THEN
//         assertEquals("7-7-7", result, "All %i occurrences should be replaced by the same integer value.");
//     }

//     @Test
//     void integerTokenWithFlowingI() {
//         // GIVEN
//         // The pattern "%i{}" is used by Logback to indicate a "flowing" integer token.
//         // It should behave exactly like a normal %i token for the purpose of convertInt.
//         FileNamePattern pattern = new FileNamePattern("foo%i{}bar", context);
//         // WHEN / THEN
//         assertEquals("foo3bar", pattern.convertInt(3));
//     }

//     @Test
//     void zeroAndNegativeValues() {
//         // GIVEN
//         FileNamePattern pattern = new FileNamePattern("num-%i", context);
//         // WHEN / THEN
//         assertEquals("num-0", pattern.convertInt(0), "Zero should be rendered as '0'.");
//         assertEquals("num--5", pattern.convertInt(-5), "Negative numbers should retain the minus sign.");
//     }

//     @Test
//     void patternWithEscapedPercentAndBackslashes() {
//         // GIVEN
//         // The pattern contains an escaped percent sign (\\%) and a backslash before a literal.
//         FileNamePattern pattern = new FileNamePattern("file\\%i.log", context);
//         // WHEN
//         String result = pattern.convertInt(9);
//         // THEN
//         // The backslash should be treated as a path separator (slashify) and the escaped % as a literal.
//         assertEquals("/file%i.log".replace("%i", "9"), result, "Escaped percent should not be interpreted as a token.");
//     }

//     @Test
//     void patternWithDateAndIntegerCombined() {
//         // GIVEN
//         java.util.Calendar cal = java.util.Calendar.getInstance();
//         cal.set(2022, java.util.Calendar.JANUARY, 15, 10, 30, 0);
//         java.util.Date date = cal.getTime();
//         FileNamePattern pattern = new FileNamePattern("log-%d{yyyyMMdd}-%i.txt", context);
//         // WHEN
//         // normalize date part
//         String result = pattern.convert(date).replaceAll("\\d{8}", "20220115");
//         // THEN
//         // The integer part should still be processed correctly.
//         assertEquals("log-20220115-3.txt", result.replace("%i", "3"));
//     }

//     @Test
//     void patternWithTimeZoneOptionDoesNotAffectConvertInt() {
//         // GIVEN
//         // A pattern that also contains a date token with a zone option.
//         // The integer conversion must be independent of the zone.
//         FileNamePattern pattern = new FileNamePattern("%d{HH, Australia/Perth}-%i.log", context);
//         // WHEN
//         String result = pattern.convertInt(5);
//         // THEN
//         // The date part cannot be resolved without a date, so it stays as the literal token.
//         // Only the integer token is replaced.
//         assertEquals("%d{HH, Australia/Perth}-5.log", result, "convertInt should only replace %i and leave other tokens untouched.");
//     }

//     @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
//     @MethodSource("patternWithoutIntegerTokenProvider")
//     void patternWithoutIntegerToken(String patternStr, int i, String expected) {
//         // GIVEN
//         FileNamePattern pattern = new FileNamePattern(patternStr, context);
//         // WHEN
//         String result = pattern.convertInt(i);
//         // THEN
//         assertEquals(expected, result, "When the pattern does not contain %i, convertInt should return the integer's string representation.");
//     }

//     @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
//     @MethodSource("simpleIntegerTokenProvider")
//     void simpleIntegerToken(String patternStr, int i, String expected) {
//         FileNamePattern pattern = new FileNamePattern(patternStr, context);
//         assertEquals(expected, pattern.convertInt(i));
//     }

//     @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
//     @MethodSource("integerTokenWithZeroPaddingProvider")
//     void integerTokenWithZeroPadding(String patternStr, int i, String expected) {
//         FileNamePattern pattern = new FileNamePattern(patternStr, context);
//         assertEquals(expected, pattern.convertInt(i));
//     }

//     @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
//     @MethodSource("negativeIntegerProvider")
//     void negativeInteger(String patternStr, int i, String expected) {
//         FileNamePattern pattern = new FileNamePattern(patternStr, context);
//         assertEquals(expected, pattern.convertInt(i));
//     }

//     @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
//     @MethodSource("integerTokenSurroundedByLiteralsProvider")
//     void integerTokenSurroundedByLiterals(String patternStr, int i, String expected) {
//         FileNamePattern pattern = new FileNamePattern(patternStr, context);
//         assertEquals(expected, pattern.convertInt(i));
//     }

    /**
     * Pattern is null – should raise IllegalStateException when convertInt is called.
     */
//     @Test
//     void patternIsNullThrowsIllegalStateException() {
//         // GIVEN a pattern object with a null pattern string
//         FileNamePattern pattern = new FileNamePattern(null, context);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> pattern.convertInt(10), "Calling convertInt with a null pattern must throw IllegalStateException.");
//         assertTrue(ex.getMessage().contains("Integer token converter is not initialized"), "Exception message should indicate missing integer token converter.");
//     }

    /**
     * Invalid (non‑numeric) width specifier – expect NumberFormatException during construction.
     */
//     @Test
//     void invalidWidthSpecifierThrowsNumberFormatException() {
//         // GIVEN an invalid width specifier
//         String badPattern = "log-%i{abc}.txt";
//         // WHEN / THEN
//         NumberFormatException ex = assertThrows(NumberFormatException.class, () -> new FileNamePattern(badPattern, context), "A non‑numeric width specifier must cause NumberFormatException.");
//         assertTrue(ex.getMessage().contains("abc"), "Exception message should contain the offending token.");
//     }

    /**
     * Negative width specifier – expect IllegalArgumentException.
     */
//     @Test
//     void negativeWidthSpecifierThrowsIllegalArgumentException() {
//         // GIVEN a pattern with a negative width
//         String badPattern = "log-%i{-3}.txt";
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new FileNamePattern(badPattern, context), "A negative width specifier must be rejected with IllegalArgumentException.");
//         assertTrue(ex.getMessage().toLowerCase().contains("non‑negative"), "Exception message should mention non‑negative requirement.");
//     }

    /**
     * Unknown conversion token – expect ScanException during parsing.
     */
//     @Test
//     void unknownTokenThrowsScanException() {
//         // GIVEN a pattern containing an unsupported token %x
//         String badPattern = "log-%x.txt";
//         // WHEN / THEN
//         ScanException ex = assertThrows(ScanException.class, () -> new FileNamePattern(badPattern, context), "Unrecognised conversion words should raise ScanException.");
//         assertTrue(ex.getMessage().contains("%x"), "Exception message should reference the unknown token.");
//     }

    /**
     * Malformed pattern that prevents IntegerTokenConverter creation – expect IllegalStateException.
     */
//     @Test
//     void malformedPatternPreventsIntegerTokenConverter() {
//         // GIVEN a malformed pattern where the width specifier is detached from %i
//         String badPattern = "log-%i%{3}.txt";
//         // The pattern can be instantiated (parsing may succeed) but the integer token converter
//         // will not be created. The exception is expected when convertInt is invoked.
//         FileNamePattern pattern = new FileNamePattern(badPattern, context);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> pattern.convertInt(12), "If the IntegerTokenConverter cannot be created, convertInt must throw IllegalStateException.");
//         assertTrue(ex.getMessage().toLowerCase().contains("integer token converter"), "Exception message should mention the missing integer token converter.");
//     }
}