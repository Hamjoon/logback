package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_getNextTriggeringDate_Test {

    // -------------------------------------------------------------------------
    private Locale originalLocale;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original default locale and enforce a known one.
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original default locale after each test.
        Locale.setDefault(originalLocale);
    }

    // -------------------------------------------------------------------------
    private static Instant expectedNextTrigger(Instant now, PeriodicityType type, TimeZone tz) {
        ZoneId zoneId = tz.toZoneId();
        ZonedDateTime zdt = ZonedDateTime.ofInstant(now, zoneId);
        switch(type) {
            case TOP_OF_SECOND:
                zdt = zdt.truncatedTo(ChronoUnit.SECONDS).plusSeconds(1);
                break;
            case TOP_OF_MINUTE:
                zdt = zdt.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1);
                break;
            case TOP_OF_HOUR:
                zdt = zdt.truncatedTo(ChronoUnit.HOURS).plusHours(1);
                break;
            case TOP_OF_DAY:
                zdt = zdt.truncatedTo(ChronoUnit.DAYS).plusDays(1);
                break;
            case TOP_OF_WEEK:
                // Align to the start of the next week (Monday, 00:00)
                zdt = zdt.truncatedTo(ChronoUnit.DAYS).with(java.time.DayOfWeek.MONDAY).plusWeeks(1);
                break;
            case TOP_OF_MONTH:
                // Align to the first day of the next month, 00:00
                zdt = zdt.truncatedTo(ChronoUnit.DAYS).withDayOfMonth(1).plusMonths(1);
                break;
            default:
                throw new IllegalArgumentException("Unsupported periodicity: " + type);
        }
        return zdt.toInstant();
    }

    /**
     * Creates a {@link RollingCalendar} configured with the given date pattern,
     * UTC time‑zone and the default US locale.
     *
     * @param pattern the date pattern that determines the {@link PeriodicityType}
     * @return a ready‑to‑use RollingCalendar instance
     */
    private static RollingCalendar rc(String pattern) {
        return new RollingCalendar(pattern, TimeZone.getTimeZone("UTC"), Locale.US);
    }

    /**
     * Parses an ISO‑8601 instant string, e.g. {@code "2023-03-15T10:30:45Z"}.
     */
    private static Instant instant(String iso) {
        return Instant.parse(iso);
    }

    /**
     * Daily periodicity test data.
     */
    private static Stream<Arguments> dailyProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:30:45Z", "2023-03-16T00:00:00Z"));
    }

    /**
     * Hourly periodicity test data.
     */
    private static Stream<Arguments> hourlyProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:30:45Z", "2023-03-15T11:00:00Z"), Arguments.of("2023-03-15T23:59:59Z", "2023-03-16T00:00:00Z"));
    }

    /**
     * Minutely periodicity test data.
     */
    private static Stream<Arguments> minutelyProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:30:45Z", "2023-03-15T10:31:00Z"), Arguments.of("2023-03-15T10:59:59Z", "2023-03-15T11:00:00Z"));
    }

    /**
     * Weekly periodicity test data.
     */
    private static Stream<Arguments> weeklyProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:30:45Z", "2023-03-20T00:00:00Z"), Arguments.of("2023-12-31T23:59:59Z", "2024-01-01T00:00:00Z"));
    }

    /**
     * Monthly periodicity test data.
     */
    private static Stream<Arguments> monthlyProvider() {
        return Stream.of(Arguments.of("2023-01-15T10:30:45Z", "2023-02-01T00:00:00Z"), Arguments.of("2020-01-31T23:59:59Z", "2020-02-01T00:00:00Z"), Arguments.of("2020-02-29T12:00:00Z", "2020-03-01T00:00:00Z"));
    }

    /**
     * Yearly periodicity test data.
     */
    private static Stream<Arguments> yearlyProvider() {
        return Stream.of(Arguments.of("2023-06-15T10:30:45Z", "2024-01-01T00:00:00Z"), Arguments.of("1999-12-31T23:59:59Z", "2000-01-01T00:00:00Z"));
    }

    /**
     * Exact‑boundary test data (instant exactly on period start).
     */
    private static Stream<Arguments> boundaryProvider() {
        return Stream.of(// DAILY – start of day
        Arguments.of("yyyy-MM-dd", "2023-03-15T00:00:00Z", "2023-03-16T00:00:00Z"), // HOURLY – start of hour
        Arguments.of("yyyy-MM-dd_HH", "2023-03-15T10:00:00Z", "2023-03-15T11:00:00Z"));
    }

    @Test
    void getNextTriggeringDate_dailyPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant expected = expectedNextTrigger(now, rc.getPeriodicityType(), rc.getTimeZone());
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next triggering instant for daily pattern is wrong");
    }

    @Test
    void getNextTriggeringDate_hourlyPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getTimeZone("UTC"), Locale.US);
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant expected = expectedNextTrigger(now, rc.getPeriodicityType(), rc.getTimeZone());
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next triggering instant for hourly pattern is wrong");
    }

    @Test
    void getNextTriggeringDate_minutePattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm", TimeZone.getTimeZone("UTC"), Locale.US);
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant expected = expectedNextTrigger(now, rc.getPeriodicityType(), rc.getTimeZone());
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next triggering instant for minute pattern is wrong");
    }

    @Test
    void getNextTriggeringDate_secondPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("UTC"), Locale.US);
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant expected = expectedNextTrigger(now, rc.getPeriodicityType(), rc.getTimeZone());
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next triggering instant for second pattern is wrong");
    }

    @Test
    void getNextTriggeringDate_weeklyPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww", TimeZone.getTimeZone("UTC"), Locale.US);
        // 2023‑03‑15 is a Wednesday; the next week starts on Monday 2023‑03‑20
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant expected = expectedNextTrigger(now, rc.getPeriodicityType(), rc.getTimeZone());
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next triggering instant for weekly pattern is wrong");
    }

    @Test
    void getNextTriggeringDate_monthlyPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM", TimeZone.getTimeZone("UTC"), Locale.US);
        // 2023‑03‑15 → next month start is 2023‑04‑01T00:00:00Z
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant expected = expectedNextTrigger(now, rc.getPeriodicityType(), rc.getTimeZone());
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next triggering instant for monthly pattern is wrong");
    }

    @ParameterizedTest(name = "[{index}] instant={0} → expected={1}")
    @MethodSource("dailyProvider")
    @DisplayName("Daily periodicity – next day start at midnight GMT")
    void dailyPeriodicity(String nowIso, String expectedIso) {
        // DAILY
        RollingCalendar rc = rc("yyyy-MM-dd");
        Instant now = instant(nowIso);
        Instant expected = instant(expectedIso);
        assertEquals(expected, rc.getNextTriggeringDate(now), "Daily periodicity should return the start of the next GMT day");
    }

    @ParameterizedTest(name = "[{index}] instant={0} → expected={1}")
    @MethodSource("hourlyProvider")
    @DisplayName("Hourly periodicity – next hour start at top of hour GMT")
    void hourlyPeriodicity(String nowIso, String expectedIso) {
        // HOURLY
        RollingCalendar rc = rc("yyyy-MM-dd_HH");
        Instant now = instant(nowIso);
        Instant expected = instant(expectedIso);
        assertEquals(expected, rc.getNextTriggeringDate(now), "Hourly periodicity should return the start of the next GMT hour");
    }

    @ParameterizedTest(name = "[{index}] instant={0} → expected={1}")
    @MethodSource("minutelyProvider")
    @DisplayName("Minutely periodicity – next minute start at zero seconds GMT")
    void minutelyPeriodicity(String nowIso, String expectedIso) {
        // MINUTELY
        RollingCalendar rc = rc("yyyy-MM-dd_HH_mm");
        Instant now = instant(nowIso);
        Instant expected = instant(expectedIso);
        assertEquals(expected, rc.getNextTriggeringDate(now), "Minutely periodicity should round up to the start of the next minute");
    }

    @ParameterizedTest(name = "[{index}] instant={0} → expected={1}")
    @MethodSource("weeklyProvider")
    @DisplayName("Weekly periodicity – next week start Monday 00:00 GMT")
    void weeklyPeriodicity(String nowIso, String expectedIso) {
        // WEEKLY (week number)
        RollingCalendar rc = rc("yyyy-ww");
        Instant now = instant(nowIso);
        Instant expected = instant(expectedIso);
        assertEquals(expected, rc.getNextTriggeringDate(now), "Weekly periodicity should return the start of the next week (Monday 00:00 GMT)");
    }

    @ParameterizedTest(name = "[{index}] instant={0} → expected={1}")
    @MethodSource("monthlyProvider")
    @DisplayName("Monthly periodicity – next month start at day 1 00:00 GMT")
    void monthlyPeriodicity(String nowIso, String expectedIso) {
        // MONTHLY
        RollingCalendar rc = rc("yyyy-MM");
        Instant now = instant(nowIso);
        Instant expected = instant(expectedIso);
        assertEquals(expected, rc.getNextTriggeringDate(now), "Monthly periodicity should return the first instant of the following month");
    }

    @ParameterizedTest(name = "[{index}] instant={0} → expected={1}")
    @MethodSource("yearlyProvider")
    @DisplayName("Yearly periodicity – next year start at Jan 1 00:00 GMT")
    void yearlyPeriodicity(String nowIso, String expectedIso) {
        // YEARLY
        RollingCalendar rc = rc("yyyy");
        Instant now = instant(nowIso);
        Instant expected = instant(expectedIso);
        assertEquals(expected, rc.getNextTriggeringDate(now), "Yearly periodicity should return the start of the next calendar year");
    }

    @ParameterizedTest(name = "[{index}] pattern={0} instant={1} → expected={2}")
    @MethodSource("boundaryProvider")
    @DisplayName("Boundary at exact period start – should advance to next period")
    void exactBoundary(String pattern, String nowIso, String expectedIso) {
        RollingCalendar rc = rc(pattern);
        Instant now = instant(nowIso);
        Instant expected = instant(expectedIso);
        assertEquals(expected, rc.getNextTriggeringDate(now), "When the instant is exactly on a period boundary the method must advance to the next period");
    }

    @Test
    @DisplayName("Erroneous periodicity type – should raise IllegalStateException")
    void erroneousPeriodicity() {
        // An obviously invalid pattern that cannot be mapped to a known PeriodicityType
        RollingCalendar rc = rc("???invalid???");
        Instant now = instant("2023-03-15T10:30:45Z");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now), "When periodicityType is ERRONEOUS an IllegalStateException must be thrown");
        assertTrue(ex.getMessage().contains("ERRONEOUS"), "Exception message should mention the erroneous state");
    }

    @Test
    @DisplayName("Null instant argument – should raise NullPointerException")
    void nullInstant() {
        // any valid pattern
        RollingCalendar rc = rc("yyyy-MM-dd");
        assertThrows(NullPointerException.class, () -> rc.getNextTriggeringDate(null), "Passing null to getNextTriggeringDate must result in NullPointerException");
    }
}
