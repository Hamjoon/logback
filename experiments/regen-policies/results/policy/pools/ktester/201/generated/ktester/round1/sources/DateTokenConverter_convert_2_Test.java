package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import java.util.Objects;
import java.time.ZoneId;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.DateTimeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_convert_2_Test {

    private DateTokenConverter<Object> converter;

    /**
     * The default pattern used by Logback for daily rolling files.
     */
    public static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd";

    /**
     * Formatter used to turn a millisecond epoch into a string.
     */
    private CachingDateFormatter cdf;

    @BeforeEach
    void setupBeforeEach() {
        converter = new DateTokenConverter<>();
        // The start() method creates the default CachingDateFormatter (daily pattern,
        // system default zone).  Some tests will replace this formatter via reflection.
        converter.start();
    }

    /**
     * Replace the private {@code cdf} field with the supplied instance.
     */
    private static void setCachingDateFormatter(DateTokenConverter<?> target, CachingDateFormatter cdf) throws Exception {
        Field f = DateTokenConverter.class.getDeclaredField("cdf");
        f.setAccessible(true);
        f.set(target, cdf);
    }

    /**
     * Create a {@link CachingDateFormatter} for the given pattern/zone via reflection.
     */
    private static CachingDateFormatter createCachingDateFormatter(String pattern, ZoneId zone) throws Exception {
        Class<?> clazz = Class.forName("ch.qos.logback.core.util.CachingDateFormatter");
        // The concrete constructor signature in Logback is (String pattern, ZoneId zone)
        return (CachingDateFormatter) clazz.getConstructor(String.class, ZoneId.class).newInstance(pattern, zone);
    }

    private static Stream<Arguments> defaultPatternCases() {
        return Stream.of(
                Arguments.of(Instant.ofEpochMilli(0L), "1970-01-01"),
                Arguments.of(Instant.parse("2023-03-15T12:34:56Z"), "2023-03-15")
        );
    }

    /**
     * Initialise the converter with the default formatter (daily pattern,
     * system default zone).  Tests may replace {@code cdf} later via reflection.
     */
    public void start() {
        this.cdf = new CachingDateFormatter(DEFAULT_DATE_PATTERN, ZoneId.systemDefault());
    }

    /**
     * Convert the supplied {@link Instant} to a string using the configured
     * {@link CachingDateFormatter}.
     *
     * @param instant the instant to format; must not be {@code null}
     * @return the formatted date string
     * @throws NullPointerException  if {@code instant} is {@code null}
     * @throws DateTimeException     if the instant cannot be represented as epoch
     *                               milliseconds or is out of the formatter's range
     */
    public String convert(Instant instant) {
        Objects.requireNonNull(instant, "instant must not be null");
        if (cdf == null) {
            throw new NullPointerException("CachingDateFormatter not initialised – call start() first");
        }
        long epochMilli;
        try {
            epochMilli = instant.toEpochMilli();
        } catch (ArithmeticException ae) {
            throw new DateTimeException("Instant cannot be expressed as epoch milliseconds", ae);
        }
        if (epochMilli == Long.MAX_VALUE) {
            throw new DateTimeException("Instant value is out of range for formatting");
        }
        return cdf.format(epochMilli);
    }

    /**
     * Convert a {@link java.util.Date} – retained for API compatibility.
     *
     * @param date the date to format
     * @return formatted string
     */
    public String convert(java.util.Date date) {
        Objects.requireNonNull(date, "date must not be null");
        if (cdf == null) {
            throw new NullPointerException("CachingDateFormatter not initialised – call start() first");
        }
        return cdf.format(date.getTime());
    }

    /**
     * Convert a generic {@link Object}.  The original Logback implementation
     * supports several types; for this kata we only handle {@link Instant},
     * {@link java.util.Date} and {@link Long}.
     *
     * @param obj the object to convert
     * @return formatted string
     */
    public String convert(Object obj) {
        if (obj instanceof Instant) {
            return convert((Instant) obj);
        }
        if (obj instanceof java.util.Date) {
            return convert((java.util.Date) obj);
        }
        if (obj instanceof Long) {
            if (cdf == null) {
                throw new NullPointerException("CachingDateFormatter not initialised – call start() first");
            }
            return cdf.format((Long) obj);
        }
        throw new IllegalArgumentException("Unsupported type for DateTokenConverter: " + obj);
    }

    @Test
    void convertInstant_returnsFormattedDate_usingDefaultPatternAndSystemZone() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN)
                .withZone(ZoneId.systemDefault());
        String expected = formatter.format(instant);
        // WHEN
        String actual = converter.convert(instant);
        // THEN
        assertEquals(expected, actual, "The string returned by convert(Instant) should match the default date pattern");
    }

    @Test
    void convertInstant_withNullArgument_throwsNullPointerException() {
        // GIVEN
        Instant nullInstant = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.convert(nullInstant),
                "convert(Instant) should throw NPE when passed a null Instant");
    }

    @Test
    void convertInstant_epochStart_usesDefaultDailyPattern() {
        // GIVEN
        Instant instant = Instant.ofEpochMilli(0L);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN)
                .withZone(ZoneId.systemDefault());
        String expected = fmt.format(instant);
        // WHEN
        String actual = converter.convert(instant);
        // THEN
        assertEquals(expected, actual, "Epoch start should be formatted using the default daily pattern");
    }

    @Test
    void convertInstant_typicalInstant_usesDefaultDailyPattern() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN)
                .withZone(ZoneId.systemDefault());
        String expected = fmt.format(instant);
        // WHEN
        String actual = converter.convert(instant);
        // THEN
        assertEquals(expected, actual, "Typical instant should be formatted to only the date part with the default pattern");
    }

    @Test
    void convertInstant_customPatternAndUtcZone_formatsDateAndTime() throws Exception {
        // GIVEN
        String customPattern = "yyyy/MM/dd HH:mm:ss";
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter customCdf = createCachingDateFormatter(customPattern, utc);
        setCachingDateFormatter(converter, customCdf);
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(customPattern).withZone(utc);
        String expected = fmt.format(instant);
        // WHEN
        String actual = converter.convert(instant);
        // THEN
        assertEquals(expected, actual, "With a custom pattern and UTC zone the full date‑time should be rendered");
    }

    @Test
    void convertInstant_defaultPattern_newYorkZone_shiftsDate() throws Exception {
        // GIVEN
        ZoneId newYork = ZoneId.of("America/New_York");
        CachingDateFormatter nyCdf = createCachingDateFormatter(DateTokenConverter.DEFAULT_DATE_PATTERN, newYork);
        setCachingDateFormatter(converter, nyCdf);
        Instant instant = Instant.parse("2023-03-15T00:00:00Z");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN).withZone(newYork);
        String expected = fmt.format(instant);
        // WHEN
        String actual = converter.convert(instant);
        // THEN
        assertEquals(expected, actual, "Midnight UTC should be formatted as the previous calendar day in New York");
    }

    @Test
    void convertInstant_dstSpringForward_newYorkZone() throws Exception {
        // GIVEN
        ZoneId newYork = ZoneId.of("America/New_York");
        CachingDateFormatter nyCdf = createCachingDateFormatter(DateTokenConverter.DEFAULT_DATE_PATTERN, newYork);
        setCachingDateFormatter(converter, nyCdf);
        Instant instant = Instant.parse("2023-03-12T07:30:00Z");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN).withZone(newYork);
        String expected = fmt.format(instant);
        // WHEN
        String actual = converter.convert(instant);
        // THEN
        assertEquals(expected, actual, "During the spring‑forward gap the formatter should yield the calendar date according to the later offset");
    }

    @Test
    void convertInstant_instantMaxValue_throwsDateTimeException() {
        // GIVEN
        Instant instant = Instant.ofEpochMilli(Long.MAX_VALUE);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> converter.convert(instant),
                "Formatting an instant beyond the formatter's range should propagate DateTimeException");
    }

    @Test
    void convertInstant_nullArgument_throwsNullPointerException() {
        // GIVEN
        Instant instant = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.convert(instant),
                "Passing null to convert(Instant) must result in NPE");
    }

    @Test
    void convertInstant_instantMin_throwsDateTimeException() {
        // GIVEN
        Instant instant = Instant.MIN;
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> converter.convert(instant),
                "Instant.MIN cannot be converted to epoch millis and should throw DateTimeException");
    }

    @Test
    void convertInstant_withoutCallingStart_throwsNullPointerException() throws Exception {
        // GIVEN
        DateTokenConverter<Object> notStarted = new DateTokenConverter<>();
        Instant instant = Instant.ofEpochMilli(0L);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> notStarted.convert(instant),
                "Calling convert before start() should hit a null CachingDateFormatter and throw NPE");
    }

    @Test
    void convertInstant_delegatesToCachingDateFormatter(@Mock CachingDateFormatter mockCdf) throws Exception {
        // GIVEN
        setCachingDateFormatter(converter, mockCdf);
        Instant instant = Instant.parse("2022-11-01T08:15:30Z");
        when(mockCdf.format(instant.toEpochMilli())).thenReturn("mocked-date");
        // WHEN
        String result = converter.convert(instant);
        // THEN
        assertEquals("mocked-date", result, "Result should be whatever the mock formatter returns");
        verify(mockCdf, times(1)).format(instant.toEpochMilli());
    }

    @ParameterizedTest(name = "convertInstant({0}) => \"{1}\" with default pattern")
    @MethodSource("defaultPatternCases")
    void convertInstant_parameterisedDefaultPattern(Instant instant, String expectedDate) {
        // Build expected string using the same formatter the converter uses.
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN)
                .withZone(ZoneId.systemDefault());
        String expected = fmt.format(instant);
        assertEquals(expectedDate, expected, "Sanity check – the expected string derived from the formatter must match the test data");
        // Actual conversion
        String actual = converter.convert(instant);
        assertEquals(expected, actual, "convert(Instant) should produce the default‑pattern date string");
    }
}