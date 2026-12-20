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
        // Use a fixed time zone to make the test deterministic.
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Helper to create a Calendar at midnight UTC for a given year, month (0‑based), day.
        java.util.function.BiFunction<Integer, Integer, Long> mkMillis = (yearMonth, day) -> {
            int year = yearMonth / 100;
            int month = (yearMonth % 100) - 1; // Calendar months are 0‑based
            Calendar cal = Calendar.getInstance(utc);
            cal.clear();
            cal.set(year, month, day, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        };

        // 1. Same month → diff = 0
        long start = mkMillis.apply(202301, 15); // 2023‑01‑15
        long end   = mkMillis.apply(202301, 30); // 2023‑01‑30
        assertEquals("Same month should yield 0", 0, RollingCalendar.diffInMonths(start, end));

        // 2. Next month same year → diff = 1
        start = mkMillis.apply(202301, 31); // 2023‑01‑31
        end   = mkMillis.apply(202302, 1);  // 2023‑02‑01
        assertEquals("Next month same year should yield 1", 1, RollingCalendar.diffInMonths(start, end));

        // 3. Several months forward within the same year → diff = 5
        start = mkMillis.apply(202303, 10); // 2023‑03‑10
        end   = mkMillis.apply(202308, 20); // 2023‑08‑20
        assertEquals("March to August should yield 5", 5, RollingCalendar.diffInMonths(start, end));

        // 4. Across year boundary → diff = 2 (Nov 2022 to Jan 2023)
        start = mkMillis.apply(202211, 5); // 2022‑11‑05
        end   = mkMillis.apply(202301, 5); // 2023‑01‑05
        assertEquals("Nov 2022 to Jan 2023 should yield 2", 2, RollingCalendar.diffInMonths(start, end));

        // 5. Large forward difference (2 years, 2 months) → diff = 26
        start = mkMillis.apply(202001, 1); // 2020‑01‑01
        end   = mkMillis.apply(202203, 15); // 2022‑03‑15
        assertEquals("Jan 2020 to Mar 2022 should yield 26", 26, RollingCalendar.diffInMonths(start, end));

        // 6. start > end → negative difference
        start = mkMillis.apply(202305, 10); // 2023‑05‑10
        end   = mkMillis.apply(202302, 10); // 2023‑02‑10
        assertEquals("Start after end should yield -3", -3, RollingCalendar.diffInMonths(start, end));
    }
}
