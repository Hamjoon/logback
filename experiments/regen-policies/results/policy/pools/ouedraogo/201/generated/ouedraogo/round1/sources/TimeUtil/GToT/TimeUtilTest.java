package ch.qos.logback.core.util;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeUtilTest {

    /**
     * Force a deterministic environment for all tests.
     * UTC eliminates daylight‑saving surprises and the US locale gives a known
     * first‑day‑of‑week (Sunday) which is used by {@code computeStartOfNextWeek}.
     */
    @BeforeClass
    public static void setUpClass() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    /* ---------------------------------------------------------------------- */
    /*  PUBLIC METHOD LIST (extracted from TimeUtil)                         */
    /* ---------------------------------------------------------------------- */
    // public static long computeStartOfNextSecond(long now)
    // public static long computeStartOfNextMinute(long now)
    // public static long computeStartOfNextHour(long now)
    // public static long computeStartOfNextDay(long now)
    // public static long computeStartOfNextWeek(long now)
    // public static long computeStartOfNextMonth(long now)

    /* ---------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeStartOfNextSecond_basicAndEdgeCases() {
        // ----- typical case -------------------------------------------------
        long now = 1609459201234L; // 2021‑01‑01 00:00:01.234 UTC
        long expected = ((now / 1000) + 1) * 1000; // round up to next whole second
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));

        // ----- exact‑second boundary ----------------------------------------
        long onBoundary = 1609459202000L; // 2021‑01‑01 00:00:02.000
        assertEquals(onBoundary + 1000, TimeUtil.computeStartOfNextSecond(onBoundary));

        // ----- negative timestamp (pre‑epoch) -------------------------------
        long negative = -1234L; // 1969‑12‑31 23:59:58.766 UTC
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(negative));
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.SECOND, 1);
        long expectedNeg = cal.getTimeInMillis();
        assertEquals(expectedNeg, TimeUtil.computeStartOfNextSecond(negative));
    }

    @Test
    public void testComputeStartOfNextMinute_basicAndEdgeCases() {
        // ----- typical case -------------------------------------------------
        long now = 1609459205678L; // 2021‑01‑01 00:00:05.678 UTC
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));

        // ----- exactly on minute boundary -----------------------------------
        long onBoundary = 1609459260000L; // 2021‑01‑01 00:01:00.000
        assertEquals(onBoundary + 60_000, TimeUtil.computeStartOfNextMinute(onBoundary));

        // ----- end‑of‑hour transition ----------------------------------------
        long endOfHour = 1609459199999L; // 2020‑12‑31 23:59:59.999 UTC
        cal.setTime(new Date(endOfHour));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        long expectedEoH = cal.getTimeInMillis();
        assertEquals(expectedEoH, TimeUtil.computeStartOfNextMinute(endOfHour));
    }

    @Test
    public void testComputeStartOfNextHour_basicAndEdgeCases() {
        // ----- typical case -------------------------------------------------
        long now = 1609459234567L; // 2021‑01‑01 00:00:34.567 UTC
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.add(Calendar.HOUR, 1);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));

        // ----- exactly on hour boundary -------------------------------------
        long onBoundary = 1609459200000L; // 2021‑01‑01 00:00:00.000 UTC
        assertEquals(onBoundary + 3_600_000, TimeUtil.computeStartOfNextHour(onBoundary));

        // ----- end‑of‑day transition -----------------------------------------
        long endOfDay = 1609459199999L; // 2020‑12‑31 23:59:59.999 UTC
        cal.setTime(new Date(endOfDay));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.add(Calendar.HOUR, 1);
        long expectedEoD = cal.getTimeInMillis();
        assertEquals(expectedEoD, TimeUtil.computeStartOfNextHour(endOfDay));
    }

    @Test
    public void testComputeStartOfNextDay_basicAndEdgeCases() {
        // ----- typical case -------------------------------------------------
        long now = 1609459201234L; // 2021‑01‑01 00:00:01.234 UTC
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));

        // ----- exact midnight ------------------------------------------------
        long midnight = 1609459200000L; // 2021‑01‑01 00:00:00.000 UTC
        cal.setTimeInMillis(midnight);
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        long expectedMidnight = cal.getTimeInMillis();
        assertEquals(expectedMidnight, TimeUtil.computeStartOfNextDay(midnight));

        // ----- year‑change (Dec 31 23:59:59.999) -----------------------------
        Calendar yc = Calendar.getInstance();
        yc.set(2020, Calendar.DECEMBER, 31, 23, 59, 59);
        yc.set(Calendar.MILLISECOND, 999);
        long endOfYear = yc.getTimeInMillis();
        yc.add(Calendar.DAY_OF_MONTH, 1);
        yc.set(Calendar.MILLISECOND, 0);
        yc.set(Calendar.SECOND, 0);
        yc.set(Calendar.MINUTE, 0);
        yc.set(Calendar.HOUR_OF_DAY, 0);
        long expectedYc = yc.getTimeInMillis();
        assertEquals(expectedYc, TimeUtil.computeStartOfNextDay(endOfYear));
    }

    @Test
    public void testComputeStartOfNextWeek_basicAndEdgeCases() {
        // With US locale the first day of week is Sunday.
        // Choose a Wednesday (2021‑03‑10) and verify the next week starts on the
        // following Sunday (2021‑03‑14 00:00:00.000 UTC).

        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 10, 12, 34, 56); // Wednesday
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        // Build expected result using the same algorithm that TimeUtil employs.
        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTime(new Date(now));
        expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek()); // Sunday
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = expectedCal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));

        // ----- exact first‑day‑of‑week boundary (Sunday midnight) -------------
        Calendar sundayMidnight = Calendar.getInstance();
        sundayMidnight.set(2021, Calendar.MARCH, 7, 0, 0, 0);
        sundayMidnight.set(Calendar.MILLISECOND, 0);
        long sundayNow = sundayMidnight.getTimeInMillis();

        // The next week should start on the following Sunday (2021‑03‑14)
        expectedCal.setTime(new Date(sundayNow));
        expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek());
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
        long expectedNext = expectedCal.getTimeInMillis();

        assertEquals(expectedNext, TimeUtil.computeStartOfNextWeek(sundayNow));
    }

    @Test
    public void testComputeStartOfNextMonth_basicAndEdgeCases() {
        // ----- typical case -------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.JANUARY, 15, 10, 20, 30);
        cal.set(Calendar.MILLISECOND, 400);
        long now = cal.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTime(new Date(now));
        expectedCal.set(Calendar.DATE, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.MONTH, 1);
        long expected = expectedCal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));

        // ----- month‑end (January 31) ----------------------------------------
        Calendar jan31 = Calendar.getInstance();
        jan31.set(2020, Calendar.JANUARY, 31, 23, 59, 59);
        jan31.set(Calendar.MILLISECOND, 999);
        long jan31Now = jan31.getTimeInMillis();

        expectedCal.setTime(new Date(jan31Now));
        expectedCal.set(Calendar.DATE, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.MONTH, 1);
        long expectedFeb = expectedCal.getTimeInMillis();

        assertEquals(expectedFeb, TimeUtil.computeStartOfNextMonth(jan31Now));

        // ----- year‑change (December 31) ------------------------------------
        Calendar dec31 = Calendar.getInstance();
        dec31.set(2020, Calendar.DECEMBER, 31, 12, 0, 0);
        dec31.set(Calendar.MILLISECOND, 0);
        long dec31Now = dec31.getTimeInMillis();

        expectedCal.setTime(new Date(dec31Now));
        expectedCal.set(Calendar.DATE, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.MONTH, 1);
        long expectedJan2021 = expectedCal.getTimeInMillis();

        assertEquals(expectedJan2021, TimeUtil.computeStartOfNextMonth(dec31Now));
    }

    /* ---------------------------------------------------------------------- */
    /*  EDGE / EXCEPTION SCENARIOS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLargeTimestampDoesNotThrow() {
        // Long.MAX_VALUE is far beyond the range that java.util.Date can represent,
        // but the method should still complete without throwing an exception.
        // The exact numeric result is unspecified; we only assert that a long is
        // returned and that no RuntimeException propagates.
        long huge = Long.MAX_VALUE - 1_000; // a value close to the limit
        try {
            long result = TimeUtil.computeStartOfNextSecond(huge);
            // The result must be a finite long (not NaN – not applicable for primitives)
            assertTrue("Result should be a finite long", result != 0L || huge == 0L);
        } catch (Exception e) {
            fail("Method should not throw for very large timestamps, but threw: " + e);
        }
    }

    @Test
    public void testNegativeTimestampsAllMethods() {
        long negative = -1L; // just before epoch
        // Each method should return a long and not throw.
        assertNotNull(TimeUtil.computeStartOfNextSecond(negative));
        assertNotNull(TimeUtil.computeStartOfNextMinute(negative));
        assertNotNull(TimeUtil.computeStartOfNextHour(negative));
        assertNotNull(TimeUtil.computeStartOfNextDay(negative));
        assertNotNull(TimeUtil.computeStartOfNextWeek(negative));
        assertNotNull(TimeUtil.computeStartOfNextMonth(negative));
    }
}
