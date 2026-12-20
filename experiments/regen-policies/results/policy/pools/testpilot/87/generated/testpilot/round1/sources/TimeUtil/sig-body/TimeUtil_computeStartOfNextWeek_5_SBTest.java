package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextWeek_5_SBTest {

    @Test
    public void testComputeStartOfNextWeek() {
        // Use a fixed point in time (2023‑03‑15 10:30:00 UTC) for reproducibility
        long now = 1678881000000L; // 2023-03-15T10:30:00Z

        // Force UTC so the calculation is deterministic regardless of the host environment
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);
        try {
            long actual = TimeUtil.computeStartOfNextWeek(now);

            // Re‑create the algorithm used in TimeUtil to obtain the expected value
            Calendar cal = Calendar.getInstance(utc);
            cal.setTimeInMillis(now);
            cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long startOfCurrentWeek = cal.getTimeInMillis();
            long expected = startOfCurrentWeek + 7L * 24 * 60 * 60 * 1000; // plus one week

            // Verify the returned value matches the expected start of the next week
            assertEquals("The computed start of next week is incorrect.", expected, actual);

            // Additional sanity checks: the result must be at midnight (00:00:00.000)
            Calendar resultCal = Calendar.getInstance(utc);
            resultCal.setTimeInMillis(actual);
            assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
            assertEquals(0, resultCal.get(Calendar.MINUTE));
            assertEquals(0, resultCal.get(Calendar.SECOND));
            assertEquals(0, resultCal.get(Calendar.MILLISECOND));
        } finally {
            // Restore the original default time zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
