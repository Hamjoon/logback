package ch.qos.logback.core.rolling.helper;

import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class FileNamePattern_toRegexForFixedDate_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for every test guarantees isolation
        context = new ContextBase();
    }

    static Stream<Arguments> literalOnlyProvider() {
        return Stream.of(Arguments.of(new Date(0), "log.txt"));
    }

    static Stream<Arguments> integerTokenOnlyProvider() {
        return Stream.of(Arguments.of(new Date(0), "(\\d+)"));
    }

    static Stream<Arguments> dateTokenOnlyProvider() {
        return Stream.of(Arguments.of(new Date(0), "1970-01-01"));
    }

    static Stream<Arguments> literalAndIntegerTokenProvider() {
        return Stream.of(Arguments.of(new Date(0), "log-(\\d+).txt"));
    }

    static Stream<Arguments> literalAndDateTokenProvider() {
        return Stream.of(Arguments.of(new Date(0), "log-1970-01-01.txt"));
    }

    static Stream<Arguments> combinedTokensProvider() {
        return Stream.of(Arguments.of(new Date(0), "log-(\\d+)-1970-01-01-(\\d+).txt"));
    }

    static Stream<Arguments> multipleConsecutiveIntegerTokensProvider() {
        return Stream.of(Arguments.of(new Date(0), "(\\d+)(\\d+)"));
    }

    static Stream<Arguments> emptyPatternProvider() {
        return Stream.of(Arguments.of(new Date(0), ""));
    }

    static Stream<Arguments> dateTokenDifferentFormatsProvider() {
        return Stream.of(// epoch
        Arguments.of(new Date(0), "19700101"), // one day after epoch
        Arguments.of(new Date(86_400_000L), "19700102"));
    }

    /**
     * Verify that a pattern containing a date token and an integer token is
     * converted to a regular expression where the date part is replaced by the
     * formatted date and the integer token becomes a capturing group.
     */
    @Test
    void toRegexForFixedDate_WithDateAndIntegerToken() {
        // given
        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", context);
        // when
        String regex = fnp.toRegexForFixedDate(cal.getTime());
        // then
        assertEquals("foo-2003.05.20-(\\d+).txt", regex);
    }

    /**
     * Verify that back‑slashes in the pattern are handled correctly (they are
     * “slashified” by the constructor) and that the resulting regular expression
     * contains the expected forward slashes.
     */
    @Test
    void toRegexForFixedDate_WithEscapedPath() {
        // given
        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        cal.set(2003, Calendar.MAY, 20, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // pattern contains Windows‑style backslashes; the constructor converts them
        FileNamePattern fnp = new FileNamePattern("\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt", context);
        // when
        String regex = fnp.toRegexForFixedDate(cal.getTime());
        // then
        // backslashes become forward slashes after slashify()
        assertEquals("/toto/foo-2003/05/20-(\\d+).txt", regex);
    }

    /**
     * Verify that a pattern without an integer token yields a regex that contains
     * only the formatted date (no capturing group).
     */
    @Test
    void toRegexForFixedDate_OnlyDateToken() {
        // given
        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        cal.set(2021, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 0);
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}.log", context);
        // when
        String regex = fnp.toRegexForFixedDate(cal.getTime());
        // then
        assertEquals("log-20211231.log", regex);
    }

    /**
     * literalOnly **
     */
    @ParameterizedTest(name = "{index}: pattern='log.txt'")
    @MethodSource("literalOnlyProvider")
    void literalOnly(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("log.txt", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * integerTokenOnly **
     */
    @ParameterizedTest(name = "{index}: pattern='%i'")
    @MethodSource("integerTokenOnlyProvider")
    void integerTokenOnly(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("%i", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * dateTokenOnly **
     */
    @ParameterizedTest(name = "{index}: pattern='%d{yyyy-MM-dd}'")
    @MethodSource("dateTokenOnlyProvider")
    void dateTokenOnly(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * literalAndIntegerToken **
     */
    @ParameterizedTest(name = "{index}: pattern='log-%i.txt'")
    @MethodSource("literalAndIntegerTokenProvider")
    void literalAndIntegerToken(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("log-%i.txt", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * literalAndDateToken **
     */
    @ParameterizedTest(name = "{index}: pattern='log-%d{yyyy-MM-dd}.txt'")
    @MethodSource("literalAndDateTokenProvider")
    void literalAndDateToken(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * combinedTokens **
     */
    @ParameterizedTest(name = "{index}: pattern='log-%i-%d{yyyy-MM-dd}-%i.txt'")
    @MethodSource("combinedTokensProvider")
    void combinedTokens(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("log-%i-%d{yyyy-MM-dd}-%i.txt", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * multipleConsecutiveIntegerTokens **
     */
    @ParameterizedTest(name = "{index}: pattern='%i%i'")
    @MethodSource("multipleConsecutiveIntegerTokensProvider")
    void multipleConsecutiveIntegerTokens(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("%i%i", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * emptyPattern **
     */
    @ParameterizedTest(name = "{index}: pattern=''")
    @MethodSource("emptyPatternProvider")
    void emptyPattern(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * nullDateWithDateToken **
     */
    @Test
    void nullDateWithDateToken() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.txt", context);
        // Cast null to Date to disambiguate the overloaded method.
        assertThrows(NullPointerException.class, () -> fnp.toRegexForFixedDate((Date) null), "Expected NullPointerException when date is null and pattern contains a date token");
    }

    /**
     * dateTokenDifferentFormats **
     */
    @ParameterizedTest(name = "{index}: pattern='%d{yyyyMMdd}' date={1}")
    @MethodSource("dateTokenDifferentFormatsProvider")
    void dateTokenDifferentFormats(Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern("%d{yyyyMMdd}", context);
        assertEquals(expected, fnp.toRegexForFixedDate(date));
    }

    /**
     * invalidDateFormat **
     */
    @Test
    void invalidDateFormat() {
        FileNamePattern fnp = new FileNamePattern("%d{invalid_format}.txt", context);
        // The DateTokenConverter validates the format when converting; we expect
        // an IllegalArgumentException to be propagated.
        assertThrows(IllegalArgumentException.class, () -> fnp.toRegexForFixedDate(new Date(0)), "Expected IllegalArgumentException for an invalid date format");
    }
}
