package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Comprehensive unit tests for {@link TimeUtil}.
 *
 * The tests verify that each {@code computeStartOfNext*} method
 * returns the exact start instant of the next time unit, even when the
 * supplied {@code now} value lies just before a boundary, is exactly on a
 * boundary, or is a negative epoch value.
 *
 * The expected values are calculated independently from the implementation
 * using only {@link Calendar} (which is the same API used by {@code TimeUtil})
 * or plain arithmetic when it is safe to do so.
 */
public class TimeUtilTest {

    /**
     * Helper that creates a Calendar instance in the default time‑zone
     * with the given millisecond instant.
     */
    private Calendar calOf(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(millis));
        return cal;
    }

    @Test
    public void testComputeStartOfNextSecond_Basic() {
        // 1.234 seconds after epoch → next second start = 2 000 ms
        long now = 1_234L;
        long expected = ((now / 1000) + 1) * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextSecond_OnBoundary() {
        // exactly at a second boundary (2 000 ms) → next start = 3 000 ms
        long now = 2_000L;
        long expected = 3_000L;
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextSecond_NegativeTimestamp() {
        // -1 ms (just before epoch) → next second start = 0 ms
        long now = -1L;
        long expected = 0L;
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_Basic() {
        // 1 minute 23.456 seconds → next minute start = 2 00000 ms
        long now = 83_456L; // 1*60*1000 + 23*1000 + 456
        long expected = ((now / 60_000) + 1) * 60_000;
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextMinute_OnBoundary() {
        // exactly at minute boundary → next start = +60 000 ms
        long now = 5 * 60_000L; // 5 minutes
        long expected = now + 60_000L;
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextHour_Basic() {
        // 2 h 15 min 30.789 sec → next hour start = 3 h = 10 800 000 ms
        long now = (2L * 60 * 60 * 1000) + (15L * 60 * 1000) + (30L * 1000) + 789L;
        long expected = ((now / (60 * 60 * 1000)) + 1) * (60 * 60 * 1000);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextHour_OnBoundary() {
        // exactly at hour boundary → next start = +1 hour
        long now = 7 * 60 * 60 * 1000L; // 7:00:00.000
        long expected = now + 60 * 60 * 1000L;
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextDay_Basic() {
        // 2021‑03‑14 23:59:59.999 (just before midnight, DST transition in some zones)
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        long result = TimeUtil.computeStartOfNextDay(now);
        Calendar resultCal = calOf(result);

        // Expect next day at 00:00:00.000
        assertEquals(2021, resultCal.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, resultCal.get(Calendar.MONTH));
        assertEquals(15, resultCal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, resultCal.get(Calendar.MINUTE));
        assertEquals(0, resultCal.get(Calendar.SECOND));
        assertEquals(0, resultCal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextDay_EndOfMonth() {
        // 2021‑01‑31 22:30 → next day should be 2021‑02‑01 00:00
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.JANUARY, 31, 22, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long result = TimeUtil.computeStartOfNextDay(now);
        Calendar resultCal = calOf(result);

        assertEquals(2021, resultCal.get(Calendar.YEAR));
        assertEquals(Calendar.FEBRUARY, resultCal.get(Calendar.MONTH));
        assertEquals(1, resultCal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, resultCal.get(Calendar.MINUTE));
        assertEquals(0, resultCal.get(Calendar.SECOND));
        assertEquals(0, resultCal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextWeek_Basic() {
        // Choose a known date: 2021‑04‑07 (Wednesday)
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.APRIL, 7, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        long nextWeekStart = TimeUtil.computeStartOfNextWeek(now);
        Calendar nextCal = calOf(nextWeekStart);

        // Compute start of current week using the same rules as the implementation
        Calendar curWeek = Calendar.getInstance();
        curWeek.setTime(new Date(now));
        curWeek.set(Calendar.DAY_OF_WEEK, curWeek.getFirstDayOfWeek());
        curWeek.set(Calendar.HOUR_OF_DAY, 0);
        curWeek.set(Calendar.MINUTE, 0);
        curWeek.set(Calendar.SECOND, 0);
        curWeek.set(Calendar.MILLISECOND, 0);
        long curWeekStart = curWeek.getTimeInMillis();

        // Verify that the difference is exactly 7 days
        assertEquals(7L * 24 * 60 * 60 * 1000, nextWeekStart - curWeekStart);

        // Also verify that the returned instant indeed aligns on a week boundary
        assertEquals(curWeek.getFirstDayOfWeek(), nextCal.get(Calendar.DAY_OF_WEEK));
        assertEquals(0, nextCal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, nextCal.get(Calendar.MINUTE));
        assertEquals(0, nextCal.get(Calendar.SECOND));
        assertEquals(0, nextCal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextMonth_Basic() {
        // 2021‑12‑31 15:45 → next month should be 2022‑01‑01 00:00
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.DECEMBER, 31, 15, 45, 30);
        cal.set(Calendar.MILLISECOND, 500);
        long now = cal.getTimeInMillis();

        long result = TimeUtil.computeStartOfNextMonth(now);
        Calendar resultCal = calOf(result);

        assertEquals(2022, resultCal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, resultCal.get(Calendar.MONTH));
        assertEquals(1, resultCal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, resultCal.get(Calendar.MINUTE));
        assertEquals(0, resultCal.get(Calendar.SECOND));
        assertEquals(0, resultCal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextMonth_MiddleOfYear() {
        // 2022‑05‑15 → next month should be 2022‑06‑01
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MAY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long result = TimeUtil.computeStartOfNextMonth(now);
        Calendar resultCal = calOf(result);

        assertEquals(2022, resultCal.get(Calendar.YEAR));
        assertEquals(Calendar.JUNE, resultCal.get(Calendar.MONTH));
        assertEquals(1, resultCal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, resultCal.get(Calendar.MINUTE));
        assertEquals(0, resultCal.get(Calendar.SECOND));
        assertEquals(0, resultCal.get(Calendar.MILLISECOND));
    }
}
