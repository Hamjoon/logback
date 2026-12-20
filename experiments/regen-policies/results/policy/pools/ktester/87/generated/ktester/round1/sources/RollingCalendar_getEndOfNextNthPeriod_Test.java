package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.time.YearMonth;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.ZoneOffset;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_getEndOfNextNthPeriod_Test {

    private static final long MILLIS_IN_ONE_SECOND = 1_000L;

    private static final long MILLIS_IN_ONE_MINUTE = 60 * MILLIS_IN_ONE_SECOND;

    private static final long MILLIS_IN_ONE_HOUR = 60 * MILLIS_IN_ONE_MINUTE;

    private static final long MILLIS_IN_ONE_DAY = 24 * MILLIS_IN_ONE_HOUR;

    private static final long MILLIS_IN_ONE_WEEK = 7 * MILLIS_IN_ONE_DAY;

    @BeforeAll
    static void setupBeforeAll() {
        // Make the tests deterministic – use UTC and a known locale
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    /**
     * Helper that checks that the distance between period 0 and period 1
     *  matches the expected number of milliseconds.
     */
    private void assertPeriodLength(String pattern, long expectedMillis) {
        RollingCalendar rc = new RollingCalendar(pattern, TimeZone.getTimeZone("UTC"), Locale.US);
        // Arbitrary instant – the length of the period must be constant for the pattern
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        // start of current period
        Instant start = rc.getEndOfNextNthPeriod(now, 0);
        // start of next period
        Instant next = rc.getEndOfNextNthPeriod(now, 1);
        long actual = next.toEpochMilli() - start.toEpochMilli();
        assertEquals(expectedMillis, actual, "Period length for pattern \"" + pattern + "\" does not match expectation");
    }

    /**
     * Creates a {@link RollingCalendar} for the supplied date pattern.
     */
    private RollingCalendar createCalendar(String pattern) {
        return new RollingCalendar(pattern, TimeZone.getTimeZone("UTC"), Locale.US);
    }

    /**
     * Sets the private {@code periodicityType} field via reflection.
     */
    private void setPeriodicityType(RollingCalendar rc, PeriodicityType type) throws Exception {
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, type);
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> minuteyCases() {
        return Stream.of(Arguments.of("2023-03-15T10:15:45.123Z", 1, "2023-03-15T10:16:00.000Z"), Arguments.of("2023-03-15T10:15:00.000Z", 0, "2023-03-15T10:15:00.000Z"), Arguments.of("2023-03-15T10:15:45.999Z", 5, "2023-03-15T10:20:00.000Z"));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> hourlyCases() {
        return Stream.of(Arguments.of("2023-03-15T10:15:45.123Z", 1, "2023-03-15T11:00:00.000Z"), Arguments.of("2023-03-15T10:00:00.000Z", 3, "2023-03-15T13:00:00.000Z"), // zero periods case
        Arguments.of("2023-03-15T10:00:00Z", 0, "2023-03-15T10:00:00Z"));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> dailyCases() {
        return Stream.of(Arguments.of("2023-03-15T23:45:00Z", 1, "2023-03-16T00:00:00Z"), Arguments.of("2023-03-01T00:00:00Z", 10, "2023-03-11T00:00:00Z"), // zero periods case
        Arguments.of("2023-03-15T00:00:00Z", 0, "2023-03-15T00:00:00Z"));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> weeklyCases() {
        return Stream.of(Arguments.of("2023-03-15T10:15:00Z", 1, "2023-03-20T00:00:00Z"), Arguments.of("2023-03-20T00:00:00Z", 2, "2023-04-03T00:00:00Z"), // zero periods case
        Arguments.of("2023-03-20T00:00:00Z", 0, "2023-03-20T00:00:00Z"));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> monthlyCases() {
        return Stream.of(Arguments.of("2023-01-31T12:00:00Z", 1, "2023-02-01T00:00:00Z"), Arguments.of("2023-02-15T08:30:00Z", 3, "2023-05-01T00:00:00Z"), // zero periods case
        Arguments.of("2023-04-01T00:00:00Z", 0, "2023-04-01T00:00:00Z"));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> yearlyCases() {
        return Stream.of(Arguments.of("2023-12-31T23:59:59Z", 1, "2024-01-01T00:00:00Z"), Arguments.of("2020-02-29T10:00:00Z", 4, "2024-01-01T00:00:00Z"), // zero periods case
        Arguments.of("2023-01-01T00:00:00Z", 0, "2023-01-01T00:00:00Z"));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> largePeriodCases() {
        return Stream.of(// MINUTELY: 120 periods (2 h) from a non‑aligned instant
        Arguments.of("yyyy-MM-dd_HH_mm", "2023-03-15T10:15:45.123Z", 120, "2023-03-15T12:15:00.000Z"), // HOURLY: 24 periods (1 day) from a non‑aligned instant
        Arguments.of("yyyy-MM-dd_HH", "2023-03-15T10:15:45.123Z", 24, "2023-03-16T10:00:00.000Z"), // DAILY: 365 periods from start of a non‑leap year
        Arguments.of("yyyy-MM-dd", "2023-01-01T00:00:00Z", 365, "2024-01-01T00:00:00Z"), // WEEKLY: 52 periods (exactly one year) from a Monday
        Arguments.of("yyyy-ww", "2023-01-02T00:00:00Z", 52, "2024-01-01T00:00:00Z"), // MONTHLY: 12 periods from mid‑January
        Arguments.of("yyyy-MM", "2023-01-15T12:34:56Z", 12, "2024-01-01T00:00:00Z"), // YEARLY: 5 periods from mid‑year 2020
        Arguments.of("yyyy", "2020-06-15T10:00:00Z", 5, "2025-01-01T00:00:00Z"));
    }

    @Test
    void getEndOfNextNthPeriod_Daily() {
        assertPeriodLength("yyyy-MM-dd", MILLIS_IN_ONE_DAY);
    }

    @Test
    void getEndOfNextNthPeriod_Hourly() {
        assertPeriodLength("yyyy-MM-dd_HH", MILLIS_IN_ONE_HOUR);
    }

    @Test
    void getEndOfNextNthPeriod_Minute() {
        assertPeriodLength("yyyy-MM-dd_HH_mm", MILLIS_IN_ONE_MINUTE);
    }

    @Test
    void getEndOfNextNthPeriod_Second() {
        assertPeriodLength("yyyy-MM-dd_HH_mm_ss", MILLIS_IN_ONE_SECOND);
    }

    @Test
    void getEndOfNextNthPeriod_Weekly() {
        assertPeriodLength("yyyy-ww", MILLIS_IN_ONE_WEEK);
    }

    @Test
    void getEndOfNextNthPeriod_Monthly() {
        // For a monthly pattern the length depends on the month of the supplied instant.
        // Use March 2023 (31 days) as the reference month.
        RollingCalendar rc = new RollingCalendar("yyyy-MM", TimeZone.getTimeZone("UTC"), Locale.US);
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant start = rc.getEndOfNextNthPeriod(now, 0);
        Instant next = rc.getEndOfNextNthPeriod(now, 1);
        long actual = next.toEpochMilli() - start.toEpochMilli();
        YearMonth ym = YearMonth.of(2023, 3);
        long expected = ym.lengthOfMonth() * MILLIS_IN_ONE_DAY;
        assertEquals(expected, actual, "Period length for monthly pattern does not match the number of days in the month");
    }

    @Test
    void getEndOfNextNthPeriod_NegativePeriods() {
        // A negative period count should move backwards.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        // start of today (2023‑03‑15T00:00Z)
        Instant start = rc.getEndOfNextNthPeriod(now, 0);
        // start of yesterday (2023‑03‑14T00:00Z)
        Instant prev = rc.getEndOfNextNthPeriod(now, -1);
        long diff = start.toEpochMilli() - prev.toEpochMilli();
        assertEquals(MILLIS_IN_ONE_DAY, diff, "Negative period count should move one period backwards");
    }

    // --------------------------------------------------------------------- //
    @Test
    void getEndOfNextNthPeriod_ERRONEOUS_periodicity() throws Exception {
        // any pattern
        RollingCalendar rc = createCalendar("yyyy-MM-dd");
        // Force the periodicity type to ERRONEOUS
        setPeriodicityType(rc, PeriodicityType.ERRONEOUS);
        Instant instant = Instant.parse("2023-03-15T10:15:30Z");
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> rc.getEndOfNextNthPeriod(instant, 1));
        assertTrue(ise.getMessage().contains("ERRONEOUS"), "Exception message should mention ERRONEOUS periodicity");
    }

    @ParameterizedTest
    @MethodSource("minuteyCases")
    void getEndOfNextNthPeriod_MINUTELY(String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = createCalendar("yyyy-MM-dd_HH_mm");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("hourlyCases")
    void getEndOfNextNthPeriod_HOURLY(String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = createCalendar("yyyy-MM-dd_HH");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("dailyCases")
    void getEndOfNextNthPeriod_DAILY(String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = createCalendar("yyyy-MM-dd");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("weeklyCases")
    void getEndOfNextNthPeriod_WEEKLY(String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = createCalendar("yyyy-ww");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("monthlyCases")
    void getEndOfNextNthPeriod_MONTHLY(String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = createCalendar("yyyy-MM");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("yearlyCases")
    void getEndOfNextNthPeriod_YEARLY(String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = createCalendar("yyyy");
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual);
    }

    // --------------------------------------------------------------------- //
    @Test
    void getEndOfNextNthPeriod_nullInstant_throwsNPE() {
        RollingCalendar rc = createCalendar("yyyy-MM-dd");
        assertThrows(NullPointerException.class, () -> rc.getEndOfNextNthPeriod(null, 1));
    }

    @Test
    void getEndOfNextNthPeriod_negativePeriods_throwsIAE() {
        RollingCalendar rc = createCalendar("yyyy-MM-dd");
        Instant instant = Instant.parse("2023-03-15T10:15:00Z");
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> rc.getEndOfNextNthPeriod(instant, -1));
        assertTrue(iae.getMessage().contains("periods"));
    }

    @ParameterizedTest
    @MethodSource("largePeriodCases")
    void getEndOfNextNthPeriod_largeCounts(String pattern, String instantStr, int periods, String expectedStr) {
        RollingCalendar rc = createCalendar(pattern);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        Instant actual = rc.getEndOfNextNthPeriod(instant, periods);
        assertEquals(expected, actual);
    }

    // --------------------------------------------------------------------- //
    @Test
    void getEndOfNextNthPeriod_nullPeriodicityType_throwsNPE() throws Exception {
        RollingCalendar rc = createCalendar("yyyy-MM-dd");
        // Force the internal periodicityType to null
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, null);
        Instant instant = Instant.parse("2023-03-15T10:15:30Z");
        assertThrows(NullPointerException.class, () -> rc.getEndOfNextNthPeriod(instant, 1));
    }
}
