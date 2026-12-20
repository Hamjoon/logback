package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_periodBarriersCrossed_Test {

    private static final String DAILY_PATTERN = "yyyy-MM-dd";

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the default locale does not interfere with pattern parsing.
        Locale.setDefault(Locale.US);
    }

    /* -------------------------------------------------------------
     * Helper – create a RollingCalendar and force the desired
     * periodicity type via reflection (the field is package‑private).
     * ------------------------------------------------------------- */
    private static RollingCalendar calendarWith(PeriodicityType type, String pattern, TimeZone tz) throws Exception {
        RollingCalendar rc = new RollingCalendar(pattern, tz, Locale.US);
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, type);
        return rc;
    }

    private static Stream<Arguments> topOfMillisecondProvider() {
        return Stream.of(// raw millisecond difference
        Arguments.of(1000L, 2000L, 1000L));
    }

    private static Stream<Arguments> topOfSecondProvider() {
        return Stream.of(// 2 500 ms → 2 seconds (int division)
        Arguments.of(0L, 2500L, 2L), // 5 000 ms → 5 seconds
        Arguments.of(0L, 5000L, 5L));
    }

    private static Stream<Arguments> topOfMinuteProvider() {
        return Stream.of(// 3 minutes
        Arguments.of(0L, 180_000L, 3L));
    }

    private static Stream<Arguments> topOfHourProvider() {
        return Stream.of(// 2 hours
        Arguments.of(0L, 7_200_000L, 2L), // Just before the next hour – should yield 0
        Arguments.of(0L, 3_599_999L, 0L));
    }

    private static Stream<Arguments> topOfDayProvider() {
        return Stream.of(// Simple 1‑day difference (non‑DST)
        Arguments.of(1485456418969L, 1485456418969L + CoreConstants.MILLIS_IN_ONE_DAY, 1L), // Spring forward DST (CET → CEST)
        // Sun Mar 26 00:02:03 CET 2017
        Arguments.// Sun Mar 26 00:02:03 CET 2017
        of(// Sun Mar 26 00:02:03 CET 2017
        1490482923333L, // Mon Mar 27 00:02:03 CEST 2017
        1490565723333L, 1L), // Autumn back DST (CEST → CET) – 25 h interval but still 1 day barrier
        Arguments.of(1509228123333L, 1509228123333L + 25L * CoreConstants.MILLIS_IN_ONE_HOUR, 1L), // Zero‑interval – should be 0 regardless of periodicity
        Arguments.of(1_234_567_890L, 1_234_567_890L, 0L), // Negative timestamps crossing epoch (UTC timezone)
        Arguments.of(-86_400_000L, 0L, 1L));
    }

    private static Stream<Arguments> topOfWeekProvider() {
        return Stream.of(// 2 weeks
        Arguments.of(0L, 1_209_600_000L, 2L), // 52 weeks (large number)
        Arguments.of(0L, 52L * CoreConstants.MILLIS_IN_ONE_WEEK, 52L));
    }

    private static Stream<Arguments> topOfMonthProvider() {
        return Stream.of(// 3 month barriers (Jan→Feb, Feb→Mar, Mar→Apr)
        // 2021‑01‑15 10:00:00 GMT
        Arguments.// 2021‑01‑15 10:00:00 GMT
        of(// 2021‑01‑15 10:00:00 GMT
        1_610_696_400_000L, // 2021‑04‑20 12:00:00 GMT
        1_618_875_600_000L, 3L), // Exact month boundaries Jan→Feb→Mar→Apr (3 barriers)
        // 2021‑01‑01 00:00:00 GMT
        Arguments.// 2021‑01‑01 00:00:00 GMT
        of(// 2021‑01‑01 00:00:00 GMT
        1_609_459_200_000L, // 2021‑04‑01 00:00:00 GMT
        1_617_235_200_000L, 3L), // Same month – no barrier
        // 2021‑02‑10 00:00:00 GMT
        Arguments.// 2021‑02‑10 00:00:00 GMT
        of(// 2021‑02‑10 00:00:00 GMT
        1_612_915_200_000L, // 2021‑02‑15 12:00:00 GMT
        1_613_320_800_000L, 0L));
    }

    /**
     * Basic case: one whole day between start and end in a non‑DST‑changing period.
     */
    @Test
    void basicPeriodBarriersCrossed() {
        RollingCalendar rc = new RollingCalendar(DAILY_PATTERN, TimeZone.getTimeZone("CET"), Locale.US);
        // Thu Jan 26 19:46:58 CET 2017 (GMT‑01:00)
        long start = 1485456418969L;
        // +1 day
        long end = start + CoreConstants.MILLIS_IN_ONE_DAY;
        assertEquals(1, rc.periodBarriersCrossed(start, end));
    }

    /**
     * Crossing the spring forward DST transition (CET → CEST).
     */
    @Test
    void periodBarriersCrossedWhenGoingIntoDaylightSaving() {
        RollingCalendar rc = new RollingCalendar(DAILY_PATTERN, TimeZone.getTimeZone("CET"), Locale.US);
        // Sun Mar 26 00:02:03 CET 2017 (GMT‑01:00)
        long start = 1490482923333L;
        // Mon Mar 27 00:02:03 CEST 2017 (GMT‑02:00)
        long end = 1490565723333L;
        assertEquals(1, rc.periodBarriersCrossed(start, end));
    }

    /**
     * Crossing the autumn backward DST transition (CEST → CET).
     */
    @Test
    void periodBarriersCrossedWhenLeavingDaylightSaving() {
        RollingCalendar rc = new RollingCalendar(DAILY_PATTERN, TimeZone.getTimeZone("CET"), Locale.US);
        // Sun Oct 29 00:02:03 CEST 2017 (GMT‑02:00)
        long start = 1509228123333L;
        // Mon Oct 30 00:02:03 CET 2017 (GMT‑01:00) – 25 hours later
        long end = start + 25L * CoreConstants.MILLIS_IN_ONE_HOUR;
        assertEquals(1, rc.periodBarriersCrossed(start, end));
    }

    /**
     * A period that starts just before the DST jump and ends after it.
     * The method must still count only one day barrier.
     */
    @Test
    void periodBarriersCrossedJustBeforeEnteringDaylightSaving() {
        RollingCalendar rc = new RollingCalendar(DAILY_PATTERN, TimeZone.getTimeZone("CET"), Locale.US);
        // Sun Mar 26 22:18:38 CET 2017 (GMT‑01:00)
        long start = 1490559518333L;
        // Mon Mar 27 00:05:18 CEST 2017 (GMT‑02:00)
        long end = 1490565918333L;
        assertEquals(1, rc.periodBarriersCrossed(start, end));
    }

    /**
     * Verify the TOP_OF_SECOND periodicity: the raw millisecond difference
     * is divided by {@code MILLIS_IN_ONE_SECOND}.
     */
    @Test
    void periodBarriersCrossedTopOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("UTC"), Locale.US);
        // start at epoch, end after 2 500 ms
        long start = 0L;
        long end = 2500L;
        // TOP_OF_SECOND => diff / 1000 => 2 (integer division)
        assertEquals(2, rc.periodBarriersCrossed(start, end));
    }

    /**
     * The method must reject a start time that is after the end time.
     */
    @Test
    void periodBarriersCrossedInvalidArguments()throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_SECOND, DAILY_PATTERN, TimeZone.getTimeZone("UTC"));
        long start = 2000L;
        long end = 1000L;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> rc.periodBarriersCrossed(start, end));
        assertTrue(ex.getMessage().contains("Start cannot come before end"));
    }

    /* -------------------------------------------------------------
     * 2. Periodicity TOP_OF_MILLISECOND
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] start={0}, end={1} → diff={2}")
    @MethodSource("topOfMillisecondProvider")
    void periodBarriersCrossedTopOfMillisecond(long start, long end, long expected) throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_MILLISECOND, "yyyy-MM-dd", TimeZone.getTimeZone("UTC"));
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    /* -------------------------------------------------------------
     * 4. Periodicity TOP_OF_MINUTE
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] start={0}, end={1} → minutes={2}")
    @MethodSource("topOfMinuteProvider")
    void periodBarriersCrossedTopOfMinute(long start, long end, long expected) throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_MINUTE, "yyyy-MM-dd", TimeZone.getTimeZone("UTC"));
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    /* -------------------------------------------------------------
     * 5. Periodicity TOP_OF_HOUR
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] start={0}, end={1} → hours={2}")
    @MethodSource("topOfHourProvider")
    void periodBarriersCrossedTopOfHour(long start, long end, long expected) throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_HOUR, "yyyy-MM-dd", TimeZone.getTimeZone("UTC"));
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    /* -------------------------------------------------------------
     * 6. Periodicity TOP_OF_DAY
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] start={0}, end={1} → days={2}")
    @MethodSource("topOfDayProvider")
    void periodBarriersCrossedTopOfDay(long start, long end, long expected) throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_DAY, DAILY_PATTERN, TimeZone.getTimeZone("CET"));
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    /* -------------------------------------------------------------
     * 7. Periodicity TOP_OF_WEEK
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] start={0}, end={1} → weeks={2}")
    @MethodSource("topOfWeekProvider")
    void periodBarriersCrossedTopOfWeek(long start, long end, long expected) throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_WEEK, DAILY_PATTERN, TimeZone.getTimeZone("UTC"));
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    /* -------------------------------------------------------------
     * 8. Periodicity TOP_OF_MONTH – several scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] start={0}, end={1} → months={2}")
    @MethodSource("topOfMonthProvider")
    void periodBarriersCrossedTopOfMonth(long start, long end, long expected) throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_MONTH, "yyyy-MM-dd", TimeZone.getTimeZone("UTC"));
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    /* -------------------------------------------------------------
     * 9. Unknown / erroneous periodicity
     * ------------------------------------------------------------- */
    @Test
    void periodBarriersCrossedUnknownPeriodicity() throws Exception {
        // Force the erroneous type (the default value in the class)
        RollingCalendar rc = calendarWith(PeriodicityType.ERRONEOUS, DAILY_PATTERN, TimeZone.getTimeZone("UTC"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> rc.periodBarriersCrossed(0L, 1_000L));
        assertTrue(ex.getMessage().contains("Unknown periodicity type"));
    }

    /* -------------------------------------------------------------
     * 10. Timezone offset crossing day boundary (America/New_York)
     * ------------------------------------------------------------- */
    @Test
    void periodBarriersCrossedTimezoneOffsetCrossingDayBoundary() throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_DAY, DAILY_PATTERN, TimeZone.getTimeZone("America/New_York"));
        // 2021‑03‑01 04:00:00 UTC  → 23:00 Feb 28 local (EST, UTC‑5)
        // 2021‑03‑01 06:00:00 UTC  → 01:00 Mar 1  local (EDT, UTC‑4, after DST start)
        // 2021‑03‑01 04:00:00 UTC
        long start = 1_614_700_800_000L;
        // 2021‑03‑01 06:00:00 UTC
        long end = 1_614_702_000_000L;
        assertEquals(1L, rc.periodBarriersCrossed(start, end));
    }

    /* -------------------------------------------------------------
     * 11. Zero interval with a non‑millisecond periodicity (TOP_OF_SECOND)
     * ------------------------------------------------------------- */
    @Test
    void periodBarriersCrossedZeroIntervalTopOfSecond() throws Exception {
        RollingCalendar rc = calendarWith(PeriodicityType.TOP_OF_SECOND, "yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("UTC"));
        long ts = 1_234_567_890L;
        assertEquals(0L, rc.periodBarriersCrossed(ts, ts));
    }
}