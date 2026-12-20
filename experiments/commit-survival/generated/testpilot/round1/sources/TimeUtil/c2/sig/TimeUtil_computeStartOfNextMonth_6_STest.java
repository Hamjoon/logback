package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextMonth(long)}.
 * The test runs with the default time‑zone forced to UTC to make the
 * expected values deterministic regardless of the environment in which the
 * tests are executed.
 */
public class TimeUtil_computeStartOfNextMonth_6_STest {

    @Test
    public void testComputeStartOfNextMonth() {
        // Preserve the original default time‑zone and restore it after the test.
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // -----------------------------------------------------------------
            // Scenario 1: a regular month (January → February)
            // -----------------------------------------------------------------
            Calendar calNow = Calendar.getInstance(utc);
            calNow.set(2023, Calendar.JANUARY, 15, 13, 45, 30);
            calNow.set(Calendar.MILLISECOND, 123);
            long now = calNow.getTimeInMillis();

            long actual = TimeUtil.computeStartOfNextMonth(now);

            // Expected: 2023‑02‑01 00:00:00.000 UTC
            Calendar calExpected = Calendar.getInstance(utc);
            calExpected.set(2023, Calendar.FEBRUARY, 1, 0, 0, 0);
            calExpected.set(Calendar.MILLISECOND, 0);
            long expected = calExpected.getTimeInMillis();

            assertEquals("Start of next month for a mid‑January date is incorrect", expected, actual);

            // -----------------------------------------------------------------
            // Scenario 2: December → January of the next year (leap‑year safe)
            // -----------------------------------------------------------------
            calNow.clear();
            calNow.set(2024, Calendar.DECEMBER, 31, 23, 59, 59);
            calNow.set(Calendar.MILLISECOND, 999);
            now = calNow.getTimeInMillis();

            actual = TimeUtil.computeStartOfNextMonth(now);

            // Expected: 2025‑01‑01 00:00:00.000 UTC
            calExpected.clear();
            calExpected.set(2025, Calendar.JANUARY, 1, 0, 0, 0);
            calExpected.set(Calendar.MILLISECOND, 0);
            expected = calExpected.getTimeInMillis();

            assertEquals("Start of next month for a late‑December date is incorrect", expected, actual);
        } finally {
            // Restore the original default time‑zone so other tests are not affected.
            TimeZone.setDefault(originalTZ);
        }
    }
}
