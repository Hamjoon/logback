package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_9_SBTest {

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection() {
        // RollingCalendar needs a ContextAwareBase and a date pattern.
        RollingCalendar rc = new RollingCalendar(new ContextAwareBase(), "yyyy-MM-dd");

        // Test data: a set of (timezone, instant) pairs that cover both
        // a zone without DST (UTC) and a zone with DST (America/New_York)
        // The instant chosen for New York is just after the DST spring‑forward
        // transition (2021‑03‑14 03:30 EDT) so that the offset is +4 h.
        Object[][] cases = new Object[][]{
                // { TimeZone ID,   year, month, day, hour, minute }
                { "UTC",               2021, 3, 14, 12, 0 },   // noon UTC (no DST)
                { "America/New_York", 2021, 3, 14, 3, 30 }   // 03:30 local (after DST start)
        };

        for (Object[] c : cases) {
            String tzId = (String) c[0];
            int year = (int) c[1];
            int month = (int) c[2];
            int day = (int) c[3];
            int hour = (int) c[4];
            int minute = (int) c[5];

            TimeZone tz = TimeZone.getTimeZone(tzId);
            ZoneId zid = ZoneId.of(tzId);

            // Build the "now" instant in the given zone.
            long now = ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zid)
                    .toInstant()
                    .toEpochMilli();

            // ---- Expected value computed manually ----
            // 1. Create a Calendar in the same zone and set it to "now".
            Calendar cal = Calendar.getInstance(tz);
            cal.setTimeInMillis(now);

            // 2. Truncate to the start of the day (midnight) in that zone.
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long startOfDayUtc = cal.getTimeInMillis(); // this is the UTC epoch of local midnight

            // 3. Compute the GMT offset (zone + DST) that was in effect at that moment.
            long gmtOffset = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET);

            // 4. The method under test adds this offset to the instant it obtains,
            //    so the expected result is:
            long expected = startOfDayUtc + gmtOffset;

            // ---- Actual value from RollingCalendar ----
            long actual = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);

            // ---- Assertion ----
            assertEquals(
                    "Failed for zone " + tzId + " at instant " + ZonedDateTime.ofInstant(
                            java.time.Instant.ofEpochMilli(now), zid),
                    expected,
                    actual);
        }
    }
}
