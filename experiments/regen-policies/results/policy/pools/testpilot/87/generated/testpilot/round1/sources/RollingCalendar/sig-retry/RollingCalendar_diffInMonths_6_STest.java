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

    /**
     * Creates a UTC {@link Calendar} instance set to the given date/time.
     */
    private static Calendar utcCalendar(int year, int month, int day) {
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setLenient(false);
        utc.set(year, month, day, 0, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        return utc;
    }

    @Test
    public void testDiffInMonthsPositive() {
        // 2022‑01‑15 00:00:00 UTC
        long jan15 = utcCalendar(2022, Calendar.JANUARY, 15).getTimeInMillis();

        // 2022‑01‑20 00:00:00 UTC (same month)
        long jan20 = utcCalendar(2022, Calendar.JANUARY, 20).getTimeInMillis();

        // 2022‑02‑01 00:00:00 UTC (next month)
        long feb1 = utcCalendar(2022, Calendar.FEBRUARY, 1).getTimeInMillis();

        // 2022‑02‑10 00:00:00 UTC (still next month)
        long feb10 = utcCalendar(2022, Calendar.FEBRUARY, 10).getTimeInMillis();

        // 2021‑12‑15 00:00:00 UTC (previous year)
        long dec15_2021 = utcCalendar(2021, Calendar.DECEMBER, 15).getTimeInMillis();

        // 2021‑12‑01 00:00:00 UTC (earlier month)
        long dec1_2021 = utcCalendar(2021, Calendar.DECEMBER, 1).getTimeInMillis();

        // 2022‑03‑01 00:00:00 UTC (later month)
        long mar1_2022 = utcCalendar(2022, Calendar.MARCH, 1).getTimeInMillis();

        // Same month – diff should be 0
        assertEquals(0, RollingCalendar.diffInMonths(jan15, jan20));

        // Adjacent months – diff should be 1
        assertEquals(1, RollingCalendar.diffInMonths(jan15, feb1));

        // Two‑month span across year boundary – diff should be 2
        assertEquals(2, RollingCalendar.diffInMonths(dec15_2021, feb10));

        // Larger forward span – diff should be 3
        assertEquals(3, RollingCalendar.diffInMonths(dec1_2021, mar1_2022));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonthsStartAfterEndThrows() {
        // 2022‑03‑01 00:00:00 UTC
        long mar1_2022 = utcCalendar(2022, Calendar.MARCH, 1).getTimeInMillis();

        // 2021‑12‑01 00:00:00 UTC
        long dec1_2021 = utcCalendar(2021, Calendar.DECEMBER, 1).getTimeInMillis();

        // This call should throw IllegalArgumentException because start > end
        RollingCalendar.diffInMonths(mar1_2022, dec1_2021);
    }
}
