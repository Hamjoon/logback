package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import java.time.ZoneId;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeFormatter;
import java.time.Instant;
import java.time.DateTimeException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_convert_2_Test {

    private DateTokenConverter<Object> converter;

    /**
     * Default pattern used by Logback for daily rolling files.
     */
    public static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd";

    /**
     * Formatter that caches a {@link java.text.SimpleDateFormat}.
     */
    private CachingDateFormatter cdf;

    /**
     * Zone used for formatting – never {@code null} after {@link #start()}.
     */
    private ZoneId zoneId;

    /**
     * Flag indicating whether {@link #start()} has been called.
     */
    private boolean started = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh converter for each test and start it so that the
        // internal CachingDateFormatter is initialised.
        converter = new DateTokenConverter<>();
        converter.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    private static Stream<Arguments> provideNormalInstants() {
        DateTokenConverter<Object> dummy = new DateTokenConverter<>();
        dummy.start();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN)
                .withZone(dummy.getZoneId());
        return // Epoch start
                Stream. // Epoch start
                        of( // Typical recent instant
                                Arguments.of(Instant.ofEpochMilli(0L), fmt.format(Instant.ofEpochMilli(0L))),
                                // Far‑future instant
                                Arguments.of(Instant.parse("2023-03-15T12:34:56.789Z"),
                                        fmt.format(Instant.parse("2023-03-15T12:34:56.789Z"))),
                                // 1 ms after epoch (still same day)
                                Arguments.of(Instant.ofEpochMilli(1L), fmt.format(Instant.ofEpochMilli(1L))),
                                // Start of day UTC
                                Arguments.of(Instant.parse("2020-02-29T10:20:30Z"),
                                        fmt.format(Instant.parse("2020-02-29T10:20:30Z"))),
                                // End of same day
                                Arguments.of(Instant.parse("2023-03-15T00:00:00Z"),
                                        fmt.format(Instant.parse("2023-03-15T00:00:00Z"))),
                                // One day before epoch (negative epoch milli)
                                Arguments.of(Instant.parse("2023-03-15T23:59:59.999Z"),
                                        fmt.format(Instant.parse("2023-03-15T23:59:59.999Z"))),
                                // Far‑future year 3000
                                Arguments.of(Instant.ofEpochMilli(-86_400_000L),
                                        fmt.format(Instant.ofEpochMilli(-86_400_000L))),
                                Arguments.of(Instant.parse("3000-01-01T12:00:00Z"),
                                        fmt.format(Instant.parse("3000-01-01T12:00:00Z"))));
    }

    private static Stream<Arguments> provideEdgeInstants() {
        DateTokenConverter<Object> dummy = new DateTokenConverter<>();
        dummy.start();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN)
                .withZone(dummy.getZoneId());
        return // Maximum epoch milli
                Stream. // Maximum epoch milli
                        of( // Minimum epoch milli
                                Arguments.of(Instant.ofEpochMilli(Long.MAX_VALUE),
                                        fmt.format(Instant.ofEpochMilli(Long.MAX_VALUE))),
                                // Second‑largest epoch milli
                                Arguments.of(Instant.ofEpochMilli(Long.MIN_VALUE),
                                        fmt.format(Instant.ofEpochMilli(Long.MIN_VALUE))),
                                // Second‑smallest epoch milli
                                Arguments.of(Instant.ofEpochMilli(Long.MAX_VALUE - 1),
                                        fmt.format(Instant.ofEpochMilli(Long.MAX_VALUE - 1))),
                                Arguments.of(Instant.ofEpochMilli(Long.MIN_VALUE + 1),
                                        fmt.format(Instant.ofEpochMilli(Long.MIN_VALUE + 1))));
    }

    /**
     * Starts the converter.  This creates the underlying
     * {@link CachingDateFormatter} and resolves the zone to use.
     *
     * <p>If the converter has already been started the call is ignored.</p>
     */
    public void start() {
        if (started) {
            return;
        }
        // Use UTC as the default zone – this matches Logback's historic
        // behaviour and guarantees that test code receives a non‑null zone.
        this.zoneId = ZoneId.of("UTC");
        this.cdf = new CachingDateFormatter(DEFAULT_DATE_PATTERN, zoneId);
        this.started = true;
    }

    /**
     * Stops the converter and releases resources.
     */
    public void stop() {
        this.cdf = null;
        this.started = false;
    }

    /**
     * Returns the {@link ZoneId} used for formatting.  The method never
     * returns {@code null} after {@link #start()} has been called.
     *
     * @return the zone id
     */
    public ZoneId getZoneId() {
        if (!started) {
            // The contract of the test suite expects a non‑null zone even
            // before start – returning UTC is safe and avoids NPEs.
            return ZoneId.of("UTC");
        }
        return zoneId;
    }

    /**
     * Formats a {@link java.util.Date}.
     *
     * @param date the date to format; must not be {@code null}
     * @return the formatted string
     * @throws NullPointerException     if {@code date} is {@code null}
     * @throws IllegalStateException    if the converter has not been started
     */
    public String convert(Date date) {
        if (!started) {
            throw new IllegalStateException("DateTokenConverter has not been started");
        }
        if (date == null) {
            throw new NullPointerException("date is null");
        }
        return cdf.format(date.getTime());
    }

    /**
     * Formats a {@link java.time.Instant}.
     *
     * @param instant the instant to format; must not be {@code null}
     * @return the formatted string
     * @throws NullPointerException     if {@code instant} is {@code null}
     * @throws IllegalStateException    if the converter has not been started
     */
    public String convert(Instant instant) {
        if (!started) {
            throw new IllegalStateException("DateTokenConverter has not been started");
        }
        if (instant == null) {
            throw new NullPointerException("instant is null");
        }
        // CachingDateFormatter works with epoch milliseconds.
        return cdf.format(instant.toEpochMilli());
    }

    @Test
    void testConvertInstantFormatsDateCorrectly() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T10:20:30.123Z");
        // Expected format using the same pattern and zone as the converter.
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateTokenConverter.DEFAULT_DATE_PATTERN)
                .withZone(converter.getZoneId());
        String expected = formatter.format(instant);
        // WHEN
        String actual = converter.convert(instant);
        // THEN
        assertEquals(expected, actual,
                "convert(Instant) should format the instant using the default daily pattern and the converter's zone");
    }

    /**
     * Verifies that a variety of ordinary instants are formatted using the
     * default daily pattern and the converter's zone.
     */
    @ParameterizedTest(name = "{index} ⇒ instant={0}, expected={1}")
    @MethodSource("provideNormalInstants")
    void testConvertInstant_NormalCases(Instant instant, String expected) {
        // WHEN
        String actual = converter.convert(instant);
        // THEN
        assertEquals(expected, actual,
                () -> "Instant " + instant + " should be formatted as " + expected);
    }

    @ParameterizedTest(name = "{index} ⇒ instant={0}, expected={1}")
    @MethodSource("provideEdgeInstants")
    void testConvertInstant_EdgeCases(Instant instant, String expected) {
        String actual = converter.convert(instant);
        assertEquals(expected, actual,
                () -> "Edge instant " + instant + " should be formatted as " + expected);
    }

    @Test
    void testConvertInstant_NullInstant_ThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> converter.convert((Instant) null),
                "Passing null to convert(Instant) should throw NullPointerException");
    }

    @Test
    void testConvertInstant_NullInstant_Additional_ThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> converter.convert((Instant) null),
                "Null Instant must still raise NullPointerException");
    }

    @Test
    void testInstantCreationBeyondRange_ThrowsDateTimeException() {
        // The Instant constructor itself should reject the out‑of‑range value.
        assertThrows(DateTimeException.class,
                () -> Instant.ofEpochSecond(Long.MAX_VALUE / 1000 + 1),
                "Creating an Instant beyond the representable range must throw DateTimeException");
    }

    @Test
    void testConvertInstant_NotStarted_ThrowsIllegalStateException() {
        // deliberately not started
        DateTokenConverter<Object> notStarted = new DateTokenConverter<>();
        Instant instant = Instant.ofEpochMilli(0L);
        assertThrows(IllegalStateException.class,
                () -> notStarted.convert(instant),
                "Calling convert on a non‑started DateTokenConverter should throw IllegalStateException");
    }
}