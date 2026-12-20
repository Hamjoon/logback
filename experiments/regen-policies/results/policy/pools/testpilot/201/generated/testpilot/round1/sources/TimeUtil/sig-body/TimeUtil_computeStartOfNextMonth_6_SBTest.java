package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextMonth_6_SBTest {

    @Test
    public void testComputeStartOfNextMonth() {
        // Preserve original default timezone and restore it after the test
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Use UTC to make the test deterministic regardless of the host environment
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // ---------- Case 1: a typical mid‑month date ----------
            Calendar cal = Calendar.getInstance(utc);
            cal.set(2023, Calendar.JANUARY, 15, 13, 45, 30);
            cal.set(Calendar.MILLISECOND, 0);
            long now = cal.getTimeInMillis();

            // Expected value computed independently of TimeUtil
            Calendar expectedCal = Calendar.getInstance(utc);
            expectedCal.setTimeInMillis(now);
            expectedCal.set(Calendar.DATE, 1);
            expectedCal.set(Calendar.HOUR_OF_DAY, 0);
            expectedCal.set(Calendar.MINUTE, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            expectedCal.add(Calendar.MONTH, 1);
            long expected = expectedCal.getTimeInMillis();

            long actual = TimeUtil.computeStartOfNextMonth(now);
            assertEquals("Start of next month for a mid‑month timestamp is incorrect", expected, actual);

            // ---------- Case 2: end of year (December) ----------
            cal.clear();
            cal.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
            cal.set(Calendar.MILLISECOND, 999);
            now = cal.getTimeInMillis();

            expectedCal.clear();
            expectedCal.setTimeInMillis(now);
            expectedCal.set(Calendar.DATE, 1);
            expectedCal.set(Calendar.HOUR_OF_DAY, 0);
            expectedCal.set(Calendar.MINUTE, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            expectedCal.add(Calendar.MONTH, 1); // should roll over to January 2023
            expected = expectedCal.getTimeInMillis();

            actual = TimeUtil.computeStartOfNextMonth(now);
            assertEquals("Start of next month for a December timestamp is incorrect", expected, actual);
        } finally {
            // Restore the original timezone to avoid side effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}
