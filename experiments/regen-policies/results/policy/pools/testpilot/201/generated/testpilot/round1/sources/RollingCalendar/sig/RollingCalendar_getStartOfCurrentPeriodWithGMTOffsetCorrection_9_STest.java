package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_9_STest {

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection() {
        // ------------------------------------------------------------
        // Arrange – a RollingCalendar configured for a daily period
        // ------------------------------------------------------------
        RollingCalendar rc = new RollingCalendar();
        rc.setDatePattern("yyyy-MM-dd");               // daily period
        rc.setContext(new ContextBase());              // required by start()
        rc.start();

        // ------------------------------------------------------------
        // Define a fixed instant: 2023‑03‑15 10:30:00 UTC
        // ------------------------------------------------------------
        // 2023‑01‑01 00:00:00 UTC = 1672531200000L
        // Days from Jan 1 to Mar 15 (exclusive) = 31 + 28 + 14 = 73
        // 73 days * 86 400 000 ms = 6 307 200 000 ms
        // 2023‑03‑15 00:00:00 UTC = 1678838400000L
        // Add 10 h 30 m = 37 800 000 ms
        long nowUtc = 1_678_838_400_000L + 37_800_000L; // 2023‑03‑15 10:30:00 UTC

        // ------------------------------------------------------------
        // Expected start of the current day in two time‑zones
        // ------------------------------------------------------------
        // UTC: start of day = 2023‑03‑15 00:00:00 UTC
        long expectedStartUtc = 1_678_838_400_000L;

        // America/New_York on 2023‑03‑15 is UTC‑4 (DST in effect)
        // Local start of day = 2023‑03‑15 00:00:00‑04:00
        // In UTC this is 2023‑03‑15 04:00:00 UTC
        long expectedStartNy = expectedStartUtc + 4 * 3_600_000L; // +4 h

        // ------------------------------------------------------------
        // Act – invoke the method under test for both zones
        // ------------------------------------------------------------
        long actualUtc = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(nowUtc,
                TimeZone.getTimeZone("UTC"));
        long actualNy = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(nowUtc,
                TimeZone.getTimeZone("America/New_York"));

        // ------------------------------------------------------------
        // Assert – verify the returned values match the expectations
        // ------------------------------------------------------------
        assertEquals("UTC start of day should be midnight UTC", expectedStartUtc, actualUtc);
        assertEquals("New York start of day should be midnight in NY expressed in UTC",
                expectedStartNy, actualNy);
    }
}
