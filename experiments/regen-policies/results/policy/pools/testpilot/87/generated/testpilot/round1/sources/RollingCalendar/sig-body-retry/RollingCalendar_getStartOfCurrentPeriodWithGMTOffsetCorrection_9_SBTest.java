package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.time.Instant;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link RollingCalendar#getStartOfCurrentPeriodWithGMTOffsetCorrection(long, TimeZone)}.
 *
 * The test verifies that the method returns the start of the current day (the default
 * period used by {@link RollingCalendar}) correctly adjusted for the supplied time‑zone.
 */
public class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_9_SBTest {

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection() {
        // --------------------------------------------------------------------
        // 1. Prepare a RollingCalendar instance that rolls on a daily basis.
        // --------------------------------------------------------------------
        // The constructor that accepts a date‑pattern determines the periodicity.
        // A pattern that contains only the year, month and day results in daily
        // rolling (i.e. TOP_OF_DAY).
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // --------------------------------------------------------------------
        // 2. Choose a deterministic instant (2023‑03‑15T13:45:30.000Z).
        // --------------------------------------------------------------------
        long now = Instant.parse("2023-03-15T13:45:30Z").toEpochMilli();

        // --------------------------------------------------------------------
        // 3. Verify the result for a UTC time‑zone (no offset).
        // --------------------------------------------------------------------
        TimeZone utc = TimeZone.getTimeZone("UTC");
        long expectedUtc = startOfDayInUtc(now, utc);
        long actualUtc = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, utc);
        assertEquals("UTC start of day mismatch", expectedUtc, actualUtc);

        // --------------------------------------------------------------------
        // 4. Verify the result for a non‑UTC time‑zone (GMT+02:00).
        // --------------------------------------------------------------------
        TimeZone gmtPlus2 = TimeZone.getTimeZone("GMT+02:00");
        long expectedGmtPlus2 = startOfDayInUtc(now, gmtPlus2);
        long actualGmtPlus2 = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, gmtPlus2);
        assertEquals("GMT+02:00 start of day mismatch", expectedGmtPlus2, actualGmtPlus2);
    }

    /**
     * Helper that computes the start of the day (midnight) for the supplied {@code now}
     * instant in the given {@code timeZone}. The returned value is the epoch‑millisecond
     * representation in UTC (i.e. the same value that {@link Calendar#getTimeInMillis()}
     * returns when the calendar is configured with the supplied time‑zone).
     *
     * @param now      the reference instant (epoch‑millis)
     * @param timeZone the time‑zone whose day boundary we want
     * @return epoch‑millis of the start of the day in UTC
     */
    private static long startOfDayInUtc(long now, TimeZone timeZone) {
        Calendar cal = Calendar.getInstance(timeZone);
        cal.setTimeInMillis(now);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis(); // already expressed as UTC epoch millis
    }
}
