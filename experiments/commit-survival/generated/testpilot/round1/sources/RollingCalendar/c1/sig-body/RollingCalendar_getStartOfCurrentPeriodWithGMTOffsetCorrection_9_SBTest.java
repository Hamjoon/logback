package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_9_SBTest {

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection() {
        // Use a daily rolling pattern – the method should return the start of the day
        // (midnight) in the supplied time‑zone, corrected to GMT by adding the zone offset.
        RollingCalendar rc = new RollingCalendar(new ContextAwareBase(), "yyyy-MM-dd");

        // Choose a date that falls on a DST transition in America/New_York.
        // 2023‑03‑12 03:30 AM EST/EDT (the day DST starts, clocks jump from 02:00 to 03:00)
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tz = TimeZone.getTimeZone(zoneId);
        long now = ZonedDateTime.of(2023, 3, 12, 3, 30, 0, 0, zoneId)
                               .toInstant()
                               .toEpochMilli();

        // ---- Expected value (independent of RollingCalendar) -----------------
        // 1. Truncate to the start of the day in the same time‑zone.
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(now);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startOfDay = cal.getTimeInMillis();

        // 2. Compute the GMT offset (raw + DST) for that instant.
        int gmtOffset = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET);

        // 3. Apply the correction – this is what the method under test should return.
        long expected = startOfDay + gmtOffset;
        // ---------------------------------------------------------------------

        long actual = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);

        assertEquals("The corrected start‑of‑day does not match the expected value", expected, actual);
    }
}
