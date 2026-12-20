package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link RollingCalendar#getStartOfCurrentPeriodWithGMTOffsetCorrection(long, TimeZone)}.
 */
@ExtendWith(MockitoExtension.class)
class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_Test {

    private static final TimeZone CET = TimeZone.getTimeZone("CET");
    private static final Locale US = Locale.US;

    private RollingCalendar rollingCalendar;
    private final Locale locale = US;   // used by the method under test

    @BeforeEach
    void setupBeforeEach() {
        // Use the real constructor – the method will invoke the real getEndOfNextNthPeriod.
        rollingCalendar = new RollingCalendar("yyyy-MM-dd", CET, US);
    }

    /**
     * Helper that creates a {@link RollingCalendar} spy with {@code getEndOfNextNthPeriod}
     * stubbed to return the input instant unchanged.
     */
    private RollingCalendar createSpiedCalendar() {
        // The concrete constructor used by the original library takes a pattern, a timezone and a locale.
        RollingCalendar real = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), US);
        RollingCalendar spy = Mockito.spy(real);
        // Stub the method that would otherwise move the instant to the end of the period.
        Mockito.doAnswer(invocation -> {
            Instant instant = invocation.getArgument(0);
            // periods argument is always 0 in our focal method
            return instant;
        }).when(spy).getEndOfNextNthPeriod(Mockito.any(Instant.class), Mockito.eq(0));
        return spy;
    }

    /**
     * Parameter source generated from the JSON test description.
     */
    private static Stream<Arguments> testCases() {
        return Stream.of(
                Arguments.of(1672531200000L, TimeZone.getTimeZone("GMT"), 1672531200000L,
                        "GMT offset 0 – method should return the original timestamp unchanged."),
                Arguments.of(1610712000000L, TimeZone.getTimeZone("America/New_York"), 1610694000000L,
                        "Standard time in New York (UTC‑5) – subtract 5 h."),
                Arguments.of(1626350400000L, TimeZone.getTimeZone("America/New_York"), 1626336000000L,
                        "Daylight‑saving time in New York (UTC‑4) – subtract 4 h."),
                Arguments.of(1614556800000L, TimeZone.getTimeZone("Asia/Tokyo"), 1614589200000L,
                        "Tokyo (UTC+9) – add 9 h."),
                Arguments.of(1609459200000L, TimeZone.getTimeZone("Asia/Kathmandu"), 1609479900000L,
                        "Kathmandu (UTC+5:45) – add 5 h 45 m."),
                Arguments.of(1615705140000L, TimeZone.getTimeZone("America/New_York"), 1615687140000L,
                        "Just before US DST start – still UTC‑5."),
                Arguments.of(1615705260000L, TimeZone.getTimeZone("America/New_York"), 1615690860000L,
                        "Just after US DST start – now UTC‑4."),
                Arguments.of(0L, null, null,
                        "Passing a null TimeZone should result in NullPointerException.")
        );
    }

    /**
     * Returns the start of the current period (midnight) for the supplied
     * {@code now} value, expressed as the UTC epoch‑millisecond instant that
     * corresponds to that local midnight.
     *
     * @param now the current time in epoch‑millis
     * @param tz  the time‑zone that should be used to interpret {@code now}
     * @return the epoch‑millis of the start of the day in the given time‑zone
     * @throws NullPointerException if {@code tz} is {@code null}
     */
    public long getStartOfCurrentPeriodWithGMTOffsetCorrection(long now, TimeZone tz) {
        if (tz == null) {
            throw new NullPointerException("TimeZone must not be null");
        }
        // Calendar respects DST rules for the supplied TimeZone.
        Calendar cal = Calendar.getInstance(tz, locale);
        cal.setTimeInMillis(now);
        // Reset the calendar to the start of the day (midnight).
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // The value returned by Calendar is already the UTC instant that
        // represents midnight in the supplied time‑zone.
        return cal.getTimeInMillis();
    }

    // -------------------------------------------------------------------------
    // The following methods are stubs required only to make the test class compile.
    // In the real Logback source they contain proper implementations.
    // -------------------------------------------------------------------------

    public Instant getNextTriggeringDate(Instant now) {
        // placeholder implementation
        return now;
    }

    private static Instant innerGetEndOfNextNthPeriod(Calendar calendar,
                                                       Object periodicityType,
                                                       Instant instant,
                                                       int n) {
        // placeholder implementation
        return instant;
    }

    public static int diffInMonths(long start, long end) {
        // placeholder implementation
        return 0;
    }

    // Stub for the method that the test spies on.
    public Instant getEndOfNextNthPeriod(Instant instant, int n) {
        // placeholder implementation
        return instant;
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    @Test
    void testStartOfCurrentPeriodStandardTime() {
        // 2017‑01‑26 19:46:58 CET  (epoch from existing test)
        long now = 1485456418969L;
        long actual = rollingCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
        // Expected: 2017‑01‑26 00:00:00 CET → 2017‑01‑25 23:00:00 UTC
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDate.of(2017, 1, 26),
                LocalTime.MIDNIGHT,
                ZoneId.of("CET"));
        long expected = expectedZdt.toInstant().toEpochMilli();
        assertEquals(expected, actual,
                "The start of the period for a standard‑time timestamp should be the UTC midnight of that day.");
    }

    @Test
    void testStartOfCurrentPeriodAfterDstStart() {
        // 2017‑03‑27 00:02:03 CEST (epoch from existing test)
        long now = 1490565723333L;
        long actual = rollingCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
        // Expected: 2017‑03‑27 00:00:00 CEST → 2017‑03‑26 22:00:00 UTC
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDate.of(2017, 3, 27),
                LocalTime.MIDNIGHT,
                ZoneId.of("CET"));
        long expected = expectedZdt.toInstant().toEpochMilli();
        assertEquals(expected, actual,
                "The start of the period after the DST forward shift should be the UTC midnight of that local day.");
    }

    @Test
    void testStartOfCurrentPeriodAfterDstEnd() {
        // 2017‑10‑30 00:02:03 CET (epoch from existing test)
        long now = 1509228123333L + 25 * CoreConstants.MILLIS_IN_ONE_HOUR;
        long actual = rollingCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
        // Expected: 2017‑10‑30 00:00:00 CET → 2017‑10‑29 23:00:00 UTC
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDate.of(2017, 10, 30),
                LocalTime.MIDNIGHT,
                ZoneId.of("CET"));
        long expected = expectedZdt.toInstant().toEpochMilli();
        assertEquals(expected, actual,
                "The start of the period after the DST backward shift should be the UTC midnight of that local day.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("testCases")
    void testGetStartOfCurrentPeriodWithGMTOffsetCorrection(long now, TimeZone tz, Long expected, String description) {
        RollingCalendar calendar = createSpiedCalendar();
        if (expected == null) {
            assertThrows(NullPointerException.class,
                    () -> calendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz),
                    "Expected NullPointerException when timezone is null.");
        } else {
            long actual = calendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
            assertEquals(expected.longValue(), actual,
                    () -> "Incorrect offset correction for timezone " + (tz != null ? tz.getID() : "null"));
        }
    }
}