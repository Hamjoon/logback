package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

/**
 * Tests for {@link RollingCalendar#getStartOfCurrentPeriodWithGMTOffsetCorrection(long, TimeZone)}.
 * The test uses a timezone that observes a DST transition (America/New_York) and a moment
 * that falls after the spring‑forward change. The expected value is calculated manually
 * using the same offset‑correction logic that the method implements.
 */
public class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_9_STest {

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection() {
        // Time zone with a DST transition on 2022‑03‑13 (spring forward)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId zoneId = ZoneId.of("America/New_York");

        // A moment after the DST jump: 2022‑03‑13 07:00:00 UTC
        // (which is 2022‑03‑13 03:00:00 local time, i.e. after the 2 am jump)
        Instant nowInstant = Instant.parse("2022-03-13T07:00:00Z");
        long now = nowInstant.toEpochMilli();

        // Configure a RollingCalendar for daily rolling.
        // The constructor requires a date pattern; any valid pattern works for the test.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // The constant TOP_OF_DAY is not publicly accessible in this version of Logback,
        // but its value is defined as 2 (see Logback source). We use the literal.
        rc.setPeriodicityType(2); // TOP_OF_DAY
        rc.setTimeZone(tz);

        // Call the method under test
        long correctedStart = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);

        // Compute the expected start of the day in the given zone
        ZonedDateTime zdtNow = ZonedDateTime.ofInstant(nowInstant, zoneId);
        ZonedDateTime startOfDay = zdtNow.toLocalDate().atStartOfDay(zoneId);
        long startEpoch = startOfDay.toInstant().toEpochMilli();

        // Apply the same GMT‑offset correction that the implementation uses
        int offsetNow = tz.getOffset(now);
        int offsetStart = tz.getOffset(startEpoch);
        long expected = startEpoch - (offsetNow - offsetStart);

        assertEquals("Corrected start of period does not match expected value",
                     expected, correctedStart);
    }
}
