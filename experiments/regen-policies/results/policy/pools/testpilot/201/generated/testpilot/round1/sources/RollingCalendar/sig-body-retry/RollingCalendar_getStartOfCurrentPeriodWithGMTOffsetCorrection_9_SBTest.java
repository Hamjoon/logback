package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_9_SBTest {

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection() {
        // Choose a moment that is inside DST for New York (e.g., 2022‑07‑01 12:00:00 UTC)
        long now = Instant.parse("2022-07-01T12:00:00Z").toEpochMilli();

        // Time zone with DST
        TimeZone nyZone = TimeZone.getTimeZone("America/New_York");

        // Expected value: now + (ZONE_OFFSET + DST_OFFSET) for the given instant
        Calendar cal = Calendar.getInstance(nyZone);
        cal.setTimeInMillis(now);
        long expectedOffset = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET);
        long expected = now + expectedOffset;

        // RollingCalendar instance that returns the supplied instant unchanged
        RollingCalendar rc = new RollingCalendar("test") {
            @Override
            public java.time.Instant getEndOfNextNthPeriod(java.time.Instant instant, int n) {
                // For this test we simply return the instant unchanged.
                return instant;
            }
        };

        long actual = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, nyZone);
        assertEquals(
                "The start of the current period with GMT offset correction should match the expected value",
                expected,
                actual);

        // Additional sanity check for a zone without DST (UTC)
        TimeZone utcZone = TimeZone.getTimeZone("UTC");
        Calendar utcCal = Calendar.getInstance(utcZone);
        utcCal.setTimeInMillis(now);
        long utcExpected = now + utcCal.get(Calendar.ZONE_OFFSET) + utcCal.get(Calendar.DST_OFFSET);
        long utcActual = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, utcZone);
        assertEquals("UTC zone should produce the same timestamp (no offset)", utcExpected, utcActual);
    }
}
