package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextDay(long)}.
 */
public class TimeUtil_computeStartOfNextDay_4_STest {

    @Test
    public void testComputeStartOfNextDay() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalDefault = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // -----------------------------------------------------------------
            // 1) Typical moment inside a day
            // -----------------------------------------------------------------
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.set(2021, Calendar.JANUARY, 1, 12, 34, 56);
            cal.set(Calendar.MILLISECOND, 789);
            long now = cal.getTimeInMillis(); // 2021‑01‑01T12:34:56.789Z

            // Expected start of the next day: 2021‑01‑02T00:00:00.000Z
            Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            expectedCal.set(2021, Calendar.JANUARY, 2, 0, 0, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            long expectedStartOfNextDay = expectedCal.getTimeInMillis();

            long actualStartOfNextDay = TimeUtil.computeStartOfNextDay(now);
            assertEquals("Start of next day should be midnight of the following day",
                    expectedStartOfNextDay, actualStartOfNextDay);

            // -----------------------------------------------------------------
            // 2) Exact midnight – the method should return the next midnight
            // -----------------------------------------------------------------
            cal.set(2021, Calendar.JANUARY, 2, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long midnightNow = cal.getTimeInMillis(); // 2021‑01‑02T00:00:00.000Z

            long expectedNextMidnight = midnightNow + 24L * 60 * 60 * 1000; // +1 day
            long actualNextMidnight = TimeUtil.computeStartOfNextDay(midnightNow);
            assertEquals("When given a midnight timestamp, the next start of day should be 24 h later",
                    expectedNextMidnight, actualNextMidnight);

        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests
            TimeZone.setDefault(originalDefault);
        }
    }
}
