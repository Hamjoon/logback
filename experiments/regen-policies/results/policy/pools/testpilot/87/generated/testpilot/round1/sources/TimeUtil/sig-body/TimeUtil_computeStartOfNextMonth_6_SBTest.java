package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextMonth(long)}.
 */
public class TimeUtil_computeStartOfNextMonth_6_SBTest {

    @Test
    public void testComputeStartOfNextMonth() {
        // Use UTC to avoid timezone‑related flakiness
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // -----------------------------------------------------------------
        // Scenario 1: a regular month (January -> February)
        // -----------------------------------------------------------------
        Calendar calNow1 = Calendar.getInstance(utc);
        calNow1.clear();
        calNow1.set(2023, Calendar.JANUARY, 15, 13, 45, 30); // 2023‑01‑15 13:45:30 UTC
        long now1 = calNow1.getTimeInMillis();

        Calendar calExpected1 = Calendar.getInstance(utc);
        calExpected1.clear();
        calExpected1.set(2023, Calendar.FEBRUARY, 1, 0, 0, 0); // 2023‑02‑01 00:00:00 UTC
        long expected1 = calExpected1.getTimeInMillis();

        long actual1 = TimeUtil.computeStartOfNextMonth(now1);
        assertEquals("Start of next month for a mid‑January date is incorrect", expected1, actual1);

        // -----------------------------------------------------------------
        // Scenario 2: year‑boundary (December -> January of next year)
        // -----------------------------------------------------------------
        Calendar calNow2 = Calendar.getInstance(utc);
        calNow2.clear();
        calNow2.set(2022, Calendar.DECEMBER, 20, 23, 59, 59); // 2022‑12‑20 23:59:59 UTC
        long now2 = calNow2.getTimeInMillis();

        Calendar calExpected2 = Calendar.getInstance(utc);
        calExpected2.clear();
        calExpected2.set(2023, Calendar.JANUARY, 1, 0, 0, 0); // 2023‑01‑01 00:00:00 UTC
        long expected2 = calExpected2.getTimeInMillis();

        long actual2 = TimeUtil.computeStartOfNextMonth(now2);
        assertEquals("Start of next month for a December date is incorrect", expected2, actual2);
    }
}
