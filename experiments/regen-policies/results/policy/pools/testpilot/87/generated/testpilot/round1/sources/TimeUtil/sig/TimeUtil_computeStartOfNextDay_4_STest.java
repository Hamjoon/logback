package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextDay(long)}.
 */
public class TimeUtil_computeStartOfNextDay_4_STest {

    @Test
    public void testComputeStartOfNextDay() {
        // Preserve the original default time zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);
        try {
            // ---- Scenario 1: a typical time during the day ----
            Calendar cal = new GregorianCalendar(utc);
            cal.set(2021, Calendar.JANUARY, 15, 10, 30, 45);
            cal.set(Calendar.MILLISECOND, 500);
            long now = cal.getTimeInMillis();

            long actual = TimeUtil.computeStartOfNextDay(now);

            // Expected: 2021‑01‑16 00:00:00.000 UTC
            Calendar expectedCal = new GregorianCalendar(utc);
            expectedCal.set(2021, Calendar.JANUARY, 16, 0, 0, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            long expected = expectedCal.getTimeInMillis();

            assertEquals("Start of next day for a mid‑day timestamp is incorrect", expected, actual);

            // ---- Scenario 2: timestamp exactly at midnight ----
            cal.clear();
            cal.set(2021, Calendar.FEBRUARY, 20, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long midnightNow = cal.getTimeInMillis();

            long actualMidnight = TimeUtil.computeStartOfNextDay(midnightNow);

            // Expected: next day's midnight (24 hours later)
            long expectedMidnight = midnightNow + 24L * 60 * 60 * 1000;
            assertEquals("Start of next day for a midnight timestamp should be 24 h later", expectedMidnight, actualMidnight);
        } finally {
            // Restore original time zone to avoid side effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}
