package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getEndOfNextNthPeriod_7_SBTest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // A daily rolling pattern – the calendar will roll at midnight UTC
            // RollingCalendar only has a constructor that takes the pattern string.
            RollingCalendar rc = new RollingCalendar("'.'yyyy-MM-dd");

            // An arbitrary instant during the day
            Instant instant = Instant.parse("2023-01-01T10:15:30Z");

            // 1 period ahead → start of the next day (midnight)
            Instant expectedNext = Instant.parse("2023-01-02T00:00:00Z");
            Instant actualNext = rc.getEndOfNextNthPeriod(instant, 1);
            assertEquals("End of next 1‑day period is wrong", expectedNext, actualNext);

            // 2 periods ahead → start of the day after next
            Instant expectedTwo = Instant.parse("2023-01-03T00:00:00Z");
            Instant actualTwo = rc.getEndOfNextNthPeriod(instant, 2);
            assertEquals("End of next 2‑day period is wrong", expectedTwo, actualTwo);
        } finally {
            // Restore the original time‑zone to avoid side effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}
