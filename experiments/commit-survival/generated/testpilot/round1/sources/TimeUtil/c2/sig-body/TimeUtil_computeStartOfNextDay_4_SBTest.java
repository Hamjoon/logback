package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextDay_4_SBTest {

    @Test
    public void testComputeStartOfNextDay() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // A known instant: 2023‑03‑10 15:30:45.123 UTC
            Calendar cal = Calendar.getInstance(utc);
            cal.set(2023, Calendar.MARCH, 10, 15, 30, 45);
            cal.set(Calendar.MILLISECOND, 123);
            long now = cal.getTimeInMillis();

            // Call the method under test
            long actual = TimeUtil.computeStartOfNextDay(now);

            // Expected start of the next day: 2023‑03‑11 00:00:00.000 UTC
            cal.set(2023, Calendar.MARCH, 11, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long expected = cal.getTimeInMillis();

            assertEquals("computeStartOfNextDay should return midnight of the following day",
                         expected, actual);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
