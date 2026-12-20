package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Assertions;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link RollingCalendar#periodBarriersCrossed(long, long)}.
 * <p>
 * The original Logback implementation is much richer; this test suite only
 * exercises the behaviour required for the kata.
 */
@ExtendWith(MockitoExtension.class)
class RollingCalendar_periodBarriersCrossed_Test {

    /**
     * Calendar used for day‑level tests (CET zone, US locale).
     */
    private RollingCalendar dailyCalendar;

    /**
     * Calendar used for second‑level tests (UTC zone, US locale).
     */
    private RollingCalendar secondCalendar;

    /**
     * Calendar used for month‑level tests (UTC zone, US locale).
     */
    private RollingCalendar monthCalendar;

    /**
     * Core constants used by the tests (mirroring Logback's original values).
     */
    final static class CoreConstants {
        static final long MILLIS_IN_ONE_SECOND = 1000L;
        static final long MILLIS_IN_ONE_MINUTE = MILLIS_IN_ONE_SECOND * 60L;
        static final long MILLIS_IN_ONE_HOUR = MILLIS_IN_ONE_MINUTE * 60L;
        static final long MILLIS_IN_ONE_DAY = MILLIS_IN_ONE_HOUR * 24L;
        static final long MILLIS_IN_ONE_WEEK = MILLIS_IN_ONE_DAY * 7L;

        private CoreConstants() {
            // utility class – prevent instantiation
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure a deterministic default locale for the whole test suite.
        Locale.setDefault(Locale.US);
    }

    @BeforeEach
    void setupBeforeEach() {
        // daily pattern → TOP_OF_DAY
        dailyCalendar = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("CET"), Locale.US);
        // second pattern → TOP_OF_SECOND
        secondCalendar = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("UTC"), Locale.US);
        // month pattern → TOP_OF_MONTH
        monthCalendar = new RollingCalendar("yyyy-MM", TimeZone.getTimeZone("UTC"), Locale.US);
    }

    /* --------------------------------------------------------------------- */
    /*                     Parameter sources for the tests                  */
    /* --------------------------------------------------------------------- */

    private static Stream<Arguments> millisecondCases() {
        return Stream.of(
                Arguments.of(0L, 12_345L, 12_345L),
                Arguments.of(0L, 0L, 0L));
    }

    private static Stream<Arguments> secondCases() {
        return Stream.of(
                Arguments.of(0L, 5_000L, 5L),
                Arguments.of(0L, 999L, 0L));
    }

    private static Stream<Arguments> minuteCases() {
        return Stream.of(
                Arguments.of(0L, 180_000L, 3L),
                Arguments.of(0L, 59_999L, 0L));
    }

    private static Stream<Arguments> hourCases() {
        return Stream.of(
                Arguments.of(0L, 7_200_000L, 2L),
                Arguments.of(0L, 3_599_999L, 0L));
    }

    private static Stream<Arguments> dayCases() {
        return Stream.of(
                Arguments.of(0L, 172_800_000L, 2L),
                Arguments.of(0L, 86_399_999L, 0L));
    }

    private static Stream<Arguments> weekCases() {
        return Stream.of(
                Arguments.of(0L, CoreConstants.MILLIS_IN_ONE_WEEK, 1L),
                Arguments.of(0L, CoreConstants.MILLIS_IN_ONE_WEEK - 1, 0L));
    }

    private static Stream<Arguments> monthCases() {
        // 2020‑01‑01 → 2020‑03‑01 (2 month boundaries)
        // 2020‑01‑15 → 2020‑02‑14 (no month start crossed)
        return Stream.of(
                Arguments.of(1_577_836_800_000L, 1_583_020_800_000L, 2L),
                Arguments.of(1_579_046_400_000L, 1_581_724_800_000L, 0L));
    }

    /* --------------------------------------------------------------------- */
    /*                     Helper methods for reflection                    */
    /* --------------------------------------------------------------------- */

    /**
     * Utility that forces the {@code periodicityType} field to a desired value.
     *
     * @param calendar the instance to modify
     * @param type the {@link PeriodicityType} to set
     */
    private static void setPeriodicity(RollingCalendar calendar, PeriodicityType type) throws Exception {
        Field field = RollingCalendar.class.getDeclaredField("periodicityType");
        field.setAccessible(true);
        field.set(calendar, type);
    }

    /* --------------------------------------------------------------------- */
    /*                                 Tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    void periodBarriersCrossed_throwsWhenStartAfterEnd() {
        long start = 1_000L;
        long end = 500L; // start > end
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> dailyCalendar.periodBarriersCrossed(start, end));
        Assertions.assertEquals("Start cannot come before end", ex.getMessage());
    }

    @Test
    void periodBarriersCrossed_TOP_OF_SECOND() {
        long start = 1_600_000_000_000L;
        long end = start + 5 * CoreConstants.MILLIS_IN_ONE_SECOND;
        Assertions.assertEquals(5, secondCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_TOP_OF_MINUTE() {
        RollingCalendar minuteCalendar = new RollingCalendar("yyyy-MM-dd_HH_mm", TimeZone.getTimeZone("UTC"), Locale.US);
        long start = 1_600_000_000_000L;
        long end = start + 3 * CoreConstants.MILLIS_IN_ONE_MINUTE;
        Assertions.assertEquals(3, minuteCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_TOP_OF_HOUR() {
        RollingCalendar hourCalendar = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getTimeZone("UTC"), Locale.US);
        long start = 1_600_000_000_000L;
        long end = start + 2 * CoreConstants.MILLIS_IN_ONE_HOUR;
        Assertions.assertEquals(2, hourCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_TOP_OF_DAY() {
        long start = 1_600_000_000_000L;
        long end = start + CoreConstants.MILLIS_IN_ONE_DAY;
        Assertions.assertEquals(1, dailyCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_TOP_OF_WEEK() {
        RollingCalendar weekCalendar = new RollingCalendar("yyyy-ww", TimeZone.getTimeZone("UTC"), Locale.US);
        long start = 1_600_000_000_000L;
        long end = start + CoreConstants.MILLIS_IN_ONE_WEEK;
        Assertions.assertEquals(1, weekCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_TOP_OF_MONTH() {
        // 2021‑01‑01 → 2021‑04‑01 (3 months)
        long start = 1_609_459_200_000L; // 2021‑01‑01 00:00:00 UTC
        long end   = 1_617_235_200_000L; // 2021‑04‑01 00:00:00 UTC
        Assertions.assertEquals(3, monthCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_goingIntoDaylightSaving() throws Exception {
        // CET switches from CET (UTC+1) to CEST (UTC+2) on 2017‑03‑26 at 02:00.
        long start = 1_490_482_923_333L; // Sun Mar 26 00:02:03 CET 2017
        long end   = 1_490_565_723_333L; // Mon Mar 27 00:02:03 CEST 2017
        setPeriodicity(dailyCalendar, PeriodicityType.TOP_OF_DAY);
        Assertions.assertEquals(1, dailyCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_leavingDaylightSaving() throws Exception {
        // CET switches back from CEST (UTC+2) to CET (UTC+1) on 2017‑10‑29 at 03:00.
        long start = 1_509_228_123_333L; // Sun Oct 29 00:02:03 CEST 2017
        long end   = start + 25 * CoreConstants.MILLIS_IN_ONE_HOUR;
        setPeriodicity(dailyCalendar, PeriodicityType.TOP_OF_DAY);
        Assertions.assertEquals(1, dailyCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_justBeforeEnteringDaylightSaving() throws Exception {
        // Two hours before the DST jump, still within the same day.
        long start = 1_490_559_518_333L; // Sun Mar 26 22:18:38 CEST 2017
        long end   = 1_490_565_918_333L; // Mon Mar 27 00:05:18 CEST 2017
        setPeriodicity(dailyCalendar, PeriodicityType.TOP_OF_DAY);
        Assertions.assertEquals(1, dailyCalendar.periodBarriersCrossed(start, end));
    }

    // ---------- Millisecond ----------
    @ParameterizedTest(name = "[{index}] start={0}, end={1} → expected={2}")
    @MethodSource("millisecondCases")
    void periodBarriersCrossed_TOP_OF_MILLISECOND(long start, long end, long expected) throws Exception {
        setPeriodicity(secondCalendar, PeriodicityType.TOP_OF_MILLISECOND);
        Assertions.assertEquals(expected, secondCalendar.periodBarriersCrossed(start, end));
    }

    @Test
    void periodBarriersCrossed_throwsWhenPeriodicityIsERRONEOUS() {
        RollingCalendar unknown = new RollingCalendar("unsupported-pattern", TimeZone.getTimeZone("UTC"), Locale.US);
        // The constructor will set the periodicity to ERRONEOUS.
        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class,
                () -> unknown.periodBarriersCrossed(0L, 0L));
        Assertions.assertEquals("Unknown periodicity type.", ex.getMessage());
    }

    @Test
    void periodBarriersCrossed_NullPeriodicity_throwsNPE() throws Exception {
        RollingCalendar cal = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);
        // Force the private field to null via reflection.
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(cal, null);
        Assertions.assertThrows(NullPointerException.class, () -> cal.periodBarriersCrossed(0L, 1_000L));
    }

    @Test
    void periodBarriersCrossed_NullTimeZone_throwsNPE() {
        // Subclass that returns null from getTimeZone()
        RollingCalendar cal = new RollingCalendar("yyyy-MM-dd", null, Locale.US) {
            @Override
            public TimeZone getTimeZone() {
                return null;
            }
        };
        // Set a valid periodicity to reach the timezone usage.
        try {
            setPeriodicity(cal, PeriodicityType.TOP_OF_DAY);
        } catch (Exception e) {
            Assertions.fail("Reflection failed while setting periodicity", e);
        }
        Assertions.assertThrows(NullPointerException.class,
                () -> cal.periodBarriersCrossed(0L, CoreConstants.MILLIS_IN_ONE_DAY));
    }
}