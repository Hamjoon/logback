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
 * The test forces a known locale (US) and timezone (UTC) so that the
 * first day of week is deterministic (Sunday) and the calculation does not
 * depend on the environment in which the test runs.
 */
public class TimeUtil_computeStartOfNextWeek_5_SBTest {

    @Test
    public void testComputeStartOfNextWeek() {
        // Preserve original defaults to avoid side‑effects for other tests
        TimeZone originalTz = TimeZone.getDefault();
        Locale originalLocale = Locale.getDefault();

        try {
            // Force deterministic environment
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            Locale.setDefault(Locale.US); // first day of week = Sunday

            // -----------------------------------------------------------------
            // Scenario 1: a typical mid‑week instant (Wednesday, 15 Mar 2023 13:45:30 UTC)
            // -----------------------------------------------------------------
            Calendar reference = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
            reference.set(2023, Calendar.MARCH, 15, 13, 45, 30);
            reference.set(Calendar.MILLISECOND, 0);
            long now = reference.getTimeInMillis();

            // Compute the expected start of the next week using the same algorithm
            Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
            expectedCal.setTime(new Date(now));
            expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek()); // Sunday
            expectedCal.set(Calendar.HOUR_OF_DAY, 0);
            expectedCal.set(Calendar.MINUTE, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
            long expected = expectedCal.getTimeInMillis();

            long actual = TimeUtil.computeStartOfNextWeek(now);
            assertEquals("Start of next week for a mid‑week instant is incorrect", expected, actual);

            // -----------------------------------------------------------------
            // Scenario 2: an instant that is exactly at the start of a week
            // (Sunday, 19 Mar 2023 00:00:00 UTC)
            // -----------------------------------------------------------------
            reference.clear();
            reference.set(2023, Calendar.MARCH, 19, 0, 0, 0);
            reference.set(Calendar.MILLISECOND, 0);
            now = reference.getTimeInMillis();

            // Expected should be the following Sunday (26 Mar 2023 00:00:00 UTC)
            expectedCal.clear();
            expectedCal.setTime(new Date(now));
            expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek()); // already Sunday
            expectedCal.set(Calendar.HOUR_OF_DAY, 0);
            expectedCal.set(Calendar.MINUTE, 0);
            expectedCal.set(Calendar.SECOND, 0);
            expectedCal.set(Calendar.MILLISECOND, 0);
            expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
            expected = expectedCal.getTimeInMillis();

            actual = TimeUtil.computeStartOfNextWeek(now);
            assertEquals("Start of next week for an instant at week start is incorrect", expected, actual);
        } finally {
            // Restore original defaults
            TimeZone.setDefault(originalTz);
            Locale.setDefault(originalLocale);
        }
    }
}
