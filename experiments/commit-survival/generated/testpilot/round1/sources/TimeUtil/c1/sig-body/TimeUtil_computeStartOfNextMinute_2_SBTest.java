package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextMinute_2_SBTest {

    @Test
    public void testComputeStartOfNextMinute() {
        // Use a fixed time zone to make the test deterministic
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // 2021-01-01 12:34:45.123 UTC
        Calendar cal = Calendar.getInstance(utc);
        cal.set(2021, Calendar.JANUARY, 1, 12, 34, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMinute(now);

        // Expected: 2021-01-01 12:35:00.000 UTC
        Calendar expectedCal = Calendar.getInstance(utc);
        expectedCal.set(2021, Calendar.JANUARY, 1, 12, 35, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        long expected = expectedCal.getTimeInMillis();

        assertEquals("The start of the next minute should be rounded up to the next whole minute",
                expected, actual);

        // Additional check: when the input is exactly on a minute boundary,
        // the result should be the start of the following minute.
        cal.set(2021, Calendar.JANUARY, 1, 12, 34, 0);
        cal.set(Calendar.MILLISECOND, 0);
        now = cal.getTimeInMillis();

        actual = TimeUtil.computeStartOfNextMinute(now);

        expectedCal.set(2021, Calendar.JANUARY, 1, 12, 35, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expected = expectedCal.getTimeInMillis();

        assertEquals("When already at a minute boundary, the next minute should be returned",
                expected, actual);
    }
}
