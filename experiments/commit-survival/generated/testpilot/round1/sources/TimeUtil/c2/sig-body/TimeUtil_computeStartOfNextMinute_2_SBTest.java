package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextMinute_2_SBTest {

    @Test
    public void testComputeStartOfNextMinute() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalDefault = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // Build a known instant: 2021‑03‑14 01:59:30.500 UTC
            Calendar cal = Calendar.getInstance(utc);
            cal.set(2021, Calendar.MARCH, 14, 1, 59, 30);
            cal.set(Calendar.MILLISECOND, 500);
            long now = cal.getTimeInMillis();

            // Call the method under test
            long actual = TimeUtil.computeStartOfNextMinute(now);

            // Compute the expected start of the next minute: 2021‑03‑14 02:00:00.000 UTC
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            cal.add(Calendar.MINUTE, 1);
            long expected = cal.getTimeInMillis();

            assertEquals("The computed start of the next minute is incorrect.", expected, actual);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalDefault);
        }
    }
}
