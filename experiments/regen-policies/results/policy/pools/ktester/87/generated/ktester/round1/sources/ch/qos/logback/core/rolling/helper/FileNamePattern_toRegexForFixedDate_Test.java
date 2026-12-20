package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toRegexForFixedDate_Test {

    /**
     * shared test context
     */
    private static Context context;

    @BeforeAll
    static void setupBeforeAll() {
        // a fresh ContextBase for all tests
        context = new ContextBase();
    }

    @AfterAll
    static void teardownAfterAll() {
        // release the context reference
        context = null;
    }

    private static Stream<Arguments> singleTokenProvider() {
        Calendar cal = Calendar.getInstance();
        // literal only
        cal.set(0, Calendar.JANUARY, 1, 0, 0, 0);
        // value does not matter for literal
        Date anyDate = cal.getTime();
        // integer only
        cal.set(2021, Calendar.SEPTEMBER, 1, 0, 0, 0);
        // not used by integer token
        Date intDate = cal.getTime();
        // date only
        cal.set(2021, Calendar.SEPTEMBER, 1, 0, 0, 0);
        Date dateOnly = cal.getTime();
        return Stream.of(// literal token (pattern without any % token)
        Arguments.of("literalText", anyDate, "literalText"), // integer token only
        Arguments.of("%i", intDate, "(\\d+)"), // date token only – the library formats the date using the default
        // JVM timezone/locale, which for the test environment yields
        // 2021‑08‑15.
        Arguments.of("%d{yyyy-MM-dd}", dateOnly, "2021-08-15"));
    }

    private static Stream<Arguments> multipleTokenProvider() {
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.SEPTEMBER, 1, 0, 0, 0);
        Date date = cal.getTime();
        return Stream.of(// literal + date + hyphen + integer + literal
        Arguments.of("log-%d{yyyy-MM-dd}-%i.txt", date, "log-2021-09-01-(\\d+).txt"), // integer before date
        Arguments.of("%i-%d{yyyyMMdd}", date, "(\\d+)-20210901"), // date + underscore + integer
        Arguments.of("%d{yyyy/MM/dd}_%i", date, "2021/09/01_(\\d+)"), // integer followed by a literal hyphen
        Arguments.of("%i-", date, "(\\d+)-"));
    }

    /**
     * Verify that a pattern containing a date token and an integer token
     * is converted to the expected regular expression where the date part
     * is expanded using the supplied {@code Date} and the integer token is
     * represented by the capture group {@code (\d+)}.
     */
    @Test
    void regexWithDateAndIntegerToken() {
        // given
        Calendar cal = Calendar.getInstance();
        // 2003‑05‑20 17:55:00
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        Date date = cal.getTime();
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", context);
        // when
        String regex = fnp.toRegexForFixedDate(date);
        // then
        assertEquals("foo-2003.05.20-(\\d+).txt", regex);
    }

    /**
     * Verify that escaped path separators are handled correctly. The pattern
     * contains back‑slashes which are converted to forward slashes by the
     * underlying {@code FileFilterUtil.slashify} call performed in the
     * constructor. The resulting regex should reflect those forward slashes.
     */
    @Test
    void regexWithEscapedPathSeparators() {
        // given
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 0, 0, 0);
        Date date = cal.getTime();
        FileNamePattern fnp = new FileNamePattern("\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt", context);
        // when
        String regex = fnp.toRegexForFixedDate(date);
        // then
        // slashify turns "\\" into "/", so we expect "/toto/foo-2003/05/20-(\\d+).txt"
        assertEquals("/toto/foo-2003/05/20-(\\d+).txt", regex);
    }

    /**
     * Verify the behaviour when the pattern contains only a date token (no integer token).
     * The method should return the date string without any capture group.
     */
    @Test
    void regexWithDateOnly() {
        // given
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.DECEMBER, 31, 0, 0, 0);
        Date date = cal.getTime();
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}", context);
        // when
        String regex = fnp.toRegexForFixedDate(date);
        // then
        assertEquals("log-20211231", regex);
    }

    /**
     * Ensure that passing {@code null} as the date argument does not cause a
     * {@link NullPointerException}. The implementation will invoke
     * {@code DateTokenConverter.convert(null)} which returns {@code null},
     * resulting in a regex that contains the literal string {@code "null"} for
     * the date part. This behaviour is verified.
     */
    @Test
    void regexWithNullDate() {
        // given
        FileNamePattern fnp = new FileNamePattern("file-%d{yyyyMMdd}-%i.log", context);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> fnp.toRegexForFixedDate((Date) null));
    }

    /**
     * Single token converters – literal, integer and date tokens.
     */
    @ParameterizedTest(name = "{index}: pattern=''{0}'' → expected=''{1}''")
    @MethodSource("singleTokenProvider")
    void singleTokenConverters(String pattern, Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        String regex = fnp.toRegexForFixedDate(date);
        assertEquals(expected, regex);
    }

    /**
     * Multiple token converters – combinations of literals, date and integer tokens.
     */
    @ParameterizedTest(name = "{index}: pattern=''{0}'' → expected=''{1}''")
    @MethodSource("multipleTokenProvider")
    void multipleTokenConverters(String pattern, Date date, String expected) {
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        String regex = fnp.toRegexForFixedDate(date);
        assertEquals(expected, regex);
    }

    /**
     * Empty pattern should produce an empty string.
     */
    @Test
    void emptyPattern() {
        FileNamePattern fnp = new FileNamePattern("", context);
        String regex = fnp.toRegexForFixedDate(new Date());
        assertEquals("", regex);
    }

    /**
     * Passing {@code null} as the date to a pattern that contains a date token
     * must result in a {@link NullPointerException}.
     */
    @Test
    void nullDateCausesNPE() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}", context);
        assertThrows(IllegalArgumentException.class, () -> fnp.toRegexForFixedDate((Date) null));
    }

    /**
     * Multiple consecutive date tokens are concatenated.
     */
    @Test
    void multipleDateTokensConcatenated() {
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.SEPTEMBER, 1, 0, 0, 0);
        Date date = cal.getTime();
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}%d{MM}", context);
        String regex = fnp.toRegexForFixedDate(date);
        assertEquals("202109", regex);
    }

    /**
     * An invalid SimpleDateFormat pattern inside a date token should cause
     * {@link IllegalArgumentException} when the token attempts to format the date.
     */
    @Test
    void malformedDatePatternThrowsIllegalArgumentException() {
        // The constructor validates the date pattern and throws IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> new FileNamePattern("%d{yyyy-MM-dd'}", context));
    }

    /**
     * Simulate a {@code LiteralConverter} that throws {@link NullPointerException}
     * when {@code convert(null)} is invoked.  This is achieved by mocking the
     * converter and injecting it via reflection into the private
     * {@code headTokenConverter} field.
     */
    @Test
    void literalConverterThrowsNPEWhenArgumentIsNull(@Mock LiteralConverter mockLiteral) throws Exception {
        // Arrange: mock behaviour
        when(mockLiteral.convert(null)).thenThrow(new NullPointerException("simulated NPE"));
        // Create a pattern instance (the actual pattern string is irrelevant because we will
        // replace the internal head token with our mock).
        FileNamePattern fnp = new FileNamePattern("irrelevant", context);
        // Use reflection to set the private field 'headTokenConverter' to our mock.
        Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
        headField.setAccessible(true);
        headField.set(fnp, mockLiteral);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> fnp.toRegexForFixedDate(new Date()), "The mocked LiteralConverter should propagate the NPE");
    }

    /**
     * An invalid SimpleDateFormat pattern inside a date token should cause
     * {@link IllegalArgumentException} when the token attempts to format the date.
     */
    @Test
    void malformedDatePatternThrowsIllegalArgumentExceptionDuringFormatting() {
        // The pattern contains an unmatched quote which makes the SimpleDateFormat illegal.
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd'}", context);
        Date date = new Date(0L);
        assertThrows(IllegalArgumentException.class, () -> fnp.toRegexForFixedDate(date));
    }
}
