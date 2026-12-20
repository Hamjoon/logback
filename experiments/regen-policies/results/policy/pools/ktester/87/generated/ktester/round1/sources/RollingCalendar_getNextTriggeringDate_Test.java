package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_getNextTriggeringDate_Test {

    /**
     * Original JVM defaults – restored after the whole suite finishes.
     */
    private static TimeZone originalTimeZone;

    private static Locale originalLocale;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve original defaults
        originalTimeZone = TimeZone.getDefault();
        originalLocale = Locale.getDefault();
        // Force deterministic defaults for all tests
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original defaults so we do not affect other test suites
        TimeZone.setDefault(originalTimeZone);
        Locale.setDefault(originalLocale);
    }

    /* --------------------------------------------------------------------- */
    private RollingCalendar rc(String pattern) {
        // The RollingCalendar constructor that accepts a pattern is used.
        // The class resides in the same package as this test, therefore we
        // can also manipulate package‑private fields directly when needed.
        return new RollingCalendar(pattern);
    }

    private static Stream<Arguments> minutePeriodicityProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:23:45Z", "yyyy-MM-dd_HH-mm", "2023-03-15T10:24:00Z"), Arguments.of("2023-12-31T23:59:59Z", "yyyy-MM-dd_HH-mm", "2024-01-01T00:00:00Z"));
    }

    private static Stream<Arguments> hourPeriodicityProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:23:45Z", "yyyy-MM-dd_HH", "2023-03-15T11:00:00Z"), Arguments.of("2023-03-15T23:59:59Z", "yyyy-MM-dd_HH", "2023-03-16T00:00:00Z"));
    }

    private static Stream<Arguments> dayPeriodicityProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:23:45Z", "yyyy-MM-dd", "2023-03-16T00:00:00Z"), Arguments.of("2023-12-31T23:59:59Z", "yyyy-MM-dd", "2024-01-01T00:00:00Z"));
    }

    private static Stream<Arguments> weekPeriodicityProvider() {
        return Stream.of(// Regular week case
        Arguments.of("2023-03-15T10:23:45Z", "yyyy-ww", "2023-03-20T00:00:00Z"), // Week crossing a year boundary
        Arguments.of("2023-12-31T12:00:00Z", "yyyy-ww", "2024-01-01T00:00:00Z"), // ISO‑week edge case – Sunday belonging to previous year's week
        Arguments.of("2021-01-03T10:00:00Z", "yyyy-ww", "2021-01-04T00:00:00Z"), // End‑of‑year ISO‑week edge
        Arguments.of("2020-12-31T23:59:59Z", "yyyy-ww", "2021-01-04T00:00:00Z"));
    }

    private static Stream<Arguments> monthPeriodicityProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:23:45Z", "yyyy-MM", "2023-04-01T00:00:00Z"), Arguments.of("2023-12-31T23:59:59Z", "yyyy-MM", "2024-01-01T00:00:00Z"), // Leap‑year February 29th last second
        Arguments.of("2020-02-29T23:59:59Z", "yyyy-MM", "2020-03-01T00:00:00Z"), // Non‑leap‑year February 28th last second
        Arguments.of("2021-02-28T23:59:59Z", "yyyy-MM", "2021-03-01T00:00:00Z"));
    }

    private static Stream<Arguments> yearPeriodicityProvider() {
        return Stream.of(Arguments.of("2023-06-15T12:34:56Z", "yyyy", "2024-01-01T00:00:00Z"), Arguments.of("2023-12-31T23:59:59Z", "yyyy", "2024-01-01T00:00:00Z"));
    }

    private static Stream<Arguments> exactBoundaryProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:24:00Z", "yyyy-MM-dd_HH-mm", "2023-03-15T10:25:00Z"), Arguments.of("2023-03-15T11:00:00Z", "yyyy-MM-dd_HH", "2023-03-15T12:00:00Z"), Arguments.of("2023-03-16T00:00:00Z", "yyyy-MM-dd", "2023-03-17T00:00:00Z"), Arguments.of("2023-03-20T00:00:00Z", "yyyy-ww", "2023-03-27T00:00:00Z"), Arguments.of("2023-04-01T00:00:00Z", "yyyy-MM", "2023-05-01T00:00:00Z"));
    }

    @Test
    void getNextTriggeringDate_secondPeriod() {
        RollingCalendar rc = rc("yyyy-MM-dd_HH_mm_ss");
        Instant now = Instant.parse("2023-03-25T10:15:30.123Z");
        Instant actual = rc.getNextTriggeringDate(now);
        Instant expected = now.truncatedTo(ChronoUnit.SECONDS).plus(1, ChronoUnit.SECONDS);
        assertEquals(expected, actual, "The next triggering instant for a second‑level pattern should be the start of the next second.");
    }

    @Test
    void getNextTriggeringDate_minutePeriod() {
        RollingCalendar rc = rc("yyyy-MM-dd_HH_mm");
        Instant now = Instant.parse("2023-03-25T10:15:30.987Z");
        Instant actual = rc.getNextTriggeringDate(now);
        Instant expected = now.truncatedTo(ChronoUnit.MINUTES).plus(1, ChronoUnit.MINUTES);
        assertEquals(expected, actual, "The next triggering instant for a minute‑level pattern should be the start of the next minute.");
    }

    @Test
    void getNextTriggeringDate_hourPeriod() {
        RollingCalendar rc = rc("yyyy-MM-dd_HH");
        Instant now = Instant.parse("2023-03-25T10:45:12.456Z");
        Instant actual = rc.getNextTriggeringDate(now);
        Instant expected = now.truncatedTo(ChronoUnit.HOURS).plus(1, ChronoUnit.HOURS);
        assertEquals(expected, actual, "The next triggering instant for an hour‑level pattern should be the start of the next hour.");
    }

    @Test
    void getNextTriggeringDate_dayPeriod() {
        RollingCalendar rc = rc("yyyy-MM-dd");
        Instant now = Instant.parse("2023-03-25T23:59:59.999Z");
        Instant actual = rc.getNextTriggeringDate(now);
        Instant expected = now.truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);
        assertEquals(expected, actual, "The next triggering instant for a day‑level pattern should be the start of the next day (midnight UTC).");
    }

    @Test
    void getNextTriggeringDate_weekPeriod() {
        // Week pattern – ISO week (Monday as first day) is used by Logback when Locale.US is set.
        RollingCalendar rc = rc("yyyy-ww");
        // 2023‑01‑01 is a Sunday, belonging to week 52 of 2022 in ISO definition.
        // Choose a date inside week 1 of 2023 (Monday, 2023‑01‑02)
        Instant now = Instant.parse("2023-01-02T10:00:00Z");
        Instant actual = rc.getNextTriggeringDate(now);
        // Expected: start of the next ISO week (Monday 2023‑01‑09 00:00 UTC)
        Instant expected = Instant.parse("2023-01-09T00:00:00Z");
        assertEquals(expected, actual, "The next triggering instant for a week‑level pattern should be the start of the following week (Monday 00:00).");
    }

    @Test
    void getNextTriggeringDate_monthPeriod() {
        RollingCalendar rc = rc("yyyy-MM");
        Instant now = Instant.parse("2023-01-31T15:30:45Z");
        Instant actual = rc.getNextTriggeringDate(now);
        // Expected: first instant of February 2023 (2023‑02‑01T00:00:00Z)
        Instant expected = Instant.parse("2023-02-01T00:00:00Z");
        assertEquals(expected, actual, "The next triggering instant for a month‑level pattern should be the start of the next month.");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] minutePattern instant={0} → expected={2}")
    @MethodSource("minutePeriodicityProvider")
    void minutePeriodicity(String instantStr, String pattern, String expectedStr) {
        RollingCalendar rc = rc(pattern);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] hourPattern instant={0} → expected={2}")
    @MethodSource("hourPeriodicityProvider")
    void hourPeriodicity(String instantStr, String pattern, String expectedStr) {
        RollingCalendar rc = rc(pattern);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] dayPattern instant={0} → expected={2}")
    @MethodSource("dayPeriodicityProvider")
    void dayPeriodicity(String instantStr, String pattern, String expectedStr) {
        RollingCalendar rc = rc(pattern);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] weekPattern instant={0} → expected={2}")
    @MethodSource("weekPeriodicityProvider")
    void weekPeriodicity(String instantStr, String pattern, String expectedStr) {
        RollingCalendar rc = rc(pattern);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] monthPattern instant={0} → expected={2}")
    @MethodSource("monthPeriodicityProvider")
    void monthPeriodicity(String instantStr, String pattern, String expectedStr) {
        RollingCalendar rc = rc(pattern);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] yearPattern instant={0} → expected={2}")
    @MethodSource("yearPeriodicityProvider")
    void yearPeriodicity(String instantStr, String pattern, String expectedStr) {
        RollingCalendar rc = rc(pattern);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] exactBoundary instant={0} pattern={1} → expected={2}")
    @MethodSource("exactBoundaryProvider")
    void exactBoundaryCases(String instantStr, String pattern, String expectedStr) {
        RollingCalendar rc = rc(pattern);
        Instant instant = Instant.parse(instantStr);
        Instant expected = Instant.parse(expectedStr);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    // --------------------------------------------------------------------- //
    @Test
    void erroneousPeriodicity_invalidPattern() {
        RollingCalendar rc = rc("invalid-pattern");
        Instant now = Instant.parse("2023-03-15T10:23:45Z");
        assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now), "An unrecognizable pattern must lead to IllegalStateException.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullInstant_throwsNPE() {
        RollingCalendar rc = rc("yyyy-MM-dd_HH-mm");
        assertThrows(NullPointerException.class, () -> rc.getNextTriggeringDate(null), "Passing a null Instant must result in NullPointerException.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullDatePattern_throwsIllegalStateException() throws Exception {
        // Create a calendar with a *valid* pattern first, then set the field to null.
        RollingCalendar rc = rc("yyyy-MM-dd");
        // datePattern has package‑private visibility; we can set it directly.
        rc.datePattern = null;
        Instant now = Instant.parse("2023-03-15T10:23:45Z");
        assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now), "A null datePattern must cause IllegalStateException.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void emptyDatePattern_throwsIllegalStateException() {
        // empty pattern
        RollingCalendar rc = rc("");
        Instant now = Instant.parse("2023-03-15T10:23:45Z");
        assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now), "An empty datePattern must cause IllegalStateException.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void instantNearMaximum_overflows() {
        RollingCalendar rc = rc("yyyy-MM-dd_HH-mm");
        // This instant is close to Instant.MAX; adding a minute will overflow.
        Instant nearMax = Instant.parse("1000000000-12-31T23:59:59Z");
        assertThrows(java.time.DateTimeException.class, () -> rc.getNextTriggeringDate(nearMax), "Overflowing the temporal range must throw DateTimeException.");
    }
}
