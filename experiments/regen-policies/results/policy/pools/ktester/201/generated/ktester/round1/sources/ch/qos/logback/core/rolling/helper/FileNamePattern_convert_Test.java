package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_convert_Test {

    /**
     * Shared Logback context used by every {@link FileNamePattern} instance.
     */
    private static Context context;

    /**
     * Instance under test – created in {@link #setupBeforeEach()}.
     */
    private FileNamePattern fileNamePattern;

    @BeforeAll
    static void setupBeforeAll() {
        // a simple ContextBase is sufficient for the tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // the concrete pattern is set in each test method; we initialise the field to avoid NPE
        fileNamePattern = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // reset the instance after each test
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing special to clean up; just help the GC
        context = null;
    }

    /* --------------------------------------------------------------------- *
     * Helper to inject a mock Converter into the private headTokenConverter *
     * --------------------------------------------------------------------- */
    private static void injectHeadTokenConverter(FileNamePattern fnp, Converter<Object> converter) throws Exception {
        Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
        field.setAccessible(true);
        field.set(fnp, converter);
    }

    /**
     * Verify that a plain date pattern correctly formats a {@link Date} object.
     */
    @Test
    void convertDateObject() {
        // given
        Calendar cal = Calendar.getInstance();
        // 2022-01-15 10:30:45
        cal.set(2022, Calendar.JANUARY, 15, 10, 30, 45);
        Date date = cal.getTime();
        fileNamePattern = new FileNamePattern("log-%d{yyyy.MM.dd_HH.mm.ss}", context);
        // when
        String result = fileNamePattern.convert(date);
        // then
        assertEquals("log-2022.01.15_10.30.45", result);
    }

    /**
     * Verify that a plain date pattern correctly formats an {@link Instant}.
     */
    @Test
    void convertInstantObject() {
        // given
        Instant instant = Instant.parse("2023-07-04T12:34:56Z");
        // The pattern does not contain a time‑zone, so the default zone (UTC) is used.
        fileNamePattern = new FileNamePattern("run-%d{yyyyMMdd'T'HHmmss}", context);
        // when
        String result = fileNamePattern.convert(instant);
        // then
        assertEquals("run-20230704T123456", result);
    }

    /**
     * Verify that an integer (autoboxed to {@link Integer}) is formatted correctly
     * using the integer token {@code %i}.
     */
    @Test
    void convertIntegerObject() {
        // given
        fileNamePattern = new FileNamePattern("file-%i.log", context);
        // autoboxed int
        Integer number = 7;
        // when
        String result = fileNamePattern.convert(number);
        // then
        assertEquals("file-7.log", result);
    }

    /**
     * Verify that a pattern containing both a date token and an integer token
     * produces the expected combined result.
     */
    @Test
    void convertDateAndIntegerTogether() {
        // given
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.DECEMBER, 31, 23, 59);
        Date date = cal.getTime();
        fileNamePattern = new FileNamePattern("%d{yyyyMMdd}_%i", context);
        Integer idx = 42;
        // when – use the multiple‑argument API because the pattern contains two tokens
        String result = fileNamePattern.convertMultipleArguments(new Object[] { date, idx });
        // then
        assertEquals("20211231_42", result);
    }

    /**
     * Verify that escaped characters are preserved and that the pattern parser
     * correctly handles a literal percent sign.
     */
    @Test
    void convertPatternWithEscapedPercent() {
        // given
        fileNamePattern = new FileNamePattern("backup\\%i-%d{yyyyMMdd}", context);
        Calendar cal = Calendar.getInstance();
        // leap day
        cal.set(2020, Calendar.FEBRUARY, 29);
        Date date = cal.getTime();
        // when – only the date token needs a value; the escaped %i is literal text
        String result = fileNamePattern.convert(date);
        // then
        // The backslash escapes the percent, so the literal "%i" should appear in the output.
        assertEquals("backup%i-20200229", result);
    }

    /**
     * Verify that the method works with a {@link java.time.Instant} when the pattern
     * contains a time‑zone option.
     */
    @Test
    void convertInstantWithTimeZoneOption() {
        // given
        ZoneId zone = ZoneId.of("America/New_York");
        // pattern includes a zone id after a comma
        fileNamePattern = new FileNamePattern("%d{HH, " + zone.getId() + "}", context);
        // 11:00 in New York (EDT)
        Instant instant = Instant.parse("2022-10-01T15:00:00Z");
        // when
        String result = fileNamePattern.convert(instant);
        // then
        assertEquals("11", result);
    }

    @Test
    void convert_NoConverters_HeadTokenNull_ReturnsEmptyString() throws Exception {
        // given: a pattern instance with no converters (headTokenConverter stays null)
        fileNamePattern = new FileNamePattern("", context);
        // when
        String result = fileNamePattern.convert("anyObject");
        // then
        assertEquals("", result, "When headTokenConverter is null the method should return an empty string");
    }

    @Test
    void convert_SingleConverter_AppendsConvertedValue() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert("sample")).thenReturn("converted:sample");
        when(mockConverter.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("", context);
        injectHeadTokenConverter(fileNamePattern, mockConverter);
        // when
        String result = fileNamePattern.convert("sample");
        // then
        assertEquals("converted:sample", result);
        verify(mockConverter).convert("sample");
        verify(mockConverter).getNext();
    }

    @Test
    void convert_MultipleConverters_ThreeLinkedConverters() throws Exception {
        // given three mocks linked via getNext()
        @SuppressWarnings("unchecked")
        Converter<Object> first = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> second = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> third = mock(Converter.class);
        when(first.convert(123)).thenReturn("first-123|");
        when(second.convert(123)).thenReturn("second-123|");
        when(third.convert(123)).thenReturn("third-123");
        when(first.getNext()).thenReturn(second);
        when(second.getNext()).thenReturn(third);
        when(third.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("", context);
        injectHeadTokenConverter(fileNamePattern, first);
        // when
        String result = fileNamePattern.convert(123);
        // then
        assertEquals("first-123|second-123|third-123", result);
        verify(first).convert(123);
        verify(second).convert(123);
        verify(third).convert(123);
    }

    @Test
    void convert_ConverterReturnsNull_AppendsLiteralNull() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert("nullTest")).thenReturn(null);
        when(mockConverter.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("", context);
        injectHeadTokenConverter(fileNamePattern, mockConverter);
        // when
        String result = fileNamePattern.convert("nullTest");
        // then
        assertEquals("null", result, "StringBuilder.append(null) should produce the literal \"null\"");
    }

    @Test
    void convert_ConverterThrowsRuntimeException_Propagates() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert("exception")).thenThrow(new RuntimeException("boom"));
        // No stubbing of getNext() – it is never reached because the exception is thrown
        fileNamePattern = new FileNamePattern("", context);
        injectHeadTokenConverter(fileNamePattern, mockConverter);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> fileNamePattern.convert("exception"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void convert_ConverterThrowsNullPointerException_Propagates() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert(null)).thenThrow(new NullPointerException("null arg"));
        // No stubbing of getNext()
        fileNamePattern = new FileNamePattern("", context);
        injectHeadTokenConverter(fileNamePattern, mockConverter);
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> fileNamePattern.convert(null));
        assertEquals("null arg", ex.getMessage());
    }

    @Test
    void convert_ConverterThrowsIllegalArgumentException_Propagates() throws Exception {
        // given
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert("invalid")).thenThrow(new IllegalArgumentException("bad value"));
        // No stubbing of getNext()
        fileNamePattern = new FileNamePattern("", context);
        injectHeadTokenConverter(fileNamePattern, mockConverter);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fileNamePattern.convert("invalid"));
        assertEquals("bad value", ex.getMessage());
    }

    @Test
    void convert_GetNextThrowsRuntimeException_Propagates() throws Exception {
        // given: first converter works, but its getNext() throws
        @SuppressWarnings("unchecked")
        Converter<Object> first = mock(Converter.class);
        when(first.convert("any")).thenReturn("first");
        when(first.getNext()).thenThrow(new RuntimeException("next failed"));
        fileNamePattern = new FileNamePattern("", context);
        injectHeadTokenConverter(fileNamePattern, first);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> fileNamePattern.convert("any"));
        assertEquals("next failed", ex.getMessage());
    }
}
