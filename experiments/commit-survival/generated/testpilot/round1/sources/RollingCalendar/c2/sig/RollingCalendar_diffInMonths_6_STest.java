package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link RollingCalendar#diffInMonths(long, long)}.
 * The test covers:
 * <ul>
 *   <li>same month → 0</li>
 *   <li>multiple months within the same year → correct count</li>
 *   <li>cross‑year month calculation → correct count</li>
 * </ul>
 */
public class RollingCalendar_diffInMonths_6_STest {

    @Test
    public void testDiffInMonths() {
        // Use a fixed UTC time‑zone to avoid DST / locale side‑effects.
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Helper to create a timestamp for a given year, month (1‑based), day.
        java.util.function.BiFunction<Integer, Integer, Long> mkTimestamp = (yearMonth, day) -> {
            int year = yearMonth / 100;
            int month = yearMonth % 100; // 1‑based month
            Calendar cal = Calendar.getInstance(utc);
            cal.setLenient(false);
            cal.clear();
            cal.set(year, month - 1, day, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        };

        // 1. Same month – expect 0 months difference.
        long startSame = mkTimestamp.apply(202101, 15); // 2021‑01‑15
        long endSame   = mkTimestamp.apply(202101, 31); // 2021‑01‑31
        assertThat(RollingCalendar.diffInMonths(startSame, endSame), is(0));

        // 2. Two full months forward within the same year.
        long startFeb = mkTimestamp.apply(202101, 10); // 2021‑01‑10
        long endMar   = mkTimestamp.apply(202103, 05); // 2021‑03‑05
        // Jan → Feb → Mar = 2 months
        assertThat(RollingCalendar.diffInMonths(startFeb, endMar), is(2));

        // 3. Crossing a year boundary (Dec 2020 → Feb 2021).
        long startDec = mkTimestamp.apply(202012, 20); // 2020‑12‑20
        long endFeb   = mkTimestamp.apply(202102, 01); // 2021‑02‑01
        // Dec → Jan → Feb = 2 months
        assertThat(RollingCalendar.diffInMonths(startDec, endFeb), is(2));
    }
}
