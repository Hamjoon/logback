package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

public class TimeUtil_computeStartOfNextHour_3_SBTest {

    @Test
    public void testComputeStartOfNextHour() {
        // Preserve the original default time zone
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Force UTC to make the test deterministic
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // A known instant: 2021‑01‑01T12:34:56.789Z
            long now = 1609456496789L;

            // Expected value using java.time (truncates to hour then adds one hour)
            long expected = Instant.ofEpochMilli(now)
                                   .atZone(ZoneOffset.UTC)
                                   .truncatedTo(ChronoUnit.HOURS)
                                   .plusHours(1)
                                   .toInstant()
                                   .toEpochMilli();

            // Call the method under test
            long actual = TimeUtil.computeStartOfNextHour(now);

            // Verify the result
            assertEquals("The start of the next hour should be correctly computed", expected, actual);
        } finally {
            // Restore the original time zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
