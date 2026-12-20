package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextWeek(long)}.
 * The test fixes the default {@link TimeZone} to UTC and the default {@link Locale}
 * to {@code Locale.US} (first day of week = Sunday) to make the calculation
 * deterministic regardless of the environment in which the tests run.
 */
public class TimeUtil_computeStartOfNextWeek_5_SBTest {

    @Test
    public void testComputeStartOfNextWeek() {
        // Preserve original settings
        TimeZone originalTZ = TimeZone.getDefault();
        Locale originalLocale = Locale.getDefault();

        try {
            // Force deterministic environment
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            Locale.setDefault(Locale.US);

            // Choose an arbitrary instant: Wednesday, 3 March 2021 12:34:56 UTC
            Calendar inputCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
            inputCal.set(2021, Calendar.MARCH, 3, 12, 34, 56);
            inputCal.set(Calendar.MILLISECOND, 0);
            long now = inputCal.getTimeInMillis();

            // Compute the expected start of the next week using the same algorithm
            Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
            expectedCal.setTime(new Date(now));
            // Move to the first day of the current week (Sunday for Locale.US)
            expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek());
            // Zero the time of day
            expectedCal.set(Calendar.HOUR_OF_DAY, 0);
            expectedCal.set(Calendar.MINUTE, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            // Advance one week
            expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
            long expected = expectedCal.getTimeInMillis();

            // Call the method under test
            long actual = TimeUtil.computeStartOfNextWeek(now);

            // Verify that the result matches the expected value
            assertEquals("The computed start of next week should match the expected timestamp",
                         expected, actual);

            // Additionally, the result must be strictly after the supplied instant
            assertTrue("Result should be after the input timestamp", actual > now);
        } finally {
            // Restore original settings to avoid side‑effects on other tests
            TimeZone.setDefault(originalTZ);
            Locale.setDefault(originalLocale);
        }
    }
}
