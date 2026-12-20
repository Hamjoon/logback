/**
 * JUnit‑4 test suite for {@link ch.qos.logback.core.util.TimeUtil}.
 *
 * The test class follows the collaborative “three‑expert” workflow described in the
 * task:
 *   1. List all public methods.
 *   2. Provide a basic test for each method (typical use case).
 *   3. Identify edge‑case / exception scenarios.
 *   4. Add dedicated tests for those scenarios.
 *   5. Merge everything into a single test file.
 *
 * All tests run with a deterministic time‑zone (UTC) and locale (US) so that the
 * results are repeatable on any machine.
 */
package ch.qos.logback.core.util;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeUtilTest {

    /* --------------------------------------------------------------------- *
     * 1. PUBLIC METHODS OF TimeUtil (extracted from the source)
     * --------------------------------------------------------------------- *
     *
     * public static long computeStartOfNextSecond(long now)
     * public static long computeStartOfNextMinute(long now)
     * public static long computeStartOfNextHour(long now)
     * public static long computeStartOfNextDay(long now)
     * public static long computeStartOfNextWeek(long now)
     * public static long computeStartOfNextMonth(long now)
     *
     * --------------------------------------------------------------------- */

    /**
     * Force a deterministic environment for all tests:
     *   - UTC time‑zone (so no DST or local‑zone surprises)
     *   - US locale (so the first day of week is Sunday, matching the default
     *     behaviour of Calendar in most JDKs)
     */
    @BeforeClass
    public static void setUpClass() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    /* --------------------------------------------------------------------- *
     * 2. BASIC FUNCTIONALITY TESTS (one per method)
     * --------------------------------------------------------------------- */

    @Test
    public void testComputeStartOfNextSecond_basic() {
        // 2021‑03‑14 12:34:56.789 UTC
        long now = 1615725296789L;
        long expected = 1615725297000L; // 12:34:57.000
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_basic() {
        // 2021‑03‑14 12:34:56.789 UTC
        long now = 1615725296789L;
        long expected = 1615725360000L; // 12:35:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextHour_basic() {
        // 2021‑03‑14 12:34:56.789 UTC
        long now = 1615725296789L;
        long expected = 1615728000000L; // 13:00:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextDay_basic() {
        // 2021‑03‑14 12:34:56.789 UTC
        long now = 1615725296789L;
        long expected = 1615804800000L; // 2021‑03‑15 00:00:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextWeek_basic() {
        // 2021‑03‑14 is a Sunday; with US locale the first day of week is Sunday.
        // The start of the *next* week should be the following Sunday at 00:00.
        long now = 1615725296789L; // 2021‑03‑14 12:34:56.789 UTC
        long expected = 1616323200000L; // 2021‑03‑22 00:00:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextMonth_basic() {
        // 2021‑01‑31 23:45:00.123 UTC – next month starts on 2021‑02‑01 00:00:00.000
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1612136700123L); // 2021‑02‑01 01:45:00.123 UTC (just after month change)
        // Choose a date that is clearly not the first of the month.
        long now = 1612136700123L; // 2021‑02‑01 01:45:00.123 UTC
        long expected = 1614556800000L; // 2021‑03‑01 00:00:00.000 UTC
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    /* --------------------------------------------------------------------- *
     * 3. EDGE‑CASE & EXCEPTION IDENTIFICATION
     * --------------------------------------------------------------------- *
     *
     * The methods do not declare checked exceptions, but several corner cases
     * are worth testing:
     *
     *   a) Timestamp exactly on a boundary (e.g. millisecond == 0)
     *   b) Negative timestamps (dates before the Unix epoch)
     *   c) Very large timestamps (close to Long.MAX_VALUE) – ensure no overflow
     *      and that the returned value is greater than the input.
     *   d) Calendar‑specific quirks:
     *        • computeStartOfNextWeek depends on the first day of week.
     *        • computeStartOfNextMonth must correctly handle months with
     *          different lengths (including February in a leap year).
     *
     * The following tests target those scenarios.
     * --------------------------------------------------------------------- */

    @Test
    public void testComputeStartOfNextSecond_onExactSecondBoundary() {
        // 2021‑03‑14 12:34:56.000 – already at the start of a second.
        long now = 1615725296000L;
        long expected = 1615725297000L; // next second
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_onExactMinuteBoundary() {
        // 2021‑03‑14 12:34:00.000 – already at the start of a minute.
        long now = 1615725240000L;
        long expected = 1615725300000L; // next minute
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextHour_onExactHourBoundary() {
        // 2021‑03‑14 12:00:00.000
        long now = 1615723200000L;
        long expected = 1615726800000L; // 13:00:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextDay_onExactDayBoundary() {
        // 2021‑03‑14 00:00:00.000
        long now = 1615680000000L;
        long expected = 1615766400000L; // 2021‑03‑15 00:00:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextWeek_onExactWeekBoundary() {
        // 2021‑03‑14 00:00:00.000 is a Sunday (first day of week in US locale)
        long now = 1615680000000L;
        long expected = 1616323200000L; // Next Sunday (2021‑03‑22) 00:00:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextMonth_onExactMonthBoundary() {
        // 2021‑01‑01 00:00:00.000
        long now = 1609459200000L;
        long expected = 1612137600000L; // 2021‑02‑01 00:00:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testNegativeTimestamp() {
        // One millisecond before the epoch: 1969‑12‑31 23:59:59.999 UTC
        long now = -1L;
        // Next second should be the epoch (0)
        assertEquals(0L, TimeUtil.computeStartOfNextSecond(now));
        // Next minute should be the start of the epoch minute (0)
        assertEquals(0L, TimeUtil.computeStartOfNextMinute(now));
        // Next hour should also be 0
        assertEquals(0L, TimeUtil.computeStartOfNextHour(now));
        // Next day should be 0
        assertEquals(0L, TimeUtil.computeStartOfNextDay(now));
        // Next week should be the start of the first week of 1970 (which is 0)
        assertEquals(0L, TimeUtil.computeStartOfNextWeek(now));
        // Next month should be 0 (January 1970)
        assertEquals(0L, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testVeryLargeTimestamp() {
        // Use a value far in the future but still safely representable by Date.
        // 292278994‑08‑17 07:12:55.807 UTC is the maximum Date value.
        long maxDate = Long.MAX_VALUE - 1_000_000L; // a little below overflow
        long nextSecond = TimeUtil.computeStartOfNextSecond(maxDate);
        long nextMinute = TimeUtil.computeStartOfNextMinute(maxDate);
        long nextHour   = TimeUtil.computeStartOfNextHour(maxDate);
        long nextDay    = TimeUtil.computeStartOfNextDay(maxDate);
        long nextWeek   = TimeUtil.computeStartOfNextWeek(maxDate);
        long nextMonth  = TimeUtil.computeStartOfNextMonth(maxDate);

        // All results must be greater than the input (no wrap‑around)
        assertTrue(nextSecond > maxDate);
        assertTrue(nextMinute > maxDate);
        assertTrue(nextHour   > maxDate);
        assertTrue(nextDay    > maxDate);
        assertTrue(nextWeek   > maxDate);
        assertTrue(nextMonth  > maxDate);
    }

    @Test
    public void testComputeStartOfNextMonth_FebruaryLeapYear() {
        // 2020‑01‑31 12:00:00.000 (2020 is a leap year)
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1577836800000L); // 2020‑01‑01 00:00:00.000 UTC
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DATE, 31);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        long now = cal.getTimeInMillis();

        // The start of the next month (February) should be 2020‑02‑01 00:00:00.000
        long expected = 1580515200000L; // 2020‑02‑01 00:00:00.000 UTC
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_NonLeapYearFebruary() {
        // 2019‑01‑31 12:00:00.000 (2019 is not a leap year)
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1546300800000L); // 2019‑01‑01 00:00:00.000 UTC
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DATE, 31);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        long now = cal.getTimeInMillis();

        // The start of the next month (February) should be 2019‑02‑01 00:00:00.000
        long expected = 1548979200000L; // 2019‑02‑01 00:00:00.000 UTC
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextWeek_FirstDayOfWeekIsSunday() {
        // Verify that the implementation respects Calendar.getFirstDayOfWeek()
        // (US locale → Sunday). Pick a Wednesday and ensure the next week starts
        // on the following Sunday.
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 10, 15, 30, 45); // 2021‑03‑10 (Wednesday)
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        // Expected start of next week = Sunday 2021‑03‑14 00:00:00.000 UTC
        long expected = 1615680000000L;
        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    /* --------------------------------------------------------------------- *
     * 4. MERGED TEST FILE
     * --------------------------------------------------------------------- *
     * All tests above constitute the final, comprehensive JUnit‑4 test class
     * for {@link TimeUtil}. No external libraries (besides JUnit) are used,
     * and real objects are created via the public API only.
     * --------------------------------------------------------------------- */
}
