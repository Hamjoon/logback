package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.PeriodicityType;
import org.junit.Test;

import java.time.Instant;
import java.util.*;

import static org.junit.Assert.*;

public class RollingCalendarTest {

    /**
     * Helper ContextAwareBase that records the last info message.
     */
    private static class RecordingContextAware extends ContextAwareBase {
        private final List<String> messages = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            messages.add(msg);
        }

        public String getLastMessage() {
            return messages.isEmpty() ? null : messages.get(messages.size() - 1);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for computePeriodicityType (indirectly via constructor)        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputePeriodicity_Millisecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicity_Second() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicity_Minute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicity_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicity_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicity_Week() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicity_Month() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for isCollisionFree                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsCollisionFree_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        // TOP_OF_HOUR must be collision‑free
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // TOP_OF_DAY must be collision‑free
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfWeek_Collides() {
        // Pattern "ww" repeats each year → collision for week based checks
        RollingCalendar rc = new RollingCalendar("ww");
        // The computed periodicity is TOP_OF_WEEK
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
        // With "ww" we expect a collision, therefore the method must return false
        assertFalse(rc.isCollisionFree());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for printPeriodicity                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPrintPeriodicity_OutputsMessage() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss.SSS");
        RecordingContextAware ca = new RecordingContextAware();
        rc.printPeriodicity(ca);
        assertNotNull(ca.getLastMessage());
        assertTrue(ca.getLastMessage().contains("millisecond"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for periodBarriersCrossed                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPeriodBarriersCrossed_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long start = 0L;
        long end = 3 * CoreConstants.MILLIS_IN_ONE_HOUR; // 3 hours later
        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long start = 0L;
        long end = 2 * CoreConstants.MILLIS_IN_ONE_DAY; // 2 days later
        assertEquals(2L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        long start = 0L;
        long end = 3 * CoreConstants.MILLIS_IN_ONE_WEEK; // 3 weeks later
        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        // Jan 1 2020 -> Mar 1 2020 (2 months)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        cal.set(2020, Calendar.MARCH, 1, 0, 0, 0);
        long end = cal.getTimeInMillis();

        assertEquals(2L, rc.periodBarriersCrossed(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        rc.periodBarriersCrossed(1000L, 0L);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for diffInMonths                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDiffInMonths_SameYear() {
        Calendar c1 = Calendar.getInstance();
        c1.set(2021, Calendar.JANUARY, 15);
        Calendar c2 = Calendar.getInstance();
        c2.set(2021, Calendar.APRIL, 10);
        long diff = RollingCalendar.diffInMonths(c1.getTimeInMillis(), c2.getTimeInMillis());
        assertEquals(3, diff); // Jan->Feb->Mar->Apr = 3 month boundaries crossed
    }

    @Test
    public void testDiffInMonths_CrossYear() {
        Calendar c1 = Calendar.getInstance();
        c1.set(2020, Calendar.NOVEMBER, 30);
        Calendar c2 = Calendar.getInstance();
        c2.set(2021, Calendar.FEBRUARY, 1);
        long diff = RollingCalendar.diffInMonths(c1.getTimeInMillis(), c2.getTimeInMillis());
        assertEquals(3, diff); // Nov->Dec->Jan->Feb = 3
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        Calendar c1 = Calendar.getInstance();
        c1.set(2021, Calendar.MAY, 1);
        Calendar c2 = Calendar.getInstance();
        c2.set(2021, Calendar.APRIL, 1);
        RollingCalendar.diffInMonths(c1.getTimeInMillis(), c2.getTimeInMillis());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getEndOfNextNthPeriod & getNextTriggeringDate               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetEndOfNextNthPeriod_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm");
        Instant instant = Instant.ofEpochMilli(0L); // 1970‑01‑01 00:00:00 GMT
        // Next minute after epoch = 60,000 ms
        Instant expected = Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_MINUTE);
        assertEquals(expected, rc.getEndOfNextNthPeriod(instant, 1));
    }

    @Test
    public void testGetNextTriggeringDate_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        Instant instant = Instant.ofEpochMilli(0L);
        // Next top‑of‑hour = 1 hour
        Instant expected = Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_HOUR);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getStartOfCurrentPeriodWithGMTOffsetCorrection               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_OffsetOnly() {
        // Use a fixed timezone with a known offset (GMT+02:00)
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(0L, tz);
        // For epoch the start of period is 0, the method adds the raw offset (2 h)
        assertEquals(2 * CoreConstants.MILLIS_IN_ONE_HOUR, corrected);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_DaylightSaving() {
        // America/New_York has DST transitions; pick a date after the DST start
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // 2021‑07‑01 00:00:00 GMT (UTC) -> New York offset = -04:00 (DST)
        long utcMillis = Instant.parse("2021-07-01T00:00:00Z").toEpochMilli();
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(utcMillis, tz);
        // The corrected value should be utcMillis + offset (-4 h)
        long expected = utcMillis - 4 * CoreConstants.MILLIS_IN_ONE_HOUR;
        assertEquals(expected, corrected);
    }

}
