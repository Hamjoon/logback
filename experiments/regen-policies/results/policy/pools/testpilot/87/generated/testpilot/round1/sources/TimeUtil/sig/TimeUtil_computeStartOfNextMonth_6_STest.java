package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextMonth(long)}.
 */
public class TimeUtil_computeStartOfNextMonth_6_STest {

    @Test
    public void testComputeStartOfNextMonth() {
        // Use UTC to make the test deterministic regardless of the host's default time‑zone.
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // -----------------------------------------------------------------
        // Case 1: a regular day in the middle of a month.
        //   Input : 2021‑03‑15 10:30:00.000 UTC
        //   Expect: 2021‑04‑01 00:00:00.000 UTC
        // -----------------------------------------------------------------
        Calendar cal = Calendar.getInstance(utc);
        cal.set(2021, Calendar.MARCH, 15, 10, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        cal.set(2021, Calendar.APRIL, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals("Start of next month for a mid‑month date is incorrect", expected, actual);

        // -----------------------------------------------------------------
        // Case 2: the very last millisecond of a year.
        //   Input : 2020‑12‑31 23:59:59.999 UTC
        //   Expect: 2021‑01‑01 00:00:00.000 UTC
        // -----------------------------------------------------------------
        cal.set(2020, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long nowYearEnd = cal.getTimeInMillis();

        cal.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedYearStart = cal.getTimeInMillis();

        long actualYearStart = TimeUtil.computeStartOfNextMonth(nowYearEnd);
        assertEquals("Start of next month for the last millisecond of the year is incorrect",
                expectedYearStart, actualYearStart);
    }
}
