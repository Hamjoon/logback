package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.TimeZone;

import static org.junit.Assert.*;

/**
 * Tests the {@link RollingCalendar#getNextTriggeringDate(long)} method.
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
            // Create a RollingCalendar configured for daily rolling.
            // The constructor that accepts the date pattern is the one provided by Logback.
            RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

            // Provide a minimal Context implementation required by ContextAwareBase.
            Context ctx = new ContextBase();
            rc.setContext(ctx);

            // An arbitrary instant during the day: 2023‑01‑01T10:15:30Z
            Instant now = ZonedDateTime.of(2023, 1, 1, 10, 15, 30, 0, ZoneOffset.UTC).toInstant();

            // Expected next triggering instant: start of the next day (midnight UTC)
            Instant expected = ZonedDateTime.of(2023, 1, 2, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

            // Invoke the method under test. The original API works with epoch‑millis.
            long actualMillis = rc.getNextTriggeringDate(now.toEpochMilli());
            Instant actual = Instant.ofEpochMilli(actualMillis);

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
