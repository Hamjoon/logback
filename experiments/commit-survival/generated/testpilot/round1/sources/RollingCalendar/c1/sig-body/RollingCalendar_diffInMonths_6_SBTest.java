package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

public class RollingCalendar_diffInMonths_6_SBTest {

    @Test
    public void testDiffInMonths() {
        // Helper to create a Calendar at midnight of a given date
        Calendar makeCal = Calendar.getInstance();
        makeCal.set(Calendar.MILLISECOND, 0);
        makeCal.set(Calendar.SECOND, 0);
        makeCal.set(Calendar.MINUTE, 0);
        makeCal.set(Calendar.HOUR_OF_DAY, 0);

        // 1. Same month & year -> diff = 0
        Calendar c1 = (Calendar) makeCal.clone();
        c1.set(2022, Calendar.JUNE, 15);
        Calendar c2 = (Calendar) makeCal.clone();
        c2.set(2022, Calendar.JUNE, 30);
        assertEquals(0, RollingCalendar.diffInMonths(c1.getTimeInMillis(), c2.getTimeInMillis()));

        // 2. Different months, same year -> diff = 2 (April to June)
        Calendar c3 = (Calendar) makeCal.clone();
        c3.set(2022, Calendar.APRIL, 1);
        Calendar c4 = (Calendar) makeCal.clone();
        c4.set(2022, Calendar.JUNE, 1);
        assertEquals(2, RollingCalendar.diffInMonths(c3.getTimeInMillis(), c4.getTimeInMillis()));

        // 3. Different years and months -> diff = 14 (Jan 2020 to Mar 2021)
        Calendar start = (Calendar) makeCal.clone();
        start.set(2020, Calendar.JANUARY, 15);
        Calendar end = (Calendar) makeCal.clone();
        end.set(2021, Calendar.MARCH, 10);
        assertEquals(14, RollingCalendar.diffInMonths(start.getTimeInMillis(), end.getTimeInMillis()));

        // 4. startTime > endTime should throw IllegalArgumentException
        try {
            RollingCalendar.diffInMonths(end.getTimeInMillis(), start.getTimeInMillis());
            fail("Expected IllegalArgumentException when startTime > endTime");
        } catch (IllegalArgumentException e) {
            assertEquals("startTime cannot be larger than endTime", e.getMessage());
        }
    }
}
