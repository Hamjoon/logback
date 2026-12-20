package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_periodBarriersCrossed_5_STest {

    @Test
    public void testPeriodBarriersCrossed() {
        // Use a UTC calendar to avoid daylight‑saving surprises
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);

        // Set start = 2023‑01‑01 10:00:00 UTC
        cal.set(2023, Calendar.JANUARY, 1, 10, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        // Set end = 2023‑01‑03 09:00:00 UTC
        cal.set(2023, Calendar.JANUARY, 3, 9, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long end = cal.getTimeInMillis();

        // RollingCalendar with a daily pattern ("yyyy-MM-dd")
        // The constructor only needs the date pattern; the default time zone is fine for this test.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // The interval crosses the midnight of 2023‑01‑02 and 2023‑01‑03 → 2 barriers
        long crossed = rc.periodBarriersCrossed(start, end);
        assertEquals("Expected two daily period barriers to be crossed", 2L, crossed);

        // Also verify that when start and end are on the same day, no barrier is crossed
        long sameDayEnd = start + 5 * 60 * 60 * 1000L; // 5 hours later, still Jan 1
        assertEquals("No barrier should be crossed within the same day", 0L,
                rc.periodBarriersCrossed(start, sameDayEnd));
    }
}
