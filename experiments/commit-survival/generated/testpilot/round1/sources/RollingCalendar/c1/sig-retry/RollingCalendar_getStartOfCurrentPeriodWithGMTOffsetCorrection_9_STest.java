package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link RollingCalendar#getStartOfCurrentPeriodWithGMTOffsetCorrection(long, TimeZone)}.
 */
public class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_9_STest {

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection() {
        // Use a fixed instant so the test is deterministic.
        // 2022‑01‑01 12:34:56 UTC  == 1641032096000L
        final long fixedNow = 1641032096000L;

        // RollingCalendar configured for daily rolling (date pattern without time component)
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // Expected start of the current day in UTC (midnight 2022‑01‑01)
        // 2022‑01‑01 00:00:00 UTC == 1640995200000L
        final long expectedStartUtc = 1640995200000L;

        // The public API we are testing can be used with UTC to obtain the start of the period.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        long startUtc = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(fixedNow, utc);
        assertEquals("Start of current period (UTC) is incorrect", expectedStartUtc, startUtc);

        // 1️⃣ When the supplied TimeZone is UTC the correction must be a no‑op.
        long correctedUtc = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(fixedNow, utc);
        assertEquals("GMT offset correction for UTC should return the same value", startUtc, correctedUtc);

        // 2️⃣ For a non‑UTC zone (e.g., America/Los_Angeles) the method should subtract the
        //    zone offset from the UTC start, yielding the UTC instant that corresponds to
        //    midnight in the target zone.
        TimeZone la = TimeZone.getTimeZone("America/Los_Angeles");
        long offset = la.getOffset(startUtc);               // offset is negative (‑08:00) in ms
        long expectedCorrected = startUtc - offset;        // should be 2022‑01‑01 08:00:00 UTC
        long correctedLa = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(fixedNow, la);
        assertEquals("GMT offset correction for America/Los_Angeles is incorrect",
                expectedCorrected, correctedLa);
        // Verify the numeric value for clarity (08:00 UTC on 2022‑01‑01)
        assertEquals(1641024000000L, correctedLa);
    }
}
