package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

public class RollingCalendar_diffInMonths_6_SBTest {

    @Test
    public void testDiffInMonths() {
        // Helper to create a timestamp from year, month (0‑based), day
        java.util.function.BiFunction<Integer, Integer, Long> ts = (year, month) -> {
            Calendar cal = Calendar.getInstance();
            cal.setLenient(false);
            cal.clear();
            cal.set(year, month, 1, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        };

        // 1. Same month and year → diff = 0
        long start = ts.apply(2022, Calendar.MARCH);
        long end   = ts.apply(2022, Calendar.MARCH);
        assertEquals("Diff should be zero for identical months", 0,
                RollingCalendar.diffInMonths(start, end));

        // 2. Different months within same year
        start = ts.apply(2022, Calendar.JANUARY);   // Jan 2022
        end   = ts.apply(2022, Calendar.APRIL);    // Apr 2022
        assertEquals("Diff should be 3 months (Jan→Apr same year)", 3,
                RollingCalendar.diffInMonths(start, end));

        // 3. Across years
        start = ts.apply(2020, Calendar.JANUARY); // Jan 2020
        end   = ts.apply(2021, Calendar.APRIL);  // Apr 2021
        // (2021-2020)*12 + (3-0) = 12 + 3 = 15
        assertEquals("Diff should be 15 months across years", 15,
                RollingCalendar.diffInMonths(start, end));

        // 4. startTime > endTime should throw IllegalArgumentException
        long later = ts.apply(2023, Calendar.JUNE);
        long earlier = ts.apply(2022, Calendar.MAY);
        try {
            RollingCalendar.diffInMonths(later, earlier);
            fail("Expected IllegalArgumentException when startTime > endTime");
        } catch (IllegalArgumentException e) {
            // expected
            assertEquals("startTime cannot be larger than endTime", e.getMessage());
        }
    }
}
