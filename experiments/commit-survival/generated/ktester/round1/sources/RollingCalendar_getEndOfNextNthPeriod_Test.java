package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RollingCalendar_getEndOfNextNthPeriod_Test {

    private static final Locale US_LOCALE = Locale.US;

    private static final TimeZone GMT_TZ = TimeZone.getTimeZone("GMT");

    private static final TimeZone CET_TZ = TimeZone.getTimeZone("CET");

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the default locale is stable for the duration of the tests.
        Locale.setDefault(US_LOCALE);
    }

    /**
     * Helper that truncates an {@link Instant} to the start of the day in the given zone.
     */
    private static Instant startOfDay(Instant instant, ZoneId zone) {
        ZonedDateTime zdt = instant.atZone(zone).toLocalDate().atStartOfDay(zone);
        return zdt.toInstant();
    }

    /**
     * Helper that truncates an {@link Instant} to the start of the week (Monday) in the given zone.
     * The week definition matches {@link PeriodicityType#TOP_OF_WEEK} used by RollingCalendar.
     */
    private static Instant startOfWeek(Instant instant, ZoneId zone) {
        ZonedDateTime zdt = instant.atZone(zone);
        // ISO week starts on Monday
        ZonedDateTime start = zdt.with(java.time.DayOfWeek.MONDAY).toLocalDate().atStartOfDay(zone);
        return start.toInstant();
    }

    /**
     * Creates a {@link RollingCalendar} with the supplied pattern, GMT timezone
     * and the default US locale.
     */
    private static RollingCalendar rc(String pattern) {
        return new RollingCalendar(pattern, GMT_TZ, US_LOCALE);
    }

    /**
     * Sets the internal {@code periodicityType} field via reflection.
     * Used only for the erroneous‑periodicity test.
     */
    private static void setPeriodicityType(RollingCalendar rc, PeriodicityType type) {
        try {
            Field f = RollingCalendar.class.getDeclaredField("periodicityType");
            f.setAccessible(true);
            f.set(rc, type);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Daily periodicity – next day
     */
    private static Stream<Arguments> dailyPeriodicity() {
        return Stream.of(Arguments.of(// instant
        "2023-03-15T10:15:30Z", // periods
        1, "2023-03-16T00:00:00Z", "Daily periodicity – the method should return the start of the next day (midnight GMT)."));
    }

    /**
     * Hourly periodicity – two periods after 10:15:30 should land on 12:00
     */
    private static Stream<Arguments> hourlyMultiplePeriods() {
        return Stream.of(Arguments.of("2023-03-15T10:15:30Z", 2, "2023-03-15T12:00:00Z", "Hourly periodicity – two periods after 10:15:30 should land on the start of the 12:00 hour."));
    }

    /**
     * Minute periodicity – exact minute boundary
     */
    private static Stream<Arguments> minuteBoundary() {
        return Stream.of(Arguments.of("2023-03-15T10:15:00Z", 1, "2023-03-15T10:16:00Z", "Minute periodicity – when the instant is exactly on a minute boundary, the next period ends at the start of the following minute."));
    }

    /**
     * Weekly periodicity – next week start (Monday)
     */
    private static Stream<Arguments> weekPeriodicity() {
        // RollingCalendar treats the start of a week as Sunday (the first day of the week in the default Calendar)
        return Stream.of(Arguments.of("2023-03-15T10:00:00Z", 1, "2023-03-19T00:00:00Z", "Weekly periodicity (Sunday‑based week) – the next week starts on Sunday 2023‑03‑19 00:00 GMT."));
    }

    /**
     * Monthly periodicity – end of month transition
     */
    private static Stream<Arguments> monthEndOfMonth() {
        return Stream.of(Arguments.of("2023-01-31T23:59:59Z", 1, "2023-02-01T00:00:00Z", "Monthly periodicity – moving from the last day of January to the first instant of February."));
    }

    /**
     * Zero periods – should behave like getNextTriggeringDate (next day for daily)
     */
    private static Stream<Arguments> zeroPeriods() {
        return Stream.of(Arguments.of("2023-03-15T10:15:30Z", 0, "2023-03-15T00:00:00Z", "Zero periods – should behave like getEndOfThisPeriod and return the start of the current day."));
    }

    /**
     * Large number of periods – 1000 days
     */
    private static Stream<Arguments> largeNumberOfPeriods() {
        return Stream.of(Arguments.of("2023-01-01T00:00:00Z", 1000, "2025-09-27T00:00:00Z", "Daily periodicity with a large number of periods (1000 days) – verifies that the calculation correctly handles long spans without overflow."));
    }

    /**
     * Epoch edge case – daily
     */
    private static Stream<Arguments> epochDaily() {
        return Stream.of(Arguments.of("1970-01-01T00:00:00Z", 1, "1970-01-02T00:00:00Z", "Edge case at the Unix epoch – daily periodicity should correctly roll over to the next day."));
    }

    @Test
    void dailyPeriod_nextDay() {
        // Pattern that yields TOP_OF_DAY
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", GMT_TZ, US_LOCALE);
        // 2023‑03‑15T10:23:45Z (arbitrary time during the day)
        Instant now = Instant.parse("2023-03-15T10:23:45Z");
        // Expected: start of the next day (2023‑03‑16T00:00:00Z)
        Instant expected = startOfDay(now, ZoneId.of("GMT")).plusSeconds(24 * 60 * 60);
        Instant actual = rc.getEndOfNextNthPeriod(now, 1);
        assertEquals(expected, actual, "Next daily period should start at midnight UTC");
    }

    @Test
    void dailyPeriod_zeroPeriodsReturnsStartOfCurrentPeriod() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", GMT_TZ, US_LOCALE);
        Instant now = Instant.parse("2023-07-04T18:45:12Z");
        Instant expected = startOfDay(now, ZoneId.of("GMT"));
        Instant actual = rc.getEndOfNextNthPeriod(now, 0);
        assertEquals(expected, actual, "Zero periods should return start of current day");
    }

    @Test
    void dailyPeriod_negativePeriods() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", GMT_TZ, US_LOCALE);
        Instant now = Instant.parse("2023-07-04T18:45:12Z");
        // -2 periods => start of the day two days ago
        Instant expected = startOfDay(now, ZoneId.of("GMT")).minusSeconds(2L * 24 * 60 * 60);
        Instant actual = rc.getEndOfNextNthPeriod(now, -2);
        assertEquals(expected, actual, "Negative periods should move backwards by whole days");
    }

    @Test
    void weeklyPeriod_acrossDstTransition() {
        // Use CET which has DST changes; pattern "yyyy-ww" yields TOP_OF_WEEK
        RollingCalendar rc = new RollingCalendar("yyyy-ww", CET_TZ, US_LOCALE);
        // 2023‑03‑27 01:15:00Z corresponds to 2023‑03‑27 02:15 CET (DST)
        Instant now = Instant.parse("2023-03-27T01:15:00Z");
        // The week starts on Sunday. The next week start should be Sunday 2023‑04‑02 00:00 CET (UTC+2)
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 4, 2, 0, 0, 0, 0, ZoneId.of("CET"));
        Instant expected = expectedZdt.toInstant();
        Instant actual = rc.getEndOfNextNthPeriod(now, 1);
        assertEquals(expected, actual, "Weekly period across DST should land on correct Sunday midnight");
    }

    @Test
    void weeklyPeriod_zeroPeriodsReturnsStartOfCurrentWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww", CET_TZ, US_LOCALE);
        // Wednesday 2023‑04‑05
        Instant now = Instant.parse("2023-04-05T12:00:00Z");
        // Current week start = Sunday 2023‑04‑02 00:00 CET (UTC+2)
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 4, 2, 0, 0, 0, 0, ZoneId.of("CET"));
        Instant expected = expectedZdt.toInstant();
        Instant actual = rc.getEndOfNextNthPeriod(now, 0);
        assertEquals(expected, actual, "Zero weekly periods should return start of current week");
    }

    @Test
    void weeklyPeriod_negativePeriods() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww", CET_TZ, US_LOCALE);
        // Wednesday 2023‑04‑05
        Instant now = Instant.parse("2023-04-05T12:00:00Z");
        // One week back = Sunday 2023‑03‑26 00:00 CET (UTC+1)
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 3, 26, 0, 0, 0, 0, ZoneId.of("CET"));
        Instant expected = expectedZdt.toInstant();
        Instant actual = rc.getEndOfNextNthPeriod(now, -1);
        assertEquals(expected, actual, "Negative weekly periods should move back by whole weeks");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("dailyPeriodicity")
    void testDailyPeriodicity(String instantStr, int periods, String expectedStr, String description) {
        RollingCalendar rc = rc("yyyy-MM-dd");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("hourlyMultiplePeriods")
    void testHourlyMultiplePeriods(String instantStr, int periods, String expectedStr, String description) {
        RollingCalendar rc = rc("yyyy-MM-dd-HH");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("minuteBoundary")
    void testMinuteBoundary(String instantStr, int periods, String expectedStr, String description) {
        RollingCalendar rc = rc("yyyy-MM-dd-HH-mm");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("weekPeriodicity")
    void testWeekPeriodicity(String instantStr, int periods, String expectedStr, String description) {
        RollingCalendar rc = rc("yyyy-ww");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("monthEndOfMonth")
    void testMonthEndOfMonth(String instantStr, int periods, String expectedStr, String description) {
        RollingCalendar rc = rc("yyyy-MM");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("zeroPeriods")
    void testZeroPeriods(String instantStr, int periods, String expectedStr, String description) {
        RollingCalendar rc = rc("yyyy-MM-dd");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual, description);
    }

    @Test
    void testNegativePeriodsShouldThrow() {
        // daily pattern
        RollingCalendar rc = rc("yyyy-MM-dd");
        Instant instant = Instant.parse("2023-03-15T10:15:30Z");
        Executable call = () -> rc.getEndOfNextNthPeriod(instant, -1);
        assertThrows(IllegalArgumentException.class, call, "Negative period count – the method is expected to reject negative values with an IllegalArgumentException.");
    }

    @Test
    void testErroneousPeriodicityShouldThrowIllegalState() throws Exception {
        // Construct a calendar with a valid pattern first.
        RollingCalendar rc = rc("yyyy-MM-dd");
        // Force the internal state to ERRONEOUS.
        setPeriodicityType(rc, PeriodicityType.ERRONEOUS);
        Instant instant = Instant.parse("2023-03-15T10:15:30Z");
        Executable call = () -> rc.getEndOfNextNthPeriod(instant, 1);
        assertThrows(IllegalStateException.class, call, "When the RollingCalendar's periodicityType is ERRONEOUS the method cannot compute a boundary and must throw IllegalStateException.");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("largeNumberOfPeriods")
    void testLargeNumberOfPeriods(String instantStr, int periods, String expectedStr, String description) {
        RollingCalendar rc = rc("yyyy-MM-dd");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("epochDaily")
    void testEpochDaily(String instantStr, int periods, String expectedStr, String description) {
        RollingCalendar rc = rc("yyyy-MM-dd");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual, description);
    }

    @Test
    void testNullInstantShouldThrowNPE() {
        RollingCalendar rc = rc("yyyy-MM-dd");
        Executable call = () -> rc.getEndOfNextNthPeriod(null, 1);
        assertThrows(NullPointerException.class, call, "Passing a null Instant should cause a NullPointerException because the method dereferences the instant to compute the next period.");
    }

    @Test
    void testNegativePeriodsShouldNotThrow() {
        // daily pattern – negative periods are allowed and shift backwards
        RollingCalendar rc = rc("yyyy-MM-dd");
        Instant instant = Instant.parse("2023-03-15T10:15:30Z");
        // -1 period => start of previous day
        Instant expected = startOfDay(instant, ZoneId.of("GMT")).minusSeconds(24 * 60 * 60);
        Instant actual = rc.getEndOfNextNthPeriod(instant, -1);
        assertEquals(expected, actual, "Negative period count should move back by one day");
    }
}
