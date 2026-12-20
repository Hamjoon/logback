package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextMonth_6_SBTest {

    @Test
    public void testComputeStartOfNextMonth() {
        // Preserve the original default time zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // A known instant: 2023‑01‑15 13:45:30.000 UTC
            Calendar nowCal = Calendar.getInstance(utc);
            nowCal.set(2023, Calendar.JANUARY, 15, 13, 45, 30);
            nowCal.set(Calendar.MILLISECOND, 0);
            long now = nowCal.getTimeInMillis();

            // Call the method under test
            long actual = TimeUtil.computeStartOfNextMonth(now);

            // Expected instant: 2023‑02‑01 00:00:00.000 UTC
            Calendar expectedCal = Calendar.getInstance(utc);
            expectedCal.set(2023, Calendar.FEBRUARY, 1, 0, 0, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            long expected = expectedCal.getTimeInMillis();

            assertEquals("The computed start of next month should be the first millisecond of February 1, 2023 UTC",
                         expected, actual);
        } finally {
            // Restore the original default time zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
