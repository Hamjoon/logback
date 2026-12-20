package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.Locale;

/**
 * Tests for {@link RollingCalendar#periodBarriersCrossed(long, long)}.
 * The test uses a daily rolling period (date pattern "yyyy-MM-dd").
 */
public class RollingCalendar_periodBarriersCrossed_5_STest {

    @Test
    public void testPeriodBarriersCrossed() {
        // Create a RollingCalendar with a daily period.
        // The constructor that takes only the date pattern is the one provided by Logback.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // Ensure the calendar works in UTC – the same zone we use for the test data.
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Helper to get midnight UTC for a given year, month (0‑based), day.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);

        // Start: 2022‑01‑01 00:00:00 UTC
        cal.set(2022, Calendar.JANUARY, 1);
        long start = cal.getTimeInMillis();

        // End:   2022‑01‑03 00:00:00 UTC (exactly two days later)
        cal.set(2022, Calendar.JANUARY, 3);
        long end = cal.getTimeInMillis();

        // Two daily barriers (2022‑01‑02 00:00 and 2022‑01‑03 00:00) are crossed.
        long crossed = rc.periodBarriersCrossed(start, end);
        assertEquals("Two daily period barriers should be crossed", 2L, crossed);

        // Same instant – no barrier crossed.
        assertEquals("No barrier crossed when start == end", 0L,
                rc.periodBarriersCrossed(start, start));

        // Within the same day – still no barrier crossed.
        long laterSameDay = start + 12 * 60 * 60 * 1000L; // +12 hours
        assertEquals("No barrier crossed within the same period", 0L,
                rc.periodBarriersCrossed(start, laterSameDay));
    }
}
