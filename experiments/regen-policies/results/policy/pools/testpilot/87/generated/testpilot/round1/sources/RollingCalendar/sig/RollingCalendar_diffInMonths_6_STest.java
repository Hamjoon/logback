package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link RollingCalendar#diffInMonths(long, long)}.
 */
public class RollingCalendar_diffInMonths_6_STest {

    @Test
    public void testDiffInMonths() {
        // Helper to create a UTC calendar at midnight of a given date
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setLenient(false);

        // 2022‑01‑15 00:00:00 UTC
        utc.set(2022, Calendar.JANUARY, 15, 0, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long jan15 = utc.getTimeInMillis();

        // 2022‑01‑20 00:00:00 UTC (same month)
        utc.set(2022, Calendar.JANUARY, 20, 0, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long jan20 = utc.getTimeInMillis();

        // 2022‑02‑01 00:00:00 UTC (next month)
        utc.set(2022, Calendar.FEBRUARY, 1, 0, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long feb1 = utc.getTimeInMillis();

        // 2022‑02‑10 00:00:00 UTC (still next month)
        utc.set(2022, Calendar.FEBRUARY, 10, 0, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long feb10 = utc.getTimeInMillis();

        // 2021‑12‑15 00:00:00 UTC (previous year)
        utc.set(2021, Calendar.DECEMBER, 15, 0, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long dec15_2021 = utc.getTimeInMillis();

        // 2021‑12‑01 00:00:00 UTC (earlier month)
        utc.set(2021, Calendar.DECEMBER, 1, 0, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long dec1_2021 = utc.getTimeInMillis();

        // 2022‑03‑01 00:00:00 UTC (later month)
        utc.set(2022, Calendar.MARCH, 1, 0, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long mar1_2022 = utc.getTimeInMillis();

        // Same month – diff should be 0
        assertEquals(0, RollingCalendar.diffInMonths(jan15, jan20));

        // Adjacent months – diff should be 1
        assertEquals(1, RollingCalendar.diffInMonths(jan15, feb1));

        // Two‑month span across year boundary – diff should be 2
        assertEquals(2, RollingCalendar.diffInMonths(dec15_2021, feb10));

        // Negative difference (end before start) – diff should be -3
        assertEquals(-3, RollingCalendar.diffInMonths(mar1_2022, dec1_2021));
    }
}
