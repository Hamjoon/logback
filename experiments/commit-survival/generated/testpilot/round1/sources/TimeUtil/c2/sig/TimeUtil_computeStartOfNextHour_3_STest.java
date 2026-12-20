package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.TimeZone;

public class TimeUtil_computeStartOfNextHour_3_STest {

    @Test
    public void testComputeStartOfNextHour() {
        // Ensure deterministic behavior by fixing the default time zone to UTC
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Case 1: a typical timestamp inside an hour
            long now = Instant.parse("2021-01-01T10:15:30.123Z").toEpochMilli();
            long expectedStartOfNextHour = Instant.parse("2021-01-01T11:00:00.000Z").toEpochMilli();
            long actual = TimeUtil.computeStartOfNextHour(now);
            assertEquals("The start of the next hour should be 11:00:00.000 UTC", expectedStartOfNextHour, actual);

            // Case 2: timestamp exactly on the hour boundary
            long nowOnHour = Instant.parse("2021-01-01T11:00:00.000Z").toEpochMilli();
            long expectedNextHour = Instant.parse("2021-01-01T12:00:00.000Z").toEpochMilli();
            long actualOnHour = TimeUtil.computeStartOfNextHour(nowOnHour);
            assertEquals("When exactly on the hour, the next hour should be returned", expectedNextHour, actualOnHour);
        } finally {
            // Restore the original default time zone
            TimeZone.setDefault(originalZone);
        }
    }
}
