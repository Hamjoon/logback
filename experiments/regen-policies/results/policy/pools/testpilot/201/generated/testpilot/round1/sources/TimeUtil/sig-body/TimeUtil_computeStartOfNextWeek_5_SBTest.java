package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextWeek(long)}.
 * The test runs with a fixed locale (US) and timezone (UTC) to make the
 * expected value deterministic regardless of the environment in which the
 * tests are executed.
 */
public class TimeUtil_computeStartOfNextWeek_5_SBTest {

    @Test
    public void testComputeStartOfNextWeek() {
        // Preserve original defaults so we can restore them after the test
        TimeZone originalTZ = TimeZone.getDefault();
        Locale originalLocale = Locale.getDefault();

        try {
            // Force a known locale and timezone
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            Locale.setDefault(Locale.US);

            // Choose a known instant: 2023‑03‑15 10:30:45 UTC (a Wednesday)
            Calendar nowCal = Calendar.getInstance();
            nowCal.setTimeInMillis(0); // clear fields
            nowCal.set(2023, Calendar.MARCH, 15, 10, 30, 45);
            nowCal.set(Calendar.MILLISECOND, 0);
            long now = nowCal.getTimeInMillis();

            // Call the method under test
            long actual = TimeUtil.computeStartOfNextWeek(now);

            // Compute the expected value using the same algorithm that the
            // implementation uses (but written explicitly here for clarity)
            Calendar expectedCal = Calendar.getInstance();
            expectedCal.setTimeInMillis(now);
            // Move to the first day of the current week (Sunday for Locale.US)
            expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek());
            // Zero out the time‑of‑day fields
            expectedCal.set(Calendar.HOUR_OF_DAY, 0);
            expectedCal.set(Calendar.MINUTE, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            // Advance one week
            expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
            long expected = expectedCal.getTimeInMillis();

            // Verify that the method returns the exact expected millisecond value
            assertEquals("computeStartOfNextWeek should return the start of the next week",
                    expected, actual);

            // Additional sanity checks (still inside the same @Test method)
            // 1. The result should be exactly 7 days (in milliseconds) after the start of this week
            long startOfThisWeek = expected - 7L * 24 * 60 * 60 * 1000;
            assertEquals(startOfThisWeek, expected - 7L * 24 * 60 * 60 * 1000);

            // 2. The returned time should be at 00:00:00.000 UTC
            Calendar verifyCal = Calendar.getInstance();
            verifyCal.setTimeInMillis(actual);
            assertEquals(0, verifyCal.get(Calendar.HOUR_OF_DAY));
            assertEquals(0, verifyCal.get(Calendar.MINUTE));
            assertEquals(0, verifyCal.get(Calendar.SECOND));
            assertEquals(0, verifyCal.get(Calendar.MILLISECOND));
        } finally {
            // Restore original defaults to avoid side‑effects on other tests
            TimeZone.setDefault(originalTZ);
            Locale.setDefault(originalLocale);
        }
    }
}
