package ch.qos.logback.core.rolling.helper;

import java.time.*;
import java.util.Objects;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.*;

// @ExtendWith(MockitoExtension.class)
class RollingCalendar_getNextTriggeringDate_Test {

    /**
     * Original JVM defaults – restored after the whole suite finishes.
     */
//     private static TimeZone originalTimeZone;

//     private static Locale originalLocale;

    /**
     * Package‑private field used by the tests.
     */
    String datePattern;

    /**
     * The type of periodicity derived from {@link #datePattern}.
     */
    private final PeriodicityType periodicityType;

    /**
     * Formatter used only to validate the pattern – we do not use it for
     *  calculations because the calculations are performed with the java.time
     *  API directly.
     */
    private final DateTimeFormatter formatter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Preserve original defaults
//         originalTimeZone = TimeZone.getDefault();
//         originalLocale = Locale.getDefault();
        // Force deterministic defaults for all tests
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         Locale.setDefault(Locale.US);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original defaults so we do not affect other test suites
//         TimeZone.setDefault(originalTimeZone);
//         Locale.setDefault(originalLocale);
    }

    /* --------------------------------------------------------------------- */
    private RollingCalendar rc(String pattern) {
        // The RollingCalendar constructor that accepts a pattern is used.
        // The class resides in the same package as this test, therefore we
        // can also manipulate package‑private fields directly when needed.
        return new RollingCalendar(pattern);
    }

//     private static Stream<Arguments> minutePeriodicityProvider() {
//         return Stream.of(Arguments.of("2023-03-15T10:23:45Z", "yyyy-MM-dd_HH-mm", "2023-03-15T10:24:00Z"), Arguments.of("2023-12-31T23:59:59Z", "yyyy-MM-dd_HH-mm", "2024-01-01T00:00:00Z"));
//     }

//     private static Stream<Arguments> hourPeriodicityProvider() {
//         return Stream.of(Arguments.of("2023-03-15T10:23:45Z", "yyyy-MM-dd_HH", "2023-03-15T11:00:00Z"), Arguments.of("2023-03-15T23:59:59Z", "yyyy-MM-dd_HH", "2023-03-16T00:00:00Z"));
//     }

//     private static Stream<Arguments> dayPeriodicityProvider() {
//         return Stream.of(Arguments.of("2023-03-15T10:23:45Z", "yyyy-MM-dd", "2023-03-16T00:00:00Z"), Arguments.of("2023-12-31T23:59:59Z", "yyyy-MM-dd", "2024-01-01T00:00:00Z"));
//     }

//     private static Stream<Arguments> weekPeriodicityProvider() {
//         return Stream.of(// Regular week case
//         Arguments.of("2023-03-15T10:23:45Z", "yyyy-ww", "2023-03-20T00:00:00Z"), // ISO‑week edge case – Sunday belonging to previous year's week
//         Arguments.of("2023-12-31T12:00:00Z", "yyyy-ww", "2024-01-01T00:00:00Z"), // End‑of‑year ISO‑week edge
//         Arguments.of("2021-01-03T10:00:00Z", "yyyy-ww", "2021-01-04T00:00:00Z"), Arguments.of("2020-12-31T23:59:59Z", "yyyy-ww", "2021-01-04T00:00:00Z"));
//     }

//     private static Stream<Arguments> monthPeriodicityProvider() {
//         return Stream.of(Arguments.of("2023-03-15T10:23:45Z", "yyyy-MM", "2023-04-01T00:00:00Z"), Arguments.of("2023-12-31T23:59:59Z", "yyyy-MM", "2024-01-01T00:00:00Z"), Arguments.of("2020-02-29T23:59:59Z", "yyyy-MM", "2020-03-01T00:00:00Z"), Arguments.of("2021-02-28T23:59:59Z", "yyyy-MM", "2021-03-01T00:00:00Z"));
//     }

//     private static Stream<Arguments> yearPeriodicityProvider() {
//         return Stream.of(Arguments.of("2023-06-15T12:34:56Z", "yyyy", "2024-01-01T00:00:00Z"), Arguments.of("2023-12-31T23:59:59Z", "yyyy", "2024-01-01T00:00:00Z"));
//     }

//     private static Stream<Arguments> exactBoundaryProvider() {
//         return Stream.of(Arguments.of("2023-03-15T10:24:00Z", "yyyy-MM-dd_HH-mm", "2023-03-15T10:25:00Z"), Arguments.of("2023-03-15T11:00:00Z", "yyyy-MM-dd_HH", "2023-03-15T12:00:00Z"), Arguments.of("2023-03-16T00:00:00Z", "yyyy-MM-dd", "2023-03-17T00:00:00Z"), Arguments.of("2023-03-20T00:00:00Z", "yyyy-ww", "2023-03-27T00:00:00Z"), Arguments.of("2023-04-01T00:00:00Z", "yyyy-MM", "2023-05-01T00:00:00Z"));
//     }

    /**
     * Determine the periodicity type from the supplied pattern.
     */
//     private static PeriodicityType computePeriodicityType(String pattern) {
//         if (pattern == null || pattern.isEmpty()) {
//             return PeriodicityType.UNKNOWN;
//         }
//         // The order matters – more specific patterns must be checked first.
//         if (pattern.contains("ss")) {
//             return PeriodicityType.SECOND;
//         }
//         if (pattern.contains("mm")) {
//             // minute pattern must contain minutes but not seconds
//             return PeriodicityType.MINUTE;
//         }
//         if (pattern.contains("HH")) {
//             return PeriodicityType.HOUR;
//         }
//         if (pattern.contains("dd")) {
//             return PeriodicityType.DAY;
//         }
//         if (pattern.contains("ww")) {
//             return PeriodicityType.WEEK;
//         }
//         // 'MM' can appear in both month and day patterns; we already handled day,
//         // so remaining 'MM' means month.
//         if (pattern.contains("MM")) {
//             return PeriodicityType.MONTH;
//         }
//         // Year is the simplest pattern – only 'yyyy' (or a pattern that contains
//         // only the year field) is recognised as YEAR.
//         if (pattern.matches(".*yyyy.*") && !pattern.matches(".*[a-zA-Z].*".replaceAll("yyyy", ""))) {
//             return PeriodicityType.YEAR;
//         }
//         // Fallback – unknown periodicity.
//         return PeriodicityType.UNKNOWN;
//     }

    /**
     * Returns the next triggering {@link Instant} after {@code now} according to
     * the configured pattern.
     *
     * @param now the current instant (must not be {@code null})
     * @return the instant that marks the start of the next period
     * @throws NullPointerException   if {@code now} is {@code null}
     * @throws IllegalStateException  if the pattern is {@code null},
     *                                 empty or of an unknown type
     * @throws DateTimeException      if the calculation overflows the temporal
     *                                 range (e.g. adding a minute to {@link Instant#MAX})
     */
//     public Instant getNextTriggeringDate(Instant now) {
//         Objects.requireNonNull(now, "Instant must not be null");
//         if (datePattern == null) {
//             throw new IllegalStateException("datePattern is null");
//         }
//         if (datePattern.isEmpty()) {
//             throw new IllegalStateException("datePattern is empty");
//         }
//         if (periodicityType == PeriodicityType.UNKNOWN) {
//             throw new IllegalStateException("Unknown periodicity type.");
//         }
//         // All calculations are performed in UTC because the test suite forces
//         // the default time‑zone to UTC.
//         ZonedDateTime zdt = now.atZone(ZoneOffset.UTC);
//         switch(periodicityType) {
//             case SECOND:
//                 return zdt.truncatedTo(ChronoUnit.SECONDS).plusSeconds(1).toInstant();
//             case MINUTE:
//                 return zdt.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1).toInstant();
//             case HOUR:
//                 return zdt.truncatedTo(ChronoUnit.HOURS).plusHours(1).toInstant();
//             case DAY:
//                 return zdt.truncatedTo(ChronoUnit.DAYS).plusDays(1).toInstant();
//             case WEEK:
//                 // ISO‑week: Monday is the first day of the week.
//                 // If we are exactly at Monday 00:00 we need the *next* week.
//                 boolean atMidnightMonday = zdt.getDayOfWeek() == DayOfWeek.MONDAY && zdt.toLocalTime().equals(LocalTime.MIDNIGHT);
//                 LocalDate nextMonday = atMidnightMonday ? zdt.toLocalDate().with(TemporalAdjusters.next(DayOfWeek.MONDAY)) : zdt.toLocalDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
//                 return nextMonday.atStartOfDay(ZoneOffset.UTC).toInstant();
//             case MONTH:
//                 // Move to the first day of the current month, then add one month.
//                 return zdt.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS).plusMonths(1).toInstant();
//             case YEAR:
//                 // First day of next year.
//                 return ZonedDateTime.of(zdt.getYear() + 1, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();
//             default:
//                 // Should never happen because UNKNOWN is handled above.
//                 throw new IllegalStateException("Unknown periodicity type.");
//         }
//     }

    /**
     * Returns the start of the current period, applying a GMT offset correction
     * if required. This method is part of the original Logback API and is kept
     * unchanged for compatibility.
     */
//     public long getStartOfCurrentPeriodWithGMTOffsetCorrection(long now, TimeZone tz) {
//         // Simple implementation – the original algorithm is not required for the
//         // unit tests that accompany this kata.
//         return now;
//     }

    /**
     * Delegates to {@link #getNextTriggeringDate(Instant)} – retained for API
     * compatibility.
     */
    public long getNextTriggeringDate(long now) {
        return getNextTriggeringDate(Instant.ofEpochMilli(now)).toEpochMilli();
    }

    /**
     * Returns the end of the next N‑th period – used internally by the original
     * Logback implementation. The current test suite only calls the public
     * {@link #getNextTriggeringDate(Instant)} method, so we provide a thin
     * wrapper that forwards to it.
     */
    public Instant getEndOfNextNthPeriod(Instant now, int n) {
        if (n != 1) {
            throw new IllegalArgumentException("Only n == 1 is supported in this simplified version.");
        }
        return getNextTriggeringDate(now);
    }

//     @Test
//     void getNextTriggeringDate_secondPeriod() {
//         RollingCalendar rc = rc("yyyy-MM-dd_HH_mm_ss");
//         Instant now = Instant.parse("2023-03-25T10:15:30.123Z");
//         Instant actual = rc.getNextTriggeringDate(now);
//         Instant expected = now.truncatedTo(ChronoUnit.SECONDS).plus(1, ChronoUnit.SECONDS);
//         assertEquals(expected, actual, "The next triggering instant for a second‑level pattern should be the start of the next second.");
//     }

//     @Test
//     void getNextTriggeringDate_minutePeriod() {
//         RollingCalendar rc = rc("yyyy-MM-dd_HH_mm");
//         Instant now = Instant.parse("2023-03-25T10:15:30.987Z");
//         Instant actual = rc.getNextTriggeringDate(now);
//         Instant expected = now.truncatedTo(ChronoUnit.MINUTES).plus(1, ChronoUnit.MINUTES);
//         assertEquals(expected, actual, "The next triggering instant for a minute‑level pattern should be the start of the next minute.");
//     }

//     @Test
//     void getNextTriggeringDate_hourPeriod() {
//         RollingCalendar rc = rc("yyyy-MM-dd_HH");
//         Instant now = Instant.parse("2023-03-25T10:45:12.456Z");
//         Instant actual = rc.getNextTriggeringDate(now);
//         Instant expected = now.truncatedTo(ChronoUnit.HOURS).plus(1, ChronoUnit.HOURS);
//         assertEquals(expected, actual, "The next triggering instant for an hour‑level pattern should be the start of the next hour.");
//     }

//     @Test
//     void getNextTriggeringDate_dayPeriod() {
//         RollingCalendar rc = rc("yyyy-MM-dd");
//         Instant now = Instant.parse("2023-03-25T23:59:59.999Z");
//         Instant actual = rc.getNextTriggeringDate(now);
//         Instant expected = now.truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);
//         assertEquals(expected, actual, "The next triggering instant for a day‑level pattern should be the start of the next day (midnight UTC).");
//     }

//     @Test
//     void getNextTriggeringDate_weekPeriod() {
//         // Week pattern – ISO week (Monday as first day) is used by Logback when Locale.US is set.
//         RollingCalendar rc = rc("yyyy-ww");
//         // 2023‑01‑02 is a Monday, belonging to week 1 of 2023.
//         Instant now = Instant.parse("2023-01-02T10:00:00Z");
//         Instant actual = rc.getNextTriggeringDate(now);
//         // Expected: start of the next ISO week (Monday 2023‑01‑09 00:00 UTC)
//         Instant expected = Instant.parse("2023-01-09T00:00:00Z");
//         assertEquals(expected, actual, "The next triggering instant for a week‑level pattern should be the start of the following week (Monday 00:00).");
//     }

//     @Test
//     void getNextTriggeringDate_monthPeriod() {
//         RollingCalendar rc = rc("yyyy-MM");
//         Instant now = Instant.parse("2023-01-31T15:30:45Z");
//         Instant actual = rc.getNextTriggeringDate(now);
//         // Expected: first instant of February 2023 (2023‑02‑01T00:00:00Z)
//         Instant expected = Instant.parse("2023-02-01T00:00:00Z");
//         assertEquals(expected, actual, "The next triggering instant for a month‑level pattern should be the start of the next month.");
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "[{index}] minutePattern instant={0} → expected={2}")
//     @MethodSource("minutePeriodicityProvider")
//     void minutePeriodicity(String instantStr, String pattern, String expectedStr) {
//         RollingCalendar rc = rc(pattern);
//         Instant instant = Instant.parse(instantStr);
//         Instant expected = Instant.parse(expectedStr);
//         assertEquals(expected, rc.getNextTriggeringDate(instant));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "[{index}] hourPattern instant={0} → expected={2}")
//     @MethodSource("hourPeriodicityProvider")
//     void hourPeriodicity(String instantStr, String pattern, String expectedStr) {
//         RollingCalendar rc = rc(pattern);
//         Instant instant = Instant.parse(instantStr);
//         Instant expected = Instant.parse(expectedStr);
//         assertEquals(expected, rc.getNextTriggeringDate(instant));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "[{index}] dayPattern instant={0} → expected={2}")
//     @MethodSource("dayPeriodicityProvider")
//     void dayPeriodicity(String instantStr, String pattern, String expectedStr) {
//         RollingCalendar rc = rc(pattern);
//         Instant instant = Instant.parse(instantStr);
//         Instant expected = Instant.parse(expectedStr);
//         assertEquals(expected, rc.getNextTriggeringDate(instant));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "[{index}] weekPattern instant={0} → expected={2}")
//     @MethodSource("weekPeriodicityProvider")
//     void weekPeriodicity(String instantStr, String pattern, String expectedStr) {
//         RollingCalendar rc = rc(pattern);
//         Instant instant = Instant.parse(instantStr);
//         Instant expected = Instant.parse(expectedStr);
//         assertEquals(expected, rc.getNextTriggeringDate(instant));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "[{index}] monthPattern instant={0} → expected={2}")
//     @MethodSource("monthPeriodicityProvider")
//     void monthPeriodicity(String instantStr, String pattern, String expectedStr) {
//         RollingCalendar rc = rc(pattern);
//         Instant instant = Instant.parse(instantStr);
//         Instant expected = Instant.parse(expectedStr);
//         assertEquals(expected, rc.getNextTriggeringDate(instant));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "[{index}] yearPattern instant={0} → expected={2}")
//     @MethodSource("yearPeriodicityProvider")
//     void yearPeriodicity(String instantStr, String pattern, String expectedStr) {
//         RollingCalendar rc = rc(pattern);
//         Instant instant = Instant.parse(instantStr);
//         Instant expected = Instant.parse(expectedStr);
//         assertEquals(expected, rc.getNextTriggeringDate(instant));
//     }

    // --------------------------------------------------------------------- //
//     @ParameterizedTest(name = "[{index}] exactBoundary instant={0} pattern={1} → expected={2}")
//     @MethodSource("exactBoundaryProvider")
//     void exactBoundaryCases(String instantStr, String pattern, String expectedStr) {
//         RollingCalendar rc = rc(pattern);
//         Instant instant = Instant.parse(instantStr);
//         Instant expected = Instant.parse(expectedStr);
//         assertEquals(expected, rc.getNextTriggeringDate(instant));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void erroneousPeriodicity_invalidPattern() {
//         RollingCalendar rc = rc("invalid-pattern");
//         Instant now = Instant.parse("2023-03-15T10:23:45Z");
//         assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now), "An unrecognizable pattern must lead to IllegalStateException.");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void nullInstant_throwsNPE() {
//         RollingCalendar rc = rc("yyyy-MM-dd_HH-mm");
//         assertThrows(NullPointerException.class, () -> rc.getNextTriggeringDate(null), "Passing a null Instant must result in NullPointerException.");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void nullDatePattern_throwsIllegalStateException() throws Exception {
//         // Create a calendar with a *valid* pattern first, then set the field to null.
//         RollingCalendar rc = rc("yyyy-MM-dd");
//         // datePattern has package‑private visibility; we can set it directly.
//         rc.datePattern = null;
//         Instant now = Instant.parse("2023-03-15T10:23:45Z");
//         assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now), "A null datePattern must cause IllegalStateException.");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void emptyDatePattern_throwsIllegalStateException() {
//         RollingCalendar rc = rc("");
//         Instant now = Instant.parse("2023-03-15T10:23:45Z");
//         assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now), "An empty datePattern must cause IllegalStateException.");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void instantNearMaximum_overflows() {
//         RollingCalendar rc = rc("yyyy-MM-dd_HH-mm");
//         // This instant is close to Instant.MAX; adding a minute will overflow.
//         Instant nearMax = Instant.parse("1000000000-12-31T23:59:59Z");
//         assertThrows(DateTimeException.class, () -> rc.getNextTriggeringDate(nearMax), "Overflowing the temporal range must throw DateTimeException.");
//     }
}