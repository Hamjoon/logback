package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextMonth(long)}.
 */
public class TimeUtil_computeStartOfNextMonth_6_STest {

    @Test
    public void testComputeStartOfNextMonth() {
        // Force UTC to make the test deterministic regardless of the host default time‑zone
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Test data: a normal day in the middle of a month
            long now1 = Instant.parse("2023-01-15T12:34:56.789Z").toEpochMilli();
            long expected1 = ZonedDateTime.of(2023, 2, 1, 0, 0, 0, 0, ZoneOffset.UTC)
                                          .toInstant()
                                          .toEpochMilli();
            assertEquals("Start of next month for a mid‑month instant is incorrect",
                         expected1, TimeUtil.computeStartOfNextMonth(now1));

            // Test data: the very last millisecond of a month (including a leap‑year February)
            long now2 = Instant.parse("2024-02-29T23:59:59.999Z").toEpochMilli(); // 2024 is a leap year
            long expected2 = ZonedDateTime.of(2024, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC)
                                          .toInstant()
                                          .toEpochMilli();
            assertEquals("Start of next month for the last millisecond of a month is incorrect",
                         expected2, TimeUtil.computeStartOfNextMonth(now2));

        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
