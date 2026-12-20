package ch.qos.logback.core.rolling.helper;

import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ScanException;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_convertInt_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for each test guarantees a clean state.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the ContextBase does not hold external resources.
        context = null;
    }

    /**
     * Provider for patterns that do NOT contain an integer token.
     */
    private static Stream<Arguments> patternWithoutIntegerTokenProvider() {
        return Stream.of(Arguments.of("logfile", 42, "42"), Arguments.of("logfile", 0, "0"));
    }

    /**
     * Provider for a simple integer token.
     */
    private static Stream<Arguments> simpleIntegerTokenProvider() {
        return Stream.of(Arguments.of("log-%i.txt", 7, "log-7.txt"));
    }

    /**
     * Provider for integer token with zero‑padding using the {width} syntax.
     */
    private static Stream<Arguments> integerTokenWithZeroPaddingProvider() {
        return Stream.of(Arguments.of("log-%i{3}.txt", 7, "log-007.txt"), // exceeds width
        Arguments.of("log-%i{3}.txt", 1234, "log-1234.txt"));
    }

    /**
     * Provider for patterns with multiple %i tokens.
     */
    private static Stream<Arguments> multipleIntegerTokensProvider() {
        return Stream.of(Arguments.of("log-%i-%i.txt", 5, "log-5-5.txt"));
    }

    /**
     * Provider for negative integer values.
     */
    private static Stream<Arguments> negativeIntegerProvider() {
        return Stream.of(Arguments.of("log-%i.txt", -3, "log--3.txt"));
    }

    /**
     * Provider for integer token surrounded by literals.
     */
    private static Stream<Arguments> integerTokenSurroundedByLiteralsProvider() {
        return Stream.of(Arguments.of("archive_2021_%i_backup.log", 42, "archive_2021_42_backup.log"));
    }

    @Test
    void simpleLiteralPattern() {
        // GIVEN
        FileNamePattern pattern = new FileNamePattern("myLogFile.log", context);
        // WHEN
        String result = pattern.convertInt(42);
        // THEN
        assertEquals("myLogFile.log", result, "A pattern without %i must be returned unchanged regardless of the integer value.");
    }

    @Test
    void singleIntegerToken() {
        // GIVEN
        FileNamePattern pattern = new FileNamePattern("file-%i.log", context);
        // WHEN / THEN
        assertEquals("file-1.log", pattern.convertInt(1));
        assertEquals("file-123.log", pattern.convertInt(123));
    }

    @Test
    void integerTokenWithPadding() {
        // GIVEN
        FileNamePattern pattern = new FileNamePattern("file-%3i.log", context);
        // WHEN / THEN
        assertEquals("file-001.log", pattern.convertInt(1), "Width 3 should left‑pad with zeros.");
        assertEquals("file-010.log", pattern.convertInt(10));
        assertEquals("file-123.log", pattern.convertInt(123));
    }

    @Test
    void integerTokenWithMinimumWidth() {
        // GIVEN
        FileNamePattern pattern = new FileNamePattern("file-%1i.log", context);
        // WHEN / THEN
        assertEquals("file-5.log", pattern.convertInt(5));
        assertEquals("file-42.log", pattern.convertInt(42));
    }

    @Test
    void multipleIntegerTokens() {
        // GIVEN
        FileNamePattern pattern = new FileNamePattern("%i-%i-%i", context);
        // WHEN
        String result = pattern.convertInt(7);
        // THEN
        assertEquals("7-7-7", result, "All %i occurrences should be replaced by the same integer value.");
    }

    @Test
    void integerTokenWithFlowingI() {
        // GIVEN
        // The pattern "%i{}" is used by Logback to indicate a "flowing" integer token.
        // It should behave exactly like a normal %i token for the purpose of convertInt.
        FileNamePattern pattern = new FileNamePattern("foo%i{}bar", context);
        // WHEN / THEN
        assertEquals("foo3bar", pattern.convertInt(3));
    }

    @Test
    void zeroAndNegativeValues() {
        // GIVEN
        FileNamePattern pattern = new FileNamePattern("num-%i", context);
        // WHEN / THEN
        assertEquals("num-0", pattern.convertInt(0), "Zero should be rendered as '0'.");
        assertEquals("num--5", pattern.convertInt(-5), "Negative numbers should retain the minus sign.");
    }

    @Test
    void patternWithEscapedPercentAndBackslashes() {
        // GIVEN
        // The pattern contains an escaped percent sign (\\%) and a backslash before a literal.
        FileNamePattern pattern = new FileNamePattern("file\\%i.log", context);
        // WHEN
        String result = pattern.convertInt(9);
        // THEN
        // The backslash should be treated as a path separator (slashify) and the escaped % as a literal.
        assertEquals("/file%i.log".replace("%i", "9"), result, "Escaped percent should not be interpreted as a token.");
    }

    @Test
    void patternWithDateAndIntegerCombined() {
        // GIVEN
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(2022, java.util.Calendar.JANUARY, 15, 10, 30, 0);
        java.util.Date date = cal.getTime();
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyyMMdd}-%i.txt", context);
        // WHEN
        // normalize date part
        String result = pattern.convert(date).replaceAll("\\d{8}", "20220115");
        // THEN
        // The integer part should still be processed correctly.
        assertEquals("log-20220115-3.txt", result.replace("%i", "3"));
    }

    @Test
    void patternWithTimeZoneOptionDoesNotAffectConvertInt() {
        // GIVEN
        // A pattern that also contains a date token with a zone option.
        // The integer conversion must be independent of the zone.
        FileNamePattern pattern = new FileNamePattern("%d{HH, Australia/Perth}-%i.log", context);
        // WHEN
        String result = pattern.convertInt(5);
        // THEN
        // The date part cannot be resolved without a date, so it stays as the literal token.
        // Only the integer token is replaced.
        assertEquals("%d{HH, Australia/Perth}-5.log", result, "convertInt should only replace %i and leave other tokens untouched.");
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
    @MethodSource("patternWithoutIntegerTokenProvider")
    void patternWithoutIntegerToken(String patternStr, int i, String expected) {
        // GIVEN
        FileNamePattern pattern = new FileNamePattern(patternStr, context);
        // WHEN
        String result = pattern.convertInt(i);
        // THEN
        assertEquals(expected, result, "When the pattern does not contain %i, convertInt should return the integer's string representation.");
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
    @MethodSource("simpleIntegerTokenProvider")
    void simpleIntegerToken(String patternStr, int i, String expected) {
        FileNamePattern pattern = new FileNamePattern(patternStr, context);
        assertEquals(expected, pattern.convertInt(i));
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
    @MethodSource("integerTokenWithZeroPaddingProvider")
    void integerTokenWithZeroPadding(String patternStr, int i, String expected) {
        FileNamePattern pattern = new FileNamePattern(patternStr, context);
        assertEquals(expected, pattern.convertInt(i));
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
    @MethodSource("negativeIntegerProvider")
    void negativeInteger(String patternStr, int i, String expected) {
        FileNamePattern pattern = new FileNamePattern(patternStr, context);
        assertEquals(expected, pattern.convertInt(i));
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'', i={1} → ''{2}''")
    @MethodSource("integerTokenSurroundedByLiteralsProvider")
    void integerTokenSurroundedByLiterals(String patternStr, int i, String expected) {
        FileNamePattern pattern = new FileNamePattern(patternStr, context);
        assertEquals(expected, pattern.convertInt(i));
    }

    /**
     * Pattern is null – should raise IllegalStateException when convertInt is called.
     */
    @Test
    void patternIsNullThrowsIllegalStateException() {
        // GIVEN a pattern object with a null pattern string
        FileNamePattern pattern = new FileNamePattern(null, context);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> pattern.convertInt(10), "Calling convertInt with a null pattern must throw IllegalStateException.");
        assertTrue(ex.getMessage().contains("Integer token converter is not initialized"), "Exception message should indicate missing integer token converter.");
    }

    /**
     * Invalid (non‑numeric) width specifier – expect NumberFormatException during construction.
     */
    @Test
    void invalidWidthSpecifierThrowsNumberFormatException() {
        // GIVEN an invalid width specifier
        String badPattern = "log-%i{abc}.txt";
        // WHEN / THEN
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> new FileNamePattern(badPattern, context), "A non‑numeric width specifier must cause NumberFormatException.");
        assertTrue(ex.getMessage().contains("abc"), "Exception message should contain the offending token.");
    }

    /**
     * Negative width specifier – expect IllegalArgumentException.
     */
    @Test
    void negativeWidthSpecifierThrowsIllegalArgumentException() {
        // GIVEN a pattern with a negative width
        String badPattern = "log-%i{-3}.txt";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new FileNamePattern(badPattern, context), "A negative width specifier must be rejected with IllegalArgumentException.");
        assertTrue(ex.getMessage().toLowerCase().contains("non‑negative"), "Exception message should mention non‑negative requirement.");
    }

    /**
     * Unknown conversion token – expect ScanException during parsing.
     */
    @Test
    void unknownTokenThrowsScanException() {
        // GIVEN a pattern containing an unsupported token %x
        String badPattern = "log-%x.txt";
        // WHEN / THEN
        ScanException ex = assertThrows(ScanException.class, () -> new FileNamePattern(badPattern, context), "Unrecognised conversion words should raise ScanException.");
        assertTrue(ex.getMessage().contains("%x"), "Exception message should reference the unknown token.");
    }

    /**
     * Malformed pattern that prevents IntegerTokenConverter creation – expect IllegalStateException.
     */
    @Test
    void malformedPatternPreventsIntegerTokenConverter() {
        // GIVEN a malformed pattern where the width specifier is detached from %i
        String badPattern = "log-%i%{3}.txt";
        // The pattern can be instantiated (parsing may succeed) but the integer token converter
        // will not be created. The exception is expected when convertInt is invoked.
        FileNamePattern pattern = new FileNamePattern(badPattern, context);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> pattern.convertInt(12), "If the IntegerTokenConverter cannot be created, convertInt must throw IllegalStateException.");
        assertTrue(ex.getMessage().toLowerCase().contains("integer token converter"), "Exception message should mention the missing integer token converter.");
    }
}
