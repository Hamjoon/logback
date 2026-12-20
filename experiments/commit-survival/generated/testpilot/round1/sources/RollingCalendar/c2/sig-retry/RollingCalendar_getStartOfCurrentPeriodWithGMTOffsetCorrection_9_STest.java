package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Tests for {@link RollingCalendar#getStartOfCurrentPeriodWithGMTOffsetCorrection(long, TimeZone)}.
 * The test verifies that the method returns the UTC instant that corresponds to the
 * start of the current period (midnight) in the supplied time‑zone.
 */
public class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_9_STest {

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection() {
        // ----- arrange -------------------------------------------------------
        // Use a daily rolling pattern – the start of a period is midnight.
        // The RollingCalendar constructor requires the date pattern (and optionally
        // a TimeZone and Locale).  For this test we only need the pattern.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // Choose a concrete moment (2021‑07‑15 12:34:56 UTC)
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        utcCal.set(2021, Calendar.JULY, 15, 12, 34, 56);
        utcCal.set(Calendar.MILLISECOND, 0);
        long now = utcCal.getTimeInMillis();

        // Time‑zone that observes daylight‑saving time (Eastern US)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");

        // ----- act -----------------------------------------------------------
        long actual = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);

        // ----- assert --------------------------------------------------------
        // Compute the expected value manually:
        // 1. Convert 'now' to the target time‑zone.
        Calendar localCal = Calendar.getInstance(tz);
        localCal.setTimeInMillis(now);

        // 2. Truncate to the start of the day (midnight) in that zone.
        localCal.set(Calendar.HOUR_OF_DAY, 0);
        localCal.set(Calendar.MINUTE, 0);
        localCal.set(Calendar.SECOND, 0);
        localCal.set(Calendar.MILLISECOND, 0);
        long localMidnight = localCal.getTimeInMillis();

        // 3. Apply the GMT offset correction: shift the local midnight back to UTC.
        long expected = localMidnight - tz.getOffset(localMidnight);

        assertEquals("The calculated start of the current period does not match the expected UTC instant.",
                     expected, actual);
    }
}
