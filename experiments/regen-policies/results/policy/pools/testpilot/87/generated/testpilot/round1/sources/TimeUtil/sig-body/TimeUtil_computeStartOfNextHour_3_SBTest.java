package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextHour_3_SBTest {

    @Test
    public void testComputeStartOfNextHour() {
        // Preserve the original default time zone
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Force UTC to make the test deterministic regardless of the environment
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // A fixed instant: 2021‑03‑15 10:23:45.123 UTC
            long now = 1615802625123L;

            // Expected value computed with the same algorithm that TimeUtil uses
            long expected = computeExpectedStartOfNextHour(now);

            // Actual value from the method under test
            long actual = TimeUtil.computeStartOfNextHour(now);

            // Verify that both values match
            assertEquals("The start of the next hour should be computed correctly", expected, actual);
        } finally {
            // Restore the original default time zone
            TimeZone.setDefault(originalTZ);
        }
    }

    /**
     * Replicates the algorithm from {@link TimeUtil#computeStartOfNextHour(long)}.
     * This helper is used only to obtain the expected value for the test.
     */
    private static long computeExpectedStartOfNextHour(long now) {
        Calendar cal = Calendar.getInstance(); // uses the current default time zone (UTC in the test)
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.add(Calendar.HOUR, 1);
        return cal.getTime().getTime();
    }
}
