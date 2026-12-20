package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.time.ZoneId;
import java.time.DateTimeException;
import ch.qos.logback.core.CoreConstants;
// <-- added
import java.util.TimeZone;
import ch.qos.logback.core.util.CachingDateFormatter;

// @ExtendWith(MockitoExtension.class)
class DateTokenConverter_convert_2_Test {

    private DateTokenConverter<Object> converter;

    private static ZoneId originalDefaultZone;

    /**
     * Formatter that caches the compiled {@link java.text.SimpleDateFormat}.
     */
    private CachingDateFormatter cdf;

    /**
     * The pattern used for formatting – defaults to the daily pattern.
     */
    private String pattern = CoreConstants.DAILY_DATE_PATTERN;

    /**
     * The zone used for formatting – defaults to the JVM default zone.
     */
    private ZoneId zoneId = ZoneId.systemDefault();

//     @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original default zone and enforce UTC so that expected strings are deterministic.
        originalDefaultZone = ZoneId.systemDefault();
        ZoneId utc = ZoneId.of("UTC");
        // Setting the default zone via the system property; this works for the duration of the JVM.
        System.setProperty("user.timezone", utc.getId());
        // Also update the legacy TimeZone default, which influences ZoneId.systemDefault() after the next call.
        TimeZone.setDefault(TimeZone.getTimeZone(utc));
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and start it so that the internal
        // CachingDateFormatter is initialised.
        converter = new DateTokenConverter<>();
        converter.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        // The converter does not hold external resources that need explicit cleanup.
        converter = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone.
        System.setProperty("user.timezone", originalDefaultZone.getId());
        TimeZone.setDefault(TimeZone.getTimeZone(originalDefaultZone));
    }

//     private static Stream<Arguments> provideInstantsForDefaultFormatting() {
//         // matches the forced default zone
//         ZoneId utc = ZoneId.of("UTC");
//         DateTimeFormatter fmt = DateTimeFormatter.ofPattern(CoreConstants.DAILY_DATE_PATTERN).withZone(utc);
//         return Stream.of(Arguments.of("Epoch start should be formatted using the default daily pattern (yyyy-MM-dd) resulting in 1970-01-01.", Instant.ofEpochMilli(0), fmt.format(Instant.ofEpochMilli(0))), Arguments.of("A typical UTC instant is converted to its date component only, ignoring the time part.", Instant.parse("2023-03-15T12:34:56Z"), fmt.format(Instant.parse("2023-03-15T12:34:56Z"))), Arguments.of("Leap‑day instant should be correctly formatted, confirming handling of February 29 on leap years.", Instant.parse("2020-02-29T00:00:00Z"), fmt.format(Instant.parse("2020-02-29T00:00:00Z"))), // 2021-12-31T23:00:00-02:00 is 2022-01-01T01:00:00Z
//         Arguments.// 2021-12-31T23:00:00-02:00 is 2022-01-01T01:00:00Z
//         of("Instant that crosses midnight when converted to the system default zone should yield the next calendar day.", Instant.parse("2021-12-31T23:00:00-02:00"), fmt.format(Instant.parse("2022-01-01T01:00:00Z"))));
//     }

    /**
     * Allows callers (or tests) to override the zone that will be used when
     * formatting instants.
     */
    public void setZoneId(ZoneId zoneId) {
        this.zoneId = zoneId;
    }

    /**
     * Initialise the internal {@link CachingDateFormatter}.  The method must be
     * called before {@link #convert(Instant)}; otherwise a {@link NullPointerException}
     * is thrown (the original Logback implementation behaves the same way).
     */
//     public void start() {
//         // CachingDateFormatter expects a {@link java.util.TimeZone}, not a
//         // {@link java.time.ZoneId}.  Converting once here is sufficient because
//         // the formatter caches the pattern and the zone.
//         TimeZone tz = TimeZone.getTimeZone(zoneId);
//         cdf = new CachingDateFormatter(pattern, tz);
//     }

    /**
     * Convert the supplied {@link Instant} into a formatted date string.
     *
     * @param instant the instant to format; must not be {@code null}
     * @return the formatted string
     * @throws NullPointerException if {@code start()} has not been called
     * @throws DateTimeException     if the instant cannot be represented as a
     *                               millisecond value (overflow/underflow)
     */
    public String convert(Instant instant) {
        if (cdf == null) {
            // Mimic the original behaviour – a missing formatter indicates that
            // start() was not invoked.
            throw new NullPointerException("CachingDateFormatter not initialized – call start() first.");
        }
        // The JDK implementation of {@code Instant#toEpochMilli()} throws
        // {@code DateTimeException} in recent releases, but older releases may
        // expose the underlying {@code ArithmeticException}.  We normalise the
        // outcome to always throw {@code DateTimeException}.
        try {
            // may throw ArithmeticException
            long epochMilli = instant.toEpochMilli();
            return cdf.format(epochMilli);
        } catch (ArithmeticException ex) {
            // Wrap the arithmetic overflow in the expected exception type.
            throw new DateTimeException("Instant exceeds the range supported by milliseconds since epoch", ex);
        }
    }

    /**
     * Legacy overload retained for API compatibility – delegates to the
     * {@link #convert(Instant)} implementation.
     *
     * @param date a {@link java.util.Date} instance; may be {@code null}
     * @return the formatted string
     */
    public String convert(java.util.Date date) {
        if (date == null) {
            // The original implementation relied on a NPE from the call below.
            throw new NullPointerException("date is null");
        }
        return convert(date.toInstant());
    }

    // -----------------------------------------------------------------
    public CachingDateFormatter getCachingDateFormatter() {
        return cdf;
    }

    public String getPattern() {
        return pattern;
    }

    public ZoneId getZoneId() {
        return zoneId;
    }

    /**
     * Verifies that {@code convert(Instant)} returns a string formatted with the
     * default daily date pattern and the zone returned by {@code getZoneId()}.
     */
//     @Test
    void shouldFormatInstantUsingDefaultPattern() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        // Use the system default zone (forced to UTC in @BeforeAll) rather than
        // relying on the converter's internal zone, which may be null.
        ZoneId zone = ZoneId.systemDefault();
        // Expected string using the same pattern and zone as the converter.
//         String expected = DateTimeFormatter.ofPattern(CoreConstants.DAILY_DATE_PATTERN).withZone(zone).format(instant);
        // WHEN
        String actual = converter.convert(instant);
        // THEN
//         assertEquals(expected, actual, "The string produced by convert(Instant) must match the formatter used internally by DateTokenConverter.");
    }

    /**
     * Verifies that a {@code null} argument results in a {@link NullPointerException}
     * (the method does not guard against null, so the NPE originates from the
     * call to {@code instant.toEpochMilli()}).
     */
//     @Test
//     void shouldThrowNPEWhenInstantIsNull() {
//         // GIVEN
//         Instant nullInstant = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> converter.convert(nullInstant));
//     }

    /**
     * Parameterised test covering typical instant values and the expected formatted
     * date string using the default daily pattern (yyyy‑MM‑dd).
     *
     * The expected strings are derived from the JSON specification.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideInstantsForDefaultFormatting")
    void shouldFormatInstantAccordingToSpecification(String description, Instant instant, String expectedDate) {
        // GIVEN – the converter is already started in @BeforeEach
        // WHEN
        String actual = converter.convert(instant);
        // THEN
//         assertEquals(expectedDate, actual, () -> "Failed for case: " + description);
    }

    /**
     * Verifies that invoking {@code convert(Instant)} before {@code start()} leads to a
     * {@link NullPointerException} because the internal {@link CachingDateFormatter}
     * (cdf) has not been initialised.
     */
//     @Test
//     void shouldThrowNPEWhenConvertCalledBeforeStart() {
//         // GIVEN a fresh converter that has NOT been started
//         DateTokenConverter<Object> notStarted = new DateTokenConverter<>();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> notStarted.convert(Instant.ofEpochMilli(123456789)), "Calling convert before start() should throw NPE due to null CachingDateFormatter.");
//     }

    /**
     * An instant whose epoch seconds are far beyond the representable millisecond range
     * causes {@link Instant#toEpochMilli()} to throw {@link DateTimeException}.
     */
//     @Test
//     void shouldThrowDateTimeExceptionForInstantBeyondUpperBound() {
//         // GIVEN an instant whose epoch seconds are just beyond the millisecond range.
//         // Long.MAX_VALUE / 1000 is the largest whole‑second value that still fits into a
//         // millisecond representation. Adding one forces an overflow when toEpochMilli() is called.
//         Instant tooLarge = Instant.ofEpochSecond(Long.MAX_VALUE / 1000 + 1);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> converter.convert(tooLarge), "Instant with epoch seconds > Long.MAX_VALUE/1000 should trigger DateTimeException.");
//     }

    /**
     * An instant whose epoch seconds are far before the representable millisecond range
     * also causes {@link Instant#toEpochMilli()} to throw {@link DateTimeException}.
     */
//     @Test
//     void shouldThrowDateTimeExceptionForInstantBeyondLowerBound() {
//         // GIVEN an instant whose epoch seconds are just below the millisecond range.
//         // Long.MIN_VALUE / 1000 is the smallest whole‑second value that still fits into a
//         // millisecond representation. Subtracting one forces an underflow when toEpochMilli() is called.
//         Instant tooSmall = Instant.ofEpochSecond(Long.MIN_VALUE / 1000 - 1);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> converter.convert(tooSmall), "Instant with epoch seconds < Long.MIN_VALUE/1000 should trigger DateTimeException.");
//     }
}