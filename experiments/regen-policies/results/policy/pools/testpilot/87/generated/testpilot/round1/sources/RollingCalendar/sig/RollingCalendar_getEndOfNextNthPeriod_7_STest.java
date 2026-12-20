package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getEndOfNextNthPeriod_7_STest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Prepare a RollingCalendar that rolls on an hourly basis.
        RollingCalendar rc = new RollingCalendar();
        // Use a simple pattern that forces hourly periodicity.
        rc.setDatePattern("'.'yyyy-MM-dd_HH");
        // Ensure the calendar works in UTC so the test is deterministic.
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));
        // Provide a dummy context (required by ContextAwareBase, but not used here).
        rc.setContext(new ContextAwareBase());

        // Base instant: 2022‑01‑01T10:15:30Z
        Instant base = Instant.parse("2022-01-01T10:15:30Z");

        // 1 period ahead → start of the next hour (11:00:00Z)
        Instant endOfNext1 = rc.getEndOfNextNthPeriod(base, 1);
        Instant expected1 = Instant.parse("2022-01-01T11:00:00Z");
        assertEquals("End of next 1 hour should be 11:00:00Z", expected1, endOfNext1);

        // 2 periods ahead → start of the hour after next (12:00:00Z)
        Instant endOfNext2 = rc.getEndOfNextNthPeriod(base, 2);
        Instant expected2 = Instant.parse("2022-01-01T12:00:00Z");
        assertEquals("End of next 2 hours should be 12:00:00Z", expected2, endOfNext2);
    }
}
