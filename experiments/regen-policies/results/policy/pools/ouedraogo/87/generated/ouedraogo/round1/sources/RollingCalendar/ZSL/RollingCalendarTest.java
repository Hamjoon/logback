package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.PeriodicityType;
import org.junit.Test;
import org.junit.Before;
import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RollingCalendarTest {

    /* --------------------------------------------------------------------- */
    /* Helper class to capture messages sent via ContextAwareBase.addInfo()   */
    /* --------------------------------------------------------------------- */
    private static class RecordingContextAware extends ContextAwareBase {
        private final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        public List<String> getInfos() {
            return infos;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test computePeriodicityType for all supported patterns                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPeriodicityTypeMillisecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testPeriodicityTypeSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void testPeriodicityTypeMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void testPeriodicityTypeHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
    }

    @Test
    public void testPeriodicityTypeDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void testPeriodicityTypeWeek() {
        // Week-year pattern – changes only when a new week starts
        RollingCalendar rc = new RollingCalendar("YYYY-'W'ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
    }

    @Test
    public void testPeriodicityTypeMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType());
    }

    @Test
    public void testPeriodicityTypeErroneousWhenPatternIsNull() {
        RollingCalendar rc = new RollingCalendar((String) null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    @Test
    public void testPeriodicityTypeErroneousWhenPatternIsConstant() {
        RollingCalendar rc = new RollingCalendar("'constant'");
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    /* --------------------------------------------------------------------- */
    /* Test isCollisionFree() for various periodicities                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCollisionFreeHourPatternIsNotCollisionFree() {
        // "hh" repeats every 12 hours – should cause a collision for TOP_OF_HOUR
        RollingCalendar rc = new RollingCalendar("hh");
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testCollisionFreeDayPatternIsNotCollisionFree_DayOfMonth() {
        // "dd" repeats every month (max 31 days) – collision for TOP_OF_DAY
        RollingCalendar rc = new RollingCalendar("dd");
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testCollisionFreeDayPatternIsNotCollisionFree_DayOfWeek() {
        // "EEE" repeats every week – collision for TOP_OF_DAY (7‑day check)
        RollingCalendar rc = new RollingCalendar("EEE");
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testCollisionFreeWeekPatternIsNotCollisionFree() {
        // "ww" repeats each year – collision for TOP_OF_WEEK
        RollingCalendar rc = new RollingCalendar("ww");
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testCollisionFreeMinuteIsAlwaysTrue() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm");
        assertTrue(rc.isCollisionFree());
    }

    /* --------------------------------------------------------------------- */
    /* Test printPeriodicity() – capture the info message                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPrintPeriodicityMessages() {
        RecordingContextAware ctx = new RecordingContextAware();

        RollingCalendar rcMilli = new RollingCalendar("yyyy-MM-dd-HH.mm.ss.SSS");
        rcMilli.printPeriodicity(ctx);
        assertThat(ctx.getInfos(), hasItem("Roll-over every millisecond."));

        ctx.getInfos().clear();
        RollingCalendar rcHour = new RollingCalendar("yyyy-MM-dd-HH");
        rcHour.printPeriodicity(ctx);
        assertThat(ctx.getInfos(), hasItem("Roll-over at the top of every hour."));

        ctx.getInfos().clear();
        RollingCalendar rcMonth = new RollingCalendar("yyyy-MM");
        rcMonth.printPeriodicity(ctx);
        assertThat(ctx.getInfos(), hasItem("Rollover at start of every month."));
    }

    /* --------------------------------------------------------------------- */
    /* Test periodBarriersCrossed() for several periodicities                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPeriodBarriersCrossedSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss");
        long barriers = rc.periodBarriersCrossed(0L, 3_000L); // 3 seconds
        assertEquals(3L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossedMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm");
        long barriers = rc.periodBarriersCrossed(0L, 3 * CoreConstants.MILLIS_IN_ONE_MINUTE);
        assertEquals(3L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossedHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long barriers = rc.periodBarriersCrossed(0L, 5 * CoreConstants.MILLIS_IN_ONE_HOUR);
        assertEquals(5L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossedDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long barriers = rc.periodBarriersCrossed(0L, 2 * CoreConstants.MILLIS_IN_ONE_DAY);
        assertEquals(2L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossedWeek() {
        RollingCalendar rc = new RollingCalendar("YYYY-'W'ww");
        long barriers = rc.periodBarriersCrossed(0L, 3 * CoreConstants.MILLIS_IN_ONE_WEEK);
        assertEquals(3L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossedMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        // From 2020‑01‑15 to 2020‑04‑10 -> 3 months difference (Jan->Feb, Feb->Mar, Mar->Apr)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        long start = cal.getTimeInMillis();
        cal.set(2020, Calendar.APRIL, 10, 0, 0, 0);
        long end = cal.getTimeInMillis();

        long barriers = rc.periodBarriersCrossed(start, end);
        assertEquals(3L, barriers);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossedStartAfterEndThrows() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        rc.periodBarriersCrossed(10_000L, 5_000L);
    }

    /* --------------------------------------------------------------------- */
    /* Test diffInMonths static helper                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDiffInMonths() {
        Calendar startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        startCal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        long start = startCal.getTimeInMillis();

        Calendar endCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        endCal.set(2021, Calendar.APRIL, 10, 0, 0, 0);
        endCal.set(Calendar.MILLISECOND, 0);
        long end = endCal.getTimeInMillis();

        int months = RollingCalendar.diffInMonths(start, end);
        // (2021-2020)*12 + (APRIL - JANUARY) = 12 + 3 = 15
        assertEquals(15, months);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonthsStartAfterEndThrows() {
        RollingCalendar.diffInMonths(2_000L, 1_000L);
    }

    /* --------------------------------------------------------------------- */
    /* Test getEndOfNextNthPeriod / getNextTriggeringDate                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetEndOfNextNthPeriodHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        Instant nextHour = rc.getEndOfNextNthPeriod(Instant.ofEpochMilli(0L), 1);
        assertEquals(Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_HOUR), nextHour);
    }

    @Test
    public void testGetNextTriggeringDateMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm");
        // epoch -> start of next minute is 60,000 ms
        Instant next = rc.getNextTriggeringDate(Instant.ofEpochMilli(0L));
        assertEquals(Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_MINUTE), next);
    }

    /* --------------------------------------------------------------------- */
    /* Test getStartOfCurrentPeriodWithGMTOffsetCorrection (GMT case)       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartOfCurrentPeriodWithGMTOffsetCorrection_GMT() {
        TimeZone gmt = TimeZone.getTimeZone("GMT");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", gmt, Locale.US);
        // pick a timestamp 2021‑03‑15 12:34:56 GMT
        Calendar cal = Calendar.getInstance(gmt);
        cal.set(2021, Calendar.MARCH, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        long ts = cal.getTimeInMillis();

        long startOfDay = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(ts, gmt);
        // Expect midnight UTC of the same day
        cal.set(2021, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, startOfDay);
    }

    /* --------------------------------------------------------------------- */
    /* Test getStartOfCurrentPeriodWithGMTOffsetCorrection for non‑GMT tz   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartOfCurrentPeriodWithGMTOffsetCorrection_NewYork() {
        TimeZone newYork = TimeZone.getTimeZone("America/New_York");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", newYork, Locale.US);
        // Choose a date that is definitely in standard time (no DST) – 2021‑01‑15 12:00 UTC
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.set(2021, Calendar.JANUARY, 15, 12, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        long utcMillis = utcCal.getTimeInMillis();

        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(utcMillis, newYork);

        // New York offset on 2021‑01‑15 is -05:00 (‑5 h)
        // The start of the day in New York (midnight local) corresponds to 05:00 UTC.
        // The method adds the offset (‑5 h) to the UTC‑midnight instant, yielding 05:00 UTC.
        Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCal.set(2021, Calendar.JANUARY, 15, 5, 0, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        long expected = expectedCal.getTimeInMillis();

        assertEquals(expected, start);
    }

    /* --------------------------------------------------------------------- */
    /* Verify that the constructor with explicit TimeZone/Locale works        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorWithTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("GMT+2");
        Locale locale = Locale.FRANCE;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", tz, locale);
        assertEquals(tz, rc.getTimeZone());
        assertEquals(locale, rc.getLocale());
        // The pattern still yields TOP_OF_HOUR
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
    }
}
