package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextWeek(long)}.
 * The test runs with UTC as the default time‑zone to make the expected
 * epoch‑millis values deterministic.
 */
public class TimeUtil_computeStartOfNextWeek_5_STest {

    @Test
    public void testComputeStartOfNextWeek() {
        // Preserve the original default time‑zone and force UTC for the test.
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // -----------------------------------------------------------------
            // 1) A moment in the middle of a week.
            //    Input: 2023‑03‑15T13:45:30.123Z (Wednesday)
            //    Expected start of next week: Monday 2023‑03‑20T00:00:00Z
            // -----------------------------------------------------------------
            long nowMidWeek = Instant.parse("2023-03-15T13:45:30.123Z").toEpochMilli();
            long expectedMidWeek = Instant.parse("2023-03-20T00:00:00Z").toEpochMilli();
            assertEquals("Mid‑week timestamp should roll forward to the next Monday",
                    expectedMidWeek, TimeUtil.computeStartOfNextWeek(nowMidWeek));

            // -----------------------------------------------------------------
            // 2) Exactly at the start of a week.
            //    Input: 2023‑03‑20T00:00:00Z (Monday)
            //    Expected start of next week: Monday 2023‑03‑27T00:00:00Z
            // -----------------------------------------------------------------
            long nowAtWeekStart = Instant.parse("2023-03-20T00:00:00Z").toEpochMilli();
            long expectedNextWeek = Instant.parse("2023-03-27T00:00:00Z").toEpochMilli();
            assertEquals("Timestamp that is already at week start should advance by 7 days",
                    expectedNextWeek, TimeUtil.computeStartOfNextWeek(nowAtWeekStart));

        } finally {
            // Restore the original default time‑zone to avoid side effects.
            TimeZone.setDefault(original);
        }
    }
}
