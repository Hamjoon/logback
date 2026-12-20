package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.CoreConstants;

class RollingCalendar_periodBarriersCrossed_Test {

    private static final Locale DEFAULT_LOCALE = Locale.getDefault();

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure a deterministic locale for the whole test suite
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore original locale
        Locale.setDefault(DEFAULT_LOCALE);
    }

    /**
     * Helper that forces a specific {@link PeriodicityType} on a {@link RollingCalendar}
     *  instance via reflection.
     */
    private static void setPeriodicity(RollingCalendar rc, PeriodicityType type) {
        try {
            Field f = RollingCalendar.class.getDeclaredField("periodicityType");
            f.setAccessible(true);
            f.set(rc, type);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static Stream<Arguments> invalidArgumentsProvider() {
        return Stream.of(// start later than end
        Arguments.of(2000L, 1000L));
    }

    static Stream<Arguments> topOfMillisecondProvider() {
        return Stream.of(Arguments.of(0L, 1234L, 1234L));
    }

    static Stream<Arguments> topOfSecondProvider() {
        return Stream.of(Arguments.of(1500L, 4500L, 3L));
    }

    static Stream<Arguments> topOfMinuteProvider() {
        return Stream.of(Arguments.of(61_000L, 210_000L, 2L));
    }

    static Stream<Arguments> topOfHourProvider() {
        return Stream.of(Arguments.of(3_660_000L, 14_700_000L, 3L));
    }

    static Stream<Arguments> topOfDayProvider() {
        return Stream.of(Arguments.of(90_000_000L, 363_600_000L, 3L));
    }

    static Stream<Arguments> topOfWeekProvider() {
        return Stream.of(Arguments.of(777_600_000L, 1_900_800_000L, 2L));
    }

    static Stream<Arguments> topOfMonthProvider() {
        return Stream.of(// 2022‑01‑15 → 2022‑04‑10 : Feb, Mar, Apr = 3 whole months crossed
        Arguments.of(1_642_204_800_000L, 1_649_548_800_000L, 3L));
    }

    static Stream<Arguments> timezoneOffsetIndependenceProvider() {
        return Stream.of(Arguments.of(1_500L, 4_500L, 3L));
    }

    @Test
    void periodBarriersCrossed_throwsWhenStartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        // some timestamp
        long start = 1_600_000_000_000L;
        // earlier timestamp
        long end = 1_500_000_000_000L;
        assertThrows(IllegalArgumentException.class, () -> rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_topOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("UTC"), Locale.US);
        // 2020‑09‑13T12:26:40Z
        long start = 1_600_000_000_000L;
        // +5 seconds
        long end = start + 5 * CoreConstants.MILLIS_IN_ONE_SECOND;
        assertEquals(5, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_topOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm", TimeZone.getTimeZone("UTC"), Locale.US);
        // 2020‑09‑13T12:26:40Z
        long start = 1_600_000_000_000L;
        // +3 minutes
        long end = start + 3 * CoreConstants.MILLIS_IN_ONE_MINUTE;
        assertEquals(3, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_topOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getTimeZone("UTC"), Locale.US);
        // 2020‑09‑13T12:26:40Z
        long start = 1_600_000_000_000L;
        // +7 hours
        long end = start + 7 * CoreConstants.MILLIS_IN_ONE_HOUR;
        assertEquals(7, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_topOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        // 2020‑09‑13T12:26:40Z
        long start = 1_600_000_000_000L;
        // +2 days
        long end = start + 2 * CoreConstants.MILLIS_IN_ONE_DAY;
        assertEquals(2, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_topOfWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww", TimeZone.getTimeZone("UTC"), Locale.US);
        // 2020‑09‑13 (week 37)
        long start = 1_600_000_000_000L;
        // +2 weeks
        long end = start + 14 * CoreConstants.MILLIS_IN_ONE_DAY;
        assertEquals(2, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_topOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM", TimeZone.getTimeZone("UTC"), Locale.US);
        // 2020‑01‑15 00:00:00 UTC
        long start = 1579046400000L;
        // 2020‑03‑10 00:00:00 UTC (almost two full months later)
        long end = 1583798400000L;
        // diffInMonths should count whole months crossed: Jan→Feb, Feb→Mar => 2
        assertEquals(2, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_crossingIntoDST() {
        // CET switches from UTC+1 to UTC+2 on 2017‑03‑26 at 02:00 local time
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("CET"), Locale.US);
        // 2017‑03‑26 00:02:03 CET  (UTC+1)
        long start = 1490482923333L;
        // 2017‑03‑27 00:02:03 CEST (UTC+2)
        long end = 1490565723333L;
        assertEquals(1, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_crossingOutOfDST() {
        // CET switches from UTC+2 back to UTC+1 on 2017‑10‑29 at 03:00 local time
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("CET"), Locale.US);
        // 2017‑10‑29 00:02:03 CEST (UTC+2)
        long start = 1509228123333L;
        // 2017‑10‑30 00:02:03 CET (UTC+1) – 25 hours later in wall‑clock terms
        long end = start + 25 * CoreConstants.MILLIS_IN_ONE_HOUR;
        assertEquals(1, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_justBeforeDSTShift() {
        // Verify that a period that straddles the DST transition still counts as one day
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("CET"), Locale.US);
        // 2017‑03‑26 22:18:38 CEST (UTC+2) – just before the spring forward
        long start = 1490559518333L;
        // 2017‑03‑27 00:05:18 CEST (UTC+2) – after the shift
        long end = 1490565918333L;
        assertEquals(1, rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → IllegalArgumentException")
    @MethodSource("invalidArgumentsProvider")
    void periodBarriersCrossed_invalidArguments(long start, long end) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        assertThrows(IllegalArgumentException.class, () -> rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → {2} ms")
    @MethodSource("topOfMillisecondProvider")
    void periodBarriersCrossed_TOP_OF_MILLISECOND(long start, long end, long expected) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss_SSS", TimeZone.getTimeZone("UTC"), Locale.US);
        // Force the enum to TOP_OF_MILLISECOND (the pattern above may already do it,
        // but we make it explicit)
        setPeriodicity(rc, PeriodicityType.TOP_OF_MILLISECOND);
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → {2} seconds")
    @MethodSource("topOfSecondProvider")
    void periodBarriersCrossed_TOP_OF_SECOND(long start, long end, long expected) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("UTC"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_SECOND);
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → {2} minutes")
    @MethodSource("topOfMinuteProvider")
    void periodBarriersCrossed_TOP_OF_MINUTE(long start, long end, long expected) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm", TimeZone.getTimeZone("UTC"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_MINUTE);
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → {2} hours")
    @MethodSource("topOfHourProvider")
    void periodBarriersCrossed_TOP_OF_HOUR(long start, long end, long expected) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getTimeZone("UTC"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_HOUR);
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → {2} days")
    @MethodSource("topOfDayProvider")
    void periodBarriersCrossed_TOP_OF_DAY(long start, long end, long expected) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → {2} weeks")
    @MethodSource("topOfWeekProvider")
    void periodBarriersCrossed_TOP_OF_WEEK(long start, long end, long expected) {
        RollingCalendar rc = new RollingCalendar("yyyy-ww", TimeZone.getTimeZone("UTC"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_WEEK);
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → {2} months")
    @MethodSource("topOfMonthProvider")
    void periodBarriersCrossed_TOP_OF_MONTH(long start, long end, long expected) {
        RollingCalendar rc = new RollingCalendar("yyyy-MM", TimeZone.getTimeZone("UTC"), Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_MONTH);
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} (TZ=GMT+05:30) → {2} seconds")
    @MethodSource("timezoneOffsetIndependenceProvider")
    void periodBarriersCrossed_timezoneOffsetIndependence(long start, long end, long expected) {
        // GMT+05:30 is represented by the "Asia/Kolkata" zone
        TimeZone tz = TimeZone.getTimeZone(ZoneId.of("Asia/Kolkata"));
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", tz, Locale.US);
        setPeriodicity(rc, PeriodicityType.TOP_OF_SECOND);
        assertEquals(expected, rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_unknownPeriodicity() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        // Force the enum to the default ERRONEOUS value
        setPeriodicity(rc, PeriodicityType.ERRONEOUS);
        long start = 1_000L;
        long end = 2_000L;
        assertThrows(IllegalStateException.class, () -> rc.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_nullPeriodicity() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        // Set the field to null via reflection
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, null);
        long start = 1_000L;
        long end = 2_000L;
        assertThrows(NullPointerException.class, () -> rc.periodBarriersCrossed(start, end));
    }
}