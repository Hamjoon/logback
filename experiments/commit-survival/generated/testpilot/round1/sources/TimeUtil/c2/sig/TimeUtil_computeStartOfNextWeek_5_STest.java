package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextWeek(long)}.
 * The test forces the JVM default time‑zone to UTC to make the
 * expected values deterministic.
 */
public class TimeUtil_computeStartOfNextWeek_5_STest {

    @Test
    public void testComputeStartOfNextWeek() {
        // Preserve the original default time‑zone and restore it after the test.
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Use UTC for deterministic results.
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 2023‑03‑15 is a Wednesday. The start of the next week (Monday) is 2023‑03‑20 00:00:00 UTC.
            long now = Instant.parse("2023-03-15T10:30:45Z").toEpochMilli();
            long expectedNextWeekStart = Instant.parse("2023-03-20T00:00:00Z").toEpochMilli();

            long actual = TimeUtil.computeStartOfNextWeek(now);
            assertEquals("The computed start of next week is incorrect for a mid‑week timestamp.",
                    expectedNextWeekStart, actual);

            // Edge case: when the supplied instant is exactly at the start of a week,
            // the method should return the start of the following week (7 days later).
            long mondayStart = Instant.parse("2023-03-20T00:00:00Z").toEpochMilli();
            long expectedFollowingWeekStart = Instant.parse("2023-03-27T00:00:00Z").toEpochMilli();

            long actualEdge = TimeUtil.computeStartOfNextWeek(mondayStart);
            assertEquals("When the input is already at the start of a week, the method should return the start of the next week.",
                    expectedFollowingWeekStart, actualEdge);
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalTZ);
        }
    }
}
