package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class RollingCalendar_diffInMonths_6_STest {

    @Test
    public void testDiffInMonths() {
        // Use UTC to avoid daylight‑saving side effects
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Helper to create a Calendar set to a specific year, month (0‑based), day
        Calendar cal = Calendar.getInstance(utc);
        cal.setLenient(false);

        // 1. Same month and year -> diff = 0
        cal.set(2022, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        cal.set(2022, Calendar.MARCH, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long end = cal.getTimeInMillis();

        assertEquals("Same month should yield 0", 0, RollingCalendar.diffInMonths(start, end));

        // 2. Next month, same year -> diff = 1
        cal.set(2022, Calendar.APRIL, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long nextMonth = cal.getTimeInMillis();

        assertEquals("Next month should yield 1", 1, RollingCalendar.diffInMonths(start, nextMonth));

        // 3. Across year boundary (Dec 2020 -> Jan 2021) -> diff = 1
        cal.set(2020, Calendar.DECEMBER, 31, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long dec2020 = cal.getTimeInMillis();

        cal.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long jan2021 = cal.getTimeInMillis();

        assertEquals("December to January across year should yield 1", 1,
                RollingCalendar.diffInMonths(dec2020, jan2021));

        // 4. Multiple months (Jan 2020 -> Apr 2021) -> diff = 15
        cal.set(2020, Calendar.JANUARY, 10, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long jan2020 = cal.getTimeInMillis();

        cal.set(2021, Calendar.APRIL, 20, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long apr2021 = cal.getTimeInMillis();

        assertEquals("Jan 2020 to Apr 2021 should yield 15", 15,
                RollingCalendar.diffInMonths(jan2020, apr2021));

        // 5. start > end should produce IllegalArgumentException
        try {
            RollingCalendar.diffInMonths(apr2021, jan2020);
            fail("Expected IllegalArgumentException when startTime > endTime");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
