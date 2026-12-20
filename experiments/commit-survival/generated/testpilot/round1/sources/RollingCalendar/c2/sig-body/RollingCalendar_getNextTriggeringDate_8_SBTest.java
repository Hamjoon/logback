package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.TimeZone;

/**
 * Tests the {@link RollingCalendar#getNextTriggeringDate(Instant)} method.
 * The test configures a daily rolling calendar (date pattern "yyyy-MM-dd")
 * and verifies that the next triggering date is the start of the next day
 * in UTC.
 */
public class RollingCalendar_getNextTriggeringDate_8_SBTest {

    @Test
    public void testGetNextTriggeringDate() {
        // Force UTC to make the test deterministic regardless of the host TZ
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Create a RollingCalendar and configure it for daily rolling
            RollingCalendar rc = new RollingCalendar();
            rc.setContext(new ContextAwareBase() {}); // minimal context
            rc.setDatePattern("yyyy-MM-dd"); // daily period

            // An arbitrary instant during the day: 2023‑01‑01T10:15:30Z
            Instant now = ZonedDateTime.of(2023, 1, 1, 10, 15, 30, 0, ZoneOffset.UTC).toInstant();

            // Expected next triggering instant: start of the next day (midnight UTC)
            Instant expected = ZonedDateTime.of(2023, 1, 2, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

            // Invoke the method under test
            Instant actual = rc.getNextTriggeringDate(now);

            // Verify the result
            assertNotNull("The returned Instant must not be null", actual);
            assertEquals("The next triggering date should be the start of the next day",
                         expected, actual);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
