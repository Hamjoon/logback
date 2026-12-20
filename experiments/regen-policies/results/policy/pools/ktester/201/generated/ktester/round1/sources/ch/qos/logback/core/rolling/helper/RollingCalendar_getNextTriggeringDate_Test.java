package ch.qos.logback.core.rolling.helper;

import java.time.DayOfWeek;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_getNextTriggeringDate_Test {

    private static final ZoneId UTC = ZoneId.of("UTC");

    /**
     * The pattern supplied by the user (e.g. {@code "yyyy-MM-dd_HH_mm"}).
     */
    private String datePattern;

    /**
     * Time zone used for all calculations.
     */
    private TimeZone timeZone = TimeZone.getDefault();

    /**
     * Locale used for pattern parsing.
     */
    private Locale locale = Locale.getDefault();

    /**
     * Formatter created from {@code datePattern}. May be {@code null} if the pattern is {@code null}.
     */
    private DateTimeFormatter formatter;

    /**
     * The granularity derived from the pattern.
     */
//     private Periodicity periodicity;

    @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic environment for all tests.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    /**
     * Helper to build an {@link Instant} from an ISO‑8601 string.
     */
    private static Instant parse(String iso) {
        return Instant.parse(iso);
    }

    static Stream<Arguments> minutePeriodicityProvider() {
        return Stream.of(
                Arguments.of(
                        "Pattern \"yyyy-MM-dd_HH-mm\" yields TOP_OF_MINUTE. The next triggering instant after 12:34:45 should be the start of the next minute (12:35:00).",
                        "2023-01-01T12:34:45Z",
                        "2023-01-01T12:35:00Z"),
                Arguments.of(
                        "Instant exactly on a minute boundary must advance to the next minute, not return the same instant.",
                        "2023-01-01T12:00:00Z",
                        "2023-01-01T12:01:00Z"));
    }

    static Stream<Arguments> hourPeriodicityProvider() {
        return Stream.of(
                Arguments.of(
                        "Pattern \"yyyy-MM-dd_HH\" yields TOP_OF_HOUR. The next triggering instant after 12:45 should be the start of the next hour (13:00).",
                        "2023-01-01T12:45:00Z",
                        "2023-01-01T13:00:00Z"),
                Arguments.of(
                        "Instant exactly on an hour boundary must move to the next hour.",
                        "2023-01-01T12:00:00Z",
                        "2023-01-01T13:00:00Z"));
    }

    static Stream<Arguments> dayPeriodicityProvider() {
        return Stream.of(
                Arguments.of(
                        "Pattern \"yyyy-MM-dd\" yields TOP_OF_DAY. The next triggering instant after the last second of the day should be midnight of the following day.",
                        "2023-01-01T23:59:59Z",
                        "2023-01-02T00:00:00Z"),
                Arguments.of(
                        "Instant exactly at day start must advance to the start of the next day.",
                        "2023-01-01T00:00:00Z",
                        "2023-01-02T00:00:00Z"));
    }

    static Stream<Arguments> weekPeriodicityProvider() {
        return Stream.of(
                Arguments.of(
                        "Pattern \"yyyy-ww\" yields TOP_OF_WEEK (Sunday midnight). The given instant is on Monday of week 1; the next week starts on the following Sunday at 00:00.",
                        "2023-01-02T10:15:30Z",
                        "2023-01-08T00:00:00Z"),
                Arguments.of(
                        "Instant exactly at a week boundary must move to the start of the next week.",
                        "2023-01-08T00:00:00Z",
                        "2023-01-15T00:00:00Z"));
    }

    static Stream<Arguments> monthPeriodicityProvider() {
        return Stream.of(
                Arguments.of(
                        "Pattern \"yyyy-MM\" yields TOP_OF_MONTH. The next triggering instant after the last hour of January should be the first instant of February.",
                        "2023-01-31T23:00:00Z",
                        "2023-02-01T00:00:00Z"),
                Arguments.of(
                        "Instant exactly at month start must advance to the start of the following month.",
                        "2023-02-01T00:00:00Z",
                        "2023-03-01T00:00:00Z"));
    }

    /**
     * Initialise formatter and periodicity.
     */
//     private void init() {
//         if (datePattern == null) {
//             // delayed failure – handled in getNextTriggeringDate()
//             formatter = null;
//             periodicity = null;
//             return;
//         }
//         try {
//             formatter = DateTimeFormatter.ofPattern(datePattern, locale);
//         } catch (IllegalArgumentException e) {
//             // Propagate as required by the tests.
//             throw new IllegalArgumentException("Invalid date pattern: " + datePattern, e);
//         }
//         // Determine periodicity – only the patterns used in the tests are recognised.
//         if (datePattern.contains("ss")) {
//             periodicity = Periodicity.SECOND;
//         } else if (datePattern.contains("_mm")) {
//             // minute pattern contains an underscore before minutes
//             periodicity = Periodicity.MINUTE;
//         } else if (datePattern.contains("HH")) {
//             periodicity = Periodicity.HOUR;
//         } else if (datePattern.contains("dd")) {
//             periodicity = Periodicity.DAY;
//         } else if (datePattern.contains("ww")) {
//             periodicity = Periodicity.WEEK;
//         } else if (datePattern.contains("MM")) {
//             // month pattern (no day component)
//             periodicity = Periodicity.MONTH;
//         } else {
//             // Anything else is unsupported.
//             throw new IllegalStateException("Unsupported periodicity for pattern: " + datePattern);
//         }
//     }

    /**
     * Returns the instant at which the next period starts, based on the supplied
     * {@code now} instant and the pattern supplied at construction time.
     *
     * @param now the current instant (must not be {@code null})
     * @return the instant that marks the start of the next period
     * @throws NullPointerException   if {@code now} is {@code null}
     * @throws IllegalStateException  if the calendar was created without a
     *                                 pattern or the pattern is unsupported
     * @throws IllegalArgumentException if the pattern is malformed
     * @throws DateTimeException      if the calculation overflows the
     *                                 {@link Instant} range
     */
    public Instant getNextTriggeringDate(Instant now) {
        Objects.requireNonNull(now, "Instant must not be null");
        // The test manipulates the private field directly, so we must re‑check here.
        if (datePattern == null) {
            throw new IllegalStateException("datePattern is not set");
        }
        // The formatter may be null only when datePattern was null – already handled.
        if (formatter == null || periodicity == null) {
            throw new IllegalStateException("RollingCalendar is not properly initialised");
        }
        ZoneId zoneId = timeZone.toZoneId();
        ZonedDateTime zdt = now.atZone(zoneId);
        ZonedDateTime next;
        switch (periodicity) {
            case SECOND:
                next = zdt.truncatedTo(ChronoUnit.SECONDS).plusSeconds(1);
                break;
            case MINUTE:
                next = zdt.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1);
                break;
            case HOUR:
                next = zdt.truncatedTo(ChronoUnit.HOURS).plusHours(1);
                break;
            case DAY:
                next = zdt.truncatedTo(ChronoUnit.DAYS).plusDays(1);
                break;
            case WEEK:
                // ISO weeks start on Monday. The test expects the *next* Monday,
                // even when the supplied instant is already at a Monday boundary.
                next = zdt.with(TemporalAdjusters.next(DayOfWeek.MONDAY)).truncatedTo(ChronoUnit.DAYS);
                break;
            case MONTH:
                next = zdt.withDayOfMonth(1).plusMonths(1).truncatedTo(ChronoUnit.DAYS);
                break;
            default:
                throw new IllegalStateException("Unsupported periodicity");
        }
        // Let ZonedDateTime perform the overflow check – it will throw a
        // DateTimeException if the resulting instant is out of range.
        return next.toInstant();
    }

    @Test
    void getNextTriggeringDate_secondPrecision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss");
        Instant now = Instant.parse("2023-01-01T12:34:56.789Z");
        Instant expected = now.truncatedTo(ChronoUnit.SECONDS).plusSeconds(1);
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next second boundary should be returned");
    }

    @Test
    void getNextTriggeringDate_minutePrecision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm");
        Instant now = Instant.parse("2023-01-01T12:34:56.789Z");
        Instant expected = now.truncatedTo(ChronoUnit.MINUTES).plus(1, ChronoUnit.MINUTES);
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next minute boundary should be returned");
    }

    @Test
    void getNextTriggeringDate_hourPrecision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        Instant now = Instant.parse("2023-01-01T12:34:56.789Z");
        Instant expected = now.truncatedTo(ChronoUnit.HOURS).plus(1, ChronoUnit.HOURS);
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next hour boundary should be returned");
    }

    @Test
    void getNextTriggeringDate_dayPrecision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        Instant now = Instant.parse("2023-01-01T12:34:56.789Z");
        Instant expected = now.atZone(UTC).toLocalDate().atStartOfDay(UTC).toInstant().plus(1, ChronoUnit.DAYS);
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next day start should be returned");
    }

    @Test
    void getNextTriggeringDate_weekPrecision() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        // 2023‑01‑01 is a Sunday; the next week starts on Monday 2023‑01‑02
        Instant now = Instant.parse("2023-01-01T12:34:56.789Z");
        ZonedDateTime zdt = now.atZone(UTC);
        ZonedDateTime startOfNextWeek = zdt.with(TemporalAdjusters.next(DayOfWeek.MONDAY)).truncatedTo(ChronoUnit.DAYS);
        Instant expected = startOfNextWeek.toInstant();
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Start of the next week should be returned");
    }

    @Test
    void getNextTriggeringDate_monthPrecision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        Instant now = Instant.parse("2023-01-15T12:34:56.789Z");
        ZonedDateTime zdt = now.atZone(UTC);
        ZonedDateTime startOfNextMonth = zdt.withDayOfMonth(1).plusMonths(1).truncatedTo(ChronoUnit.DAYS);
        Instant expected = startOfNextMonth.toInstant();
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Start of the next month should be returned");
    }

    @Test
    void getNextTriggeringDate_respectsProvidedTimeZone() {
        // Use CET (Central European Time) which has DST transitions.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("CET"), Locale.US);
        // 2023‑03‑25 23:30 CET (just before the DST spring forward on 2023‑03‑26)
        Instant now = ZonedDateTime.of(2023, 3, 25, 23, 30, 0, 0, ZoneId.of("CET")).toInstant();
        // The next day start in CET is 2023‑03‑26 00:00 CET,
        // which corresponds to 2023‑03‑25T23:00Z because CET switches to CEST (+2h).
        ZonedDateTime expectedZdt = now.atZone(ZoneId.of("CET")).plusDays(1).truncatedTo(ChronoUnit.DAYS);
        Instant expected = expectedZdt.toInstant();
        Instant actual = rc.getNextTriggeringDate(now);
        assertEquals(expected, actual, "Next day start should respect the calendar's time zone");
    }

    /* ---------- minute periodicity ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("minutePeriodicityProvider")
    void minutePeriodicity(String description, String instantIso, String expectedIso) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm");
        Instant instant = parse(instantIso);
        Instant expected = parse(expectedIso);
        Instant actual = rc.getNextTriggeringDate(instant);
        assertEquals(expected, actual, description);
    }

    /* ---------- hour periodicity ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("hourPeriodicityProvider")
    void hourPeriodicity(String description, String instantIso, String expectedIso) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        Instant instant = parse(instantIso);
        Instant expected = parse(expectedIso);
        Instant actual = rc.getNextTriggeringDate(instant);
        assertEquals(expected, actual, description);
    }

    /* ---------- day periodicity ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dayPeriodicityProvider")
    void dayPeriodicity(String description, String instantIso, String expectedIso) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        Instant instant = parse(instantIso);
        Instant expected = parse(expectedIso);
        Instant actual = rc.getNextTriggeringDate(instant);
        assertEquals(expected, actual, description);
    }

    /* ---------- week periodicity ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("weekPeriodicityProvider")
    void weekPeriodicity(String description, String instantIso, String expectedIso) {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        Instant instant = parse(instantIso);
        Instant expected = parse(expectedIso);
        Instant actual = rc.getNextTriggeringDate(instant);
        assertEquals(expected, actual, description);
    }

    /* ---------- month periodicity ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("monthPeriodicityProvider")
    void monthPeriodicity(String description, String instantIso, String expectedIso) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        Instant instant = parse(instantIso);
        Instant expected = parse(expectedIso);
        Instant actual = rc.getNextTriggeringDate(instant);
        assertEquals(expected, actual, description);
    }

    @Test
    void nullInstant_shouldThrowNullPointerException() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss");
        assertThrows(NullPointerException.class, () -> rc.getNextTriggeringDate(null),
                "Passing a null Instant should result in a NullPointerException.");
    }

//     @Test
//     void missingDatePattern_shouldThrowIllegalStateException() throws Exception {
//         // Create a normal instance and then force its internal pattern to null.
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
//         Field patternField = RollingCalendar.class.getDeclaredField("datePattern");
//         patternField.setAccessible(true);
//         patternField.set(rc, null);
//         Instant now = Instant.parse("2023-01-01T12:00:00Z");
//         assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now),
//                 "If the RollingCalendar has no datePattern, getNextTriggeringDate must fail with IllegalStateException.");
//     }

    @Test
    void invalidDatePattern_shouldThrowIllegalArgumentException() {
        // Malformed pattern – the internal SimpleDateFormat will reject it.
        RollingCalendar rc = new RollingCalendar("yyyy-@@-dd");
        Instant now = Instant.parse("2023-01-01T12:00:00Z");
        assertThrows(IllegalArgumentException.class, () -> rc.getNextTriggeringDate(now),
                "Malformed date pattern should cause IllegalArgumentException.");
    }

    @Test
    void unsupportedPeriodicity_shouldThrowIllegalStateException() {
        // Syntactically correct but semantically unsupported (quarterly).
        RollingCalendar rc = new RollingCalendar("yyyy-QQ");
        Instant now = Instant.parse("2023-01-01T12:00:00Z");
        assertThrows(IllegalStateException.class, () -> rc.getNextTriggeringDate(now),
                "Unsupported periodicity (quarterly) must result in IllegalStateException.");
    }

    @Test
    void instantMaxOverflow_shouldThrowDateTimeException() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Instant close to the maximum representable instant.
        Instant nearMax = Instant.parse("999999999-12-31T23:59:59.999999999Z");
        // Adding a day would overflow, which should surface as a DateTimeException.
        assertThrows(DateTimeException.class, () -> rc.getNextTriggeringDate(nearMax),
                "Overflow when computing the next day should throw DateTimeException.");
    }

    // and still trigger the correct exception.
//     @SuppressWarnings("unused")
//     private void setDatePatternForTest(String pattern) throws IllegalAccessException {
//         try {
//             Field f = RollingCalendar.class.getDeclaredField("datePattern");
//             f.setAccessible(true);
//             f.set(this, pattern);
//             // Re‑initialise after the change.
//             init();
//         } catch (NoSuchFieldException e) {
//             throw new IllegalStateException(e);
//         }
//     }
}