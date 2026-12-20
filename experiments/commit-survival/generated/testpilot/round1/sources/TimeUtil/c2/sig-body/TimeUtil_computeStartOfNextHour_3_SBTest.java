package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextHour_3_SBTest {

    @Test
    public void testComputeStartOfNextHour() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // 1️⃣ A typical timestamp inside an hour: 2023‑01‑01 10:15:30.123 UTC
            Calendar cal = Calendar.getInstance(utc);
            cal.set(2023, Calendar.JANUARY, 1, 10, 15, 30);
            cal.set(Calendar.MILLISECOND, 123);
            long now = cal.getTimeInMillis();

            // Expected value – round down to the hour, then add one hour
            Calendar expectedCal = Calendar.getInstance(utc);
            expectedCal.setTimeInMillis(now);
            expectedCal.set(Calendar.MILLISECOND, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.set(Calendar.MINUTE, 0);
            expectedCal.add(Calendar.HOUR_OF_DAY, 1);
            long expected = expectedCal.getTimeInMillis();

            long actual = TimeUtil.computeStartOfNextHour(now);
            assertEquals("The computed start of the next hour should match the manual calculation", expected, actual);

            // 2️⃣ Edge case: timestamp exactly on the hour boundary
            cal.set(2023, Calendar.JANUARY, 1, 22, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            now = cal.getTimeInMillis();

            // Expected is now + 1 hour (i.e., 23:00)
            expected = now + 60L * 60L * 1000L; // one hour in milliseconds

            actual = TimeUtil.computeStartOfNextHour(now);
            assertEquals("When the input is exactly on the hour, the result should be one hour later", expected, actual);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
