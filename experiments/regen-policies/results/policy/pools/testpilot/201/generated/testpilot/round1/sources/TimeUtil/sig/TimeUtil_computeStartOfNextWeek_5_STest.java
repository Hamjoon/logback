package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextWeek(long)}.
 */
public class TimeUtil_computeStartOfNextWeek_5_STest {

    @Test
    public void testComputeStartOfNextWeek() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // A known moment: Wednesday, 15 Mar 2023 10:30:45.123 UTC
            long now = ZonedDateTime.of(2023, 3, 15, 10, 30, 45, 123_000_000, ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli();

            // Expected start of the next week: Monday, 20 Mar 2023 00:00:00.000 UTC
            long expected = ZonedDateTime.of(2023, 3, 20, 0, 0, 0, 0, ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli();

            long actual = TimeUtil.computeStartOfNextWeek(now);

            assertEquals("The computed start of next week should be the Monday 00:00 UTC of the following week",
                    expected, actual);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
