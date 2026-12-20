package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_periodBarriersCrossed_5_SBTest {

    @Test
    public void testPeriodBarriersCrossed() throws Exception {
        // --------------------------------------------------------------------
        // Helper to create a RollingCalendar instance with a given periodicity
        // --------------------------------------------------------------------
        RollingCalendar rc = new RollingCalendar(); // default ctor exists in Logback
        // make it a proper ContextAwareBase (required by some internal logic)
        rc.setContext(new ContextAwareBase() {});

        // --------------------------------------------------------------------
        // Set the time zone to GMT to avoid daylight‑saving surprises
        // --------------------------------------------------------------------
        Field tzField = RollingCalendar.class.getDeclaredField("timeZone");
        tzField.setAccessible(true);
        tzField.set(rc, TimeZone.getTimeZone("GMT"));

        // --------------------------------------------------------------------
        // 1) Test TOP_OF_HOUR – three hour boundaries should be crossed
        // --------------------------------------------------------------------
        Field periodField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodField.setAccessible(true);
        periodField.set(rc, RollingCalendar.PeriodicityType.TOP_OF_HOUR);

        long startHour = toMillis(2023, Calendar.JANUARY, 1, 1, 15, 0);
        long endHour   = toMillis(2023, Calendar.JANUARY, 1, 4, 45, 0);
        // start floored -> 01:00, end floored -> 04:00, diff = 3 hours
        assertEquals(3L, rc.periodBarriersCrossed(startHour, endHour));

        // --------------------------------------------------------------------
        // 2) Test TOP_OF_DAY – two day boundaries should be crossed
        // --------------------------------------------------------------------
        periodField.set(rc, RollingCalendar.PeriodicityType.TOP_OF_DAY);
        long startDay = toMillis(2023, Calendar.MARCH, 10, 10, 0, 0);
        long endDay   = toMillis(2023, Calendar.MARCH, 12, 9, 0, 0);
        // start floored -> Mar 10 00:00, end floored -> Mar 12 00:00, diff = 2 days
        assertEquals(2L, rc.periodBarriersCrossed(startDay, endDay));

        // --------------------------------------------------------------------
        // 3) Test TOP_OF_MONTH – two month boundaries should be crossed
        // --------------------------------------------------------------------
        periodField.set(rc, RollingCalendar.PeriodicityType.TOP_OF_MONTH);
        long startMonth = toMillis(2023, Calendar.JANUARY, 15, 0, 0, 0);
        long endMonth   = toMillis(2023, Calendar.MARCH, 10, 0, 0, 0);
        // start floored -> Jan 1, end floored -> Mar 1, months crossed = 2
        assertEquals(2L, rc.periodBarriersCrossed(startMonth, endMonth));

        // --------------------------------------------------------------------
        // 4) Verify that an illegal argument (start > end) throws
        // --------------------------------------------------------------------
        try {
            rc.periodBarriersCrossed(endMonth, startMonth);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /**
     * Utility to build a millisecond epoch value in the configured GMT zone.
     */
    private static long toMillis(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        return cal.getTimeInMillis();
    }
}
