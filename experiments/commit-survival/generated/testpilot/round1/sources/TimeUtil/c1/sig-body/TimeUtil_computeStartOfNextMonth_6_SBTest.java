package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextMonth_6_SBTest {

    @Test
    public void testComputeStartOfNextMonth() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // ---------- Case 1: a regular mid‑month date ----------
            Calendar cal = Calendar.getInstance(utc);
            cal.set(2023, Calendar.JANUARY, 15, 13, 45, 30);
            cal.set(Calendar.MILLISECOND, 0);
            long now = cal.getTimeInMillis();

            long actual = TimeUtil.computeStartOfNextMonth(now);

            Calendar expectedCal = Calendar.getInstance(utc);
            expectedCal.set(2023, Calendar.FEBRUARY, 1, 0, 0, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            long expected = expectedCal.getTimeInMillis();

            assertEquals("Start of next month for 2023‑01‑15", expected, actual);

            // ---------- Case 2: end of year (December → January) ----------
            cal.clear();
            cal.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
            cal.set(Calendar.MILLISECOND, 999);
            now = cal.getTimeInMillis();

            actual = TimeUtil.computeStartOfNextMonth(now);

            expectedCal.clear();
            expectedCal.set(2023, Calendar.JANUARY, 1, 0, 0, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            expected = expectedCal.getTimeInMillis();

            assertEquals("Start of next month for 2022‑12‑31", expected, actual);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
