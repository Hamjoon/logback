package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextHour(long)}.
 * The test runs with UTC as the default time‑zone to make the expected
 * values deterministic regardless of the environment in which the test is executed.
 */
public class TimeUtil_computeStartOfNextHour_3_STest {

    @Test
    public void testComputeStartOfNextHour() {
        // Preserve the original default time‑zone and restore it after the test.
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1) A time that is not on an hour boundary.
            ZonedDateTime zdt1 = ZonedDateTime.of(
                    2023, 1, 1, 10, 15, 30, 123_000_000, ZoneOffset.UTC);
            long now1 = zdt1.toInstant().toEpochMilli();
            long expected1 = ZonedDateTime.of(
                    2023, 1, 1, 11, 0, 0, 0, ZoneOffset.UTC)
                    .toInstant().toEpochMilli();

            assertEquals("Next hour start for a non‑boundary time is incorrect",
                    expected1, TimeUtil.computeStartOfNextHour(now1));

            // 2) A time that is exactly on an hour boundary.
            ZonedDateTime zdt2 = ZonedDateTime.of(
                    2023, 1, 1, 10, 0, 0, 0, ZoneOffset.UTC);
            long now2 = zdt2.toInstant().toEpochMilli();
            long expected2 = ZonedDateTime.of(
                    2023, 1, 1, 11, 0, 0, 0, ZoneOffset.UTC)
                    .toInstant().toEpochMilli();

            assertEquals("Next hour start for an exact hour boundary is incorrect",
                    expected2, TimeUtil.computeStartOfNextHour(now2));

        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalTZ);
        }
    }
}
