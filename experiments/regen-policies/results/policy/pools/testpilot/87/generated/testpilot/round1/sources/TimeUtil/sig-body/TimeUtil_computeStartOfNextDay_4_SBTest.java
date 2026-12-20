package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.Date;

public class TimeUtil_computeStartOfNextDay_4_SBTest {

    @Test
    public void testComputeStartOfNextDay() {
        // Preserve the original default time zone
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Force UTC to make the test deterministic
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // Build a known instant: 2023‑03‑10 15:30:45.123 UTC
            Calendar cal = Calendar.getInstance(utc);
            cal.set(Calendar.YEAR, 2023);
            cal.set(Calendar.MONTH, Calendar.MARCH); // month is zero‑based
            cal.set(Calendar.DAY_OF_MONTH, 10);
            cal.set(Calendar.HOUR_OF_DAY, 15);
            cal.set(Calendar.MINUTE, 30);
            cal.set(Calendar.SECOND, 45);
            cal.set(Calendar.MILLISECOND, 123);
            long now = cal.getTimeInMillis();

            // Expected start of the next day: 2023‑03‑11 00:00:00.000 UTC
            cal.set(Calendar.YEAR, 2023);
            cal.set(Calendar.MONTH, Calendar.MARCH);
            cal.set(Calendar.DAY_OF_MONTH, 11);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long expected = cal.getTimeInMillis();

            long actual = TimeUtil.computeStartOfNextDay(now);

            assertEquals("The computed start of next day should match the expected value",
                    expected, actual);
        } finally {
            // Restore the original time zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
