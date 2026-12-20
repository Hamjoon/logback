package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextMinute_2_SBTest {

    @Test
    public void testComputeStartOfNextMinute() {
        // Preserve the original default timezone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);
        try {
            // -----------------------------------------------------------------
            // 1) Typical timestamp: 2021‑01‑01 12:34:45.123 UTC
            // -----------------------------------------------------------------
            Calendar cal = Calendar.getInstance(utc);
            cal.set(2021, Calendar.JANUARY, 1, 12, 34, 45);
            cal.set(Calendar.MILLISECOND, 123);
            long now = cal.getTimeInMillis();

            long actual = TimeUtil.computeStartOfNextMinute(now);

            // Expected: 2021‑01‑01 12:35:00.000 UTC
            Calendar expectedCal = Calendar.getInstance(utc);
            expectedCal.setTime(new Date(now));
            expectedCal.set(Calendar.MILLISECOND, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.add(Calendar.MINUTE, 1);
            long expected = expectedCal.getTimeInMillis();

            assertEquals("Typical timestamp should round up to the start of the next minute",
                    expected, actual);

            // -----------------------------------------------------------------
            // 2) Exact minute boundary: 2021‑01‑01 12:34:00.000 UTC
            // -----------------------------------------------------------------
            cal.set(2021, Calendar.JANUARY, 1, 12, 34, 0);
            cal.set(Calendar.MILLISECOND, 0);
            now = cal.getTimeInMillis();

            actual = TimeUtil.computeStartOfNextMinute(now);

            // Expected: 2021‑01‑01 12:35:00.000 UTC
            expectedCal.setTime(new Date(now));
            expectedCal.set(Calendar.MILLISECOND, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.add(Calendar.MINUTE, 1);
            expected = expectedCal.getTimeInMillis();

            assertEquals("Exact minute boundary should advance to the next minute",
                    expected, actual);

            // -----------------------------------------------------------------
            // 3) One millisecond before the next minute: 12:34:59.999 UTC
            // -----------------------------------------------------------------
            cal.set(2021, Calendar.JANUARY, 1, 12, 34, 59);
            cal.set(Calendar.MILLISECOND, 999);
            now = cal.getTimeInMillis();

            actual = TimeUtil.computeStartOfNextMinute(now);

            // Expected: 2021‑01‑01 12:35:00.000 UTC
            expectedCal.setTime(new Date(now));
            expectedCal.set(Calendar.MILLISECOND, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.add(Calendar.MINUTE, 1);
            expected = expectedCal.getTimeInMillis();

            assertEquals("One millisecond before the next minute should still round to the start of that minute",
                    expected, actual);
        } finally {
            // Restore original timezone to avoid side‑effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}
