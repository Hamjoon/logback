package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_getEndOfNextNthPeriod_Test {

    /**
     * Ensure a deterministic locale for the whole test suite.
     */
    @BeforeAll
    static void setupBeforeAll() {
        Locale.setDefault(Locale.US);
    }

    /**
     * Sets the {@code periodicityType} field of the given {@link RollingCalendar}
     * instance via reflection.
     */
    private static void setPeriodicity(RollingCalendar rc, PeriodicityType type) {
        try {
            Field f = RollingCalendar.class.getDeclaredField("periodicityType");
            f.setAccessible(true);
            f.set(rc, type);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> dailyProvider() {
        return Stream.of(Arguments.of("Next day after 2023-03-15T10:23:45Z", "2023-03-15T10:23:45Z", 1, "2023-03-16T00:00:00Z"), Arguments.of("Cross‑year boundary with 2 days", "2023-12-31T23:59:59Z", 2, "2024-01-02T00:00:00Z"), Arguments.of("Zero periods on exact day start", "2023-06-01T00:00:00Z", 0, "2023-06-01T00:00:00Z"), Arguments.of("Edge case: instant exactly on day start, periods=0", "2023-05-10T00:00:00Z", 0, "2023-05-10T00:00:00Z"), Arguments.of("Non‑leap year Feb 28 → Mar 1", "2023-02-28T10:15:30Z", 1, "2023-03-01T00:00:00Z"), Arguments.of("Leap year Feb 28 → Feb 29", "2024-02-28T10:15:30Z", 1, "2024-02-29T00:00:00Z"));
    }

    private static Stream<Arguments> hourlyProvider() {
        return Stream.of(Arguments.of("Round up to next hour", "2023-04-10T14:37:12Z", 1, "2023-04-10T15:00:00Z"), Arguments.of("Cross midnight with 3 hours", "2023-04-10T23:59:59Z", 3, "2023-04-11T02:00:00Z"), Arguments.of("Zero periods on hour boundary", "2023-04-10T14:00:00Z", 0, "2023-04-10T14:00:00Z"), Arguments.of("Add two hours from exact hour", "2023-04-10T14:00:00Z", 2, "2023-04-10T16:00:00Z"));
    }

    private static Stream<Arguments> minutelyProvider() {
        return Stream.of(Arguments.of("Round up to next minute", "2023-07-01T12:34:45Z", 1, "2023-07-01T12:35:00Z"), Arguments.of("Cross hour with two minutes", "2023-07-01T12:59:59Z", 2, "2023-07-01T13:01:00Z"), Arguments.of("Zero periods on minute boundary", "2023-07-01T12:34:00Z", 0, "2023-07-01T12:34:00Z"), Arguments.of("Add five minutes from minute start", "2023-07-01T12:34:00Z", 5, "2023-07-01T12:39:00Z"));
    }

    private static Stream<Arguments> secondlyProvider() {
        return Stream.of(Arguments.of("Round up to next second (fractional part discarded)", "2023-08-20T05:15:30.500Z", 1, "2023-08-20T05:15:31Z"), Arguments.of("Zero periods on exact second", "2023-08-20T05:15:30Z", 0, "2023-08-20T05:15:30Z"), Arguments.of("Add ten seconds", "2023-08-20T05:15:30Z", 10, "2023-08-20T05:15:40Z"));
    }

    private static Stream<Arguments> weeklyProvider() {
        return Stream.of(Arguments.of("Next week start (Monday) from mid‑week", "2023-09-13T09:00:00Z", 1, "2023-09-18T00:00:00Z"), Arguments.of("Cross year boundary with two weeks", "2023-12-30T23:59:59Z", 2, "2024-01-08T00:00:00Z"), Arguments.of("Zero periods – instant mid‑week", "2023-09-13T09:00:00Z", 0, "2023-09-11T00:00:00Z"), Arguments.of("Instant exactly at week start, one week forward", "2023-09-11T00:00:00Z", 1, "2023-09-18T00:00:00Z"));
    }

    private static Stream<Arguments> monthlyProvider() {
        return Stream.of(Arguments.of("Next month start", "2023-01-15T10:00:00Z", 1, "2023-02-01T00:00:00Z"), Arguments.of("Month with fewer days (Jan 31 → Feb 1)", "2023-01-31T23:59:59Z", 1, "2023-02-01T00:00:00Z"), Arguments.of("Three months crossing year boundary", "2023-11-30T12:00:00Z", 3, "2024-02-01T00:00:00Z"), Arguments.of("Leap‑year Jan 31 → Feb 1", "2020-01-31T23:59:59Z", 1, "2020-02-01T00:00:00Z"), Arguments.of("Leap day Feb 29 → Mar 1", "2020-02-29T12:00:00Z", 1, "2020-03-01T00:00:00Z"), Arguments.of("Zero periods – return start of current month", "2023-07-15T12:34:56Z", 0, "2023-07-01T00:00:00Z"));
    }

    private static Stream<Arguments> largePeriodProvider() {
        return Stream.of(Arguments.of("Daily 365 periods → same day next year", "2023-01-01T12:00:00Z", 365, "2024-01-01T00:00:00Z"), Arguments.of("Monthly 12 periods → same month next year", "2023-01-15T00:00:00Z", 12, "2024-01-01T00:00:00Z"), Arguments.of("Weekly 52 periods → start of week next year", "2023-01-02T00:00:00Z", 52, "2024-01-01T00:00:00Z"));
    }

    /**
     * Verify that a daily RollingCalendar correctly computes the start of the
     * next day when the period count is 1. The calendar is created with GMT so
     * that daylight‑saving rules do not interfere with the calculation.
     */
    @Test
    void getEndOfNextNthPeriod_oneDayForward_GMT() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        Instant startOfDay = Instant.ofEpochMilli(0L);
        Instant result = rc.getEndOfNextNthPeriod(startOfDay, 1);
        Instant expected = Instant.ofEpochMilli(86_400_000L);
        assertEquals(expected, result, "The next daily period should be exactly one day later");
    }

    /**
     * Verify that a negative period count moves the instant backwards.
     * Using the same GMT calendar, moving one period back from the start of
     * 1970‑01‑02 should give the start of 1970‑01‑01.
     */
    @Test
    void getEndOfNextNthPeriod_oneDayBackward_GMT() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        Instant startOfSecondDay = Instant.ofEpochMilli(86_400_000L);
        Instant result = rc.getEndOfNextNthPeriod(startOfSecondDay, -1);
        Instant expected = Instant.ofEpochMilli(0L);
        assertEquals(expected, result, "A period count of -1 should move the instant one day backwards");
    }

    /**
     * Verify that with a daily pattern in a timezone that observes DST (CET),
     * a period count of 0 returns the start of the current day, correctly
     * applying the timezone offset that is in effect at the supplied instant.
     *
     * The reference instant corresponds to 2017‑03‑26 00:02:03 CET
     * (UTC+01:00). The expected start of that day is 2017‑03‑26 00:00:00 CET,
     * which is 2017‑03‑25 23:00:00 UTC → epoch 1490475600000L.
     */
    @Test
    void getEndOfNextNthPeriod_zeroPeriods_ReturnsStartOfCurrentDay_CET() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("CET"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        Instant insideDay = Instant.ofEpochMilli(1_490_482_923_333L);
        Instant result = rc.getEndOfNextNthPeriod(insideDay, 0);
        Instant expected = Instant.ofEpochMilli(1_490_475_600_000L);
        assertEquals(expected, result, "Zero periods should round the instant down to the start of the current day respecting the timezone offset");
    }

    /**
     * Verify that crossing a DST transition still yields the correct next daily
     * boundary. The test uses the same CET calendar and an instant just before
     * the spring‑forward change (2017‑03‑26 00:02:03 CET). The next daily period
     * should start at 2017‑03‑27 00:00:00 CEST (UTC+02:00), which corresponds to
     * epoch 1490565600000L.
     */
    @Test
    void getEndOfNextNthPeriod_oneDayForwardAcrossDST_CET() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("CET"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        Instant beforeDST = Instant.ofEpochMilli(1_490_482_923_333L);
        Instant result = rc.getEndOfNextNthPeriod(beforeDST, 1);
        Instant expected = Instant.ofEpochMilli(1_490_565_600_000L);
        assertEquals(expected, result, "The next daily period after a DST spring‑forward should reflect the new offset");
    }

    // ------------------- Daily periodicity ------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dailyProvider")
    void dailyPeriodicity(String description, String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant result = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, result, description);
    }

    // ------------------- Hourly periodicity ------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("hourlyProvider")
    void hourlyPeriodicity(String description, String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_HOUR);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant result = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, result, description);
    }

    // ------------------- Minutely periodicity ------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("minutelyProvider")
    void minutelyPeriodicity(String description, String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_MINUTE);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant result = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, result, description);
    }

    // ------------------- Secondly periodicity ------------------- //
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("secondlyProvider")
//     void secondlyPeriodicity(String description, String instantStr, int periods, String expectedStr) {
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss", TimeZone.getTimeZone("GMT"), Locale.US);
//         setPeriodicity(rc, PeriodicityType.SECONDLY);
//         Instant instant = Instant.parse(instantStr);
//         Instant expected = Instant.parse(expectedStr);
//         Instant result = rc.getEndOfNextNthPeriod(instant, periods);
//         assertEquals(expected, result, description);
//     }

    // ------------------- Weekly periodicity ------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("weeklyProvider")
    void weeklyPeriodicity(String description, String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = new RollingCalendar("yyyy-ww", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_WEEK);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant result = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, result, description);
    }

    // ------------------- Monthly periodicity ------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("monthlyProvider")
    void monthlyPeriodicity(String description, String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_MONTH);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant result = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, result, description);
    }

    // ------------------- Erroneous periodicity (fallback) ------------------- //
    @org.junit.jupiter.api.Test
    void erroneousPeriodicityThrows() {
        RollingCalendar rc = new RollingCalendar("invalid-pattern", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.ERRONEOUS);
        Instant instant = Instant.parse("2023-05-01T00:00:00Z");
        assertThrows(IllegalArgumentException.class, () -> rc.getEndOfNextNthPeriod(instant, 1), "ERRONEOUS periodicity should cause IllegalArgumentException");
    }

    // ------------------- Invalid arguments ------------------- //
    @org.junit.jupiter.api.Test
    void nullInstantThrows() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        assertThrows(NullPointerException.class, () -> rc.getEndOfNextNthPeriod(null, 1), "Null instant must result in NullPointerException");
    }

    @org.junit.jupiter.api.Test
    void negativePeriodsThrow() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        Instant instant = Instant.parse("2023-06-01T00:00:00Z");
        assertThrows(IllegalArgumentException.class, () -> rc.getEndOfNextNthPeriod(instant, -1), "Negative period count must cause IllegalArgumentException");
    }

    // ------------------- Large period counts across years ------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largePeriodProvider")
    void largePeriodCounts(String description, String instantStr, int periods, String expectedStr) {
        // Determine periodicity from description
        PeriodicityType type;
        if (description.toLowerCase().contains("daily")) {
            type = PeriodicityType.TOP_OF_DAY;
        } else if (description.toLowerCase().contains("monthly")) {
            type = PeriodicityType.TOP_OF_MONTH;
        } else {
            type = PeriodicityType.TOP_OF_WEEK;
        }
        RollingCalendar rc = new RollingCalendar("pattern", TimeZone.getTimeZone("GMT"), Locale.US);
        setPeriodicity(rc, type);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant result = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, result, description);
    }

    // ------------------- Period count overflow (secondly) ------------------- //
//     @org.junit.jupiter.api.Test
//     void secondlyOverflowThrows() {
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss", TimeZone.getTimeZone("GMT"), Locale.US);
//         setPeriodicity(rc, PeriodicityType.SECONDLY);
//         Instant instant = Instant.parse("2023-01-01T00:00:00Z");
//         int huge = Integer.MAX_VALUE;
//         assertThrows(IllegalArgumentException.class, () -> rc.getEndOfNextNthPeriod(instant, huge), "Overflowing period count for secondly periodicity should throw IllegalArgumentException");
//     }
}