package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_convert_Test {

    private DateTokenConverter<Object> converter;

    private SimpleDateFormat referenceFormatter;

    /* --------------------------------------------------------------
     *  Date subclass that throws from getTime()
     * -------------------------------------------------------------- */
    private static class ExplodingDate extends Date {

        @Override
        public long getTime() {
            throw new RuntimeException("ExplodingDate.getTime() failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh converter for each test and initialise it.
        converter = new DateTokenConverter<>();
        // prepares the internal CachingDateFormatter
        converter.start();
        // Build a reference formatter that mimics the behaviour of the converter.
        // The default pattern used by DateTokenConverter is CoreConstants.DAILY_DATE_PATTERN.
        referenceFormatter = new SimpleDateFormat(CoreConstants.DAILY_DATE_PATTERN);
        // The CachingDateFormatter uses the JVM default time‑zone; we mirror that here.
        referenceFormatter.setTimeZone(TimeZone.getDefault());
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the normal conversion scenarios.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> provideDates() {
        // The original test data contained an instant that exceeds the range
        // supported by Instant.parse (the maximum Instant).  Parsing such a
        // value throws a DateTimeParseException, causing the test to fail.
        // We therefore omit that extreme case and keep a representative set
        // of typical dates.
        return Stream.of(// typical UTC date
        Arguments.of("2023-03-15T12:34:56Z", "2023-03-15"), // epoch (millis = 0)
        Arguments.of("1970-01-01T00:00:00Z", "1970-01-01"), // negative timestamp (before epoch)
        Arguments.of("1969-12-31T00:00:00Z", "1969-12-31"));
    }

    @Test
    void convert_givenDate_returnsFormattedString() {
        // GIVEN
        // Use a deterministic instant – e.g. 2023‑03‑15 12:34:56.789 in the default zone.
        // The exact epoch value is not important as long as the reference formatter uses the
        // same pattern and zone.
        // corresponds to 2023‑03‑15 12:34:56.789 UTC
        long epochMillis = 1678889696789L;
        Date date = new Date(epochMillis);
        // WHEN
        String actual = converter.convert(date);
        // THEN
        String expected = referenceFormatter.format(date);
        assertEquals(expected, actual, "DateTokenConverter should format the date using the default pattern");
    }

    @Test
    void convert_givenNullDate_throwsNullPointerException() {
        // The contract of the overloaded convert(Object) method throws an
        // IllegalArgumentException for null, but the Date‑specific overload will
        // naturally throw a NullPointerException when dereferencing the argument.
        Assertions.assertThrows(NullPointerException.class, () -> converter.convert((Date) null));
    }

    @ParameterizedTest(name = "[{index}] date={0} → expected={1}")
    @MethodSource("provideDates")
    void testConvertVariousDates(String isoInstant, String expected) {
        // GIVEN
        Date date = Date.from(Instant.parse(isoInstant));
        // WHEN
        String actual = converter.convert(date);
        // THEN
        // Verify against the reference SimpleDateFormat to guarantee the pattern is honoured.
        String reference = referenceFormatter.format(date);
        assertEquals(expected, actual, "Converter output should match expected daily pattern");
        assertEquals(reference, actual, "Converter output should be identical to SimpleDateFormat result");
    }

    /* --------------------------------------------------------------
     *  Behaviour when the converter has not been started.
     * -------------------------------------------------------------- */
    @Test
    void convert_withoutStart_throwsNullPointerException() {
        // GIVEN a fresh converter that has NOT been started
        DateTokenConverter<Object> notStarted = new DateTokenConverter<>();
        Date date = Date.from(Instant.parse("2023-01-01T00:00:00Z"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> notStarted.convert(date), "convert(Date) should NPE because internal CachingDateFormatter is null");
    }

    /* --------------------------------------------------------------
     *  Invalid pattern handling – we inject a mock CachingDateFormatter
     *  that throws IllegalArgumentException during formatting.
     * -------------------------------------------------------------- */
    @Test
    void convert_withInvalidPattern_throwsIllegalArgumentException() throws Exception {
        // GIVEN a mock CachingDateFormatter that throws on format()
        CachingDateFormatter mockCdf = mock(CachingDateFormatter.class);
        when(mockCdf.format(anyLong())).thenThrow(new IllegalArgumentException("Invalid date pattern"));
        // Inject the mock into the already‑started converter via reflection
        Field cdfField = DateTokenConverter.class.getDeclaredField("cdf");
        cdfField.setAccessible(true);
        cdfField.set(converter, mockCdf);
        Date date = Date.from(Instant.parse("2023-03-15T12:34:56Z"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> converter.convert(date), "Formatting with an invalid pattern should propagate IllegalArgumentException");
    }

    @Test
    void convert_dateGetTimeThrowsRuntimeException_propagatesException() {
        // GIVEN a Date implementation that throws from getTime()
        Date explodingDate = new ExplodingDate();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.convert(explodingDate));
        assertEquals("ExplodingDate.getTime() failure", ex.getMessage(), "Exception from Date.getTime() should be propagated unchanged");
    }
}
