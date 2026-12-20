package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextHour(long)}.
 */
public class TimeUtil_computeStartOfNextHour_3_SBTest {

    @Test
    public void testComputeStartOfNextHour() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // A fixed instant: 2021‑03‑15T10:23:45.123Z
            long now = 1615802625123L;

            // Compute the expected value using the same algorithm as the method under test
            Calendar cal = Calendar.getInstance(utc);
            cal.setTimeInMillis(now);
            cal.set(Calendar.MILLISECOND, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.add(Calendar.HOUR, 1);
            long expected = cal.getTimeInMillis();

            // Invoke the method under test
            long actual = TimeUtil.computeStartOfNextHour(now);

            // Verify that the result matches the expected start of the next hour
            assertEquals("The computed start of the next hour is incorrect.", expected, actual);
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}
