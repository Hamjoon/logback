package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextDay_4_SBTest {

    @Test
    public void testComputeStartOfNextDay() {
        // Fixed instant: 2023‑03‑14 15:30:45.123 UTC
        Calendar nowCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        nowCal.set(2023, Calendar.MARCH, 14, 15, 30, 45);
        nowCal.set(Calendar.MILLISECOND, 123);
        long now = nowCal.getTimeInMillis();

        // Expected start of the next day: 2023‑03‑15 00:00:00.000 UTC
        Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCal.set(2023, Calendar.MARCH, 15, 0, 0, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals("The computed start of next day should match the expected midnight UTC", expected, actual);
    }
}
