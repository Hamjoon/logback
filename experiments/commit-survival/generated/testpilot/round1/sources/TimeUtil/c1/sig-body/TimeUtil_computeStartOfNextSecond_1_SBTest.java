package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests for {@link TimeUtil#computeStartOfNextSecond(long)}.
 */
public class TimeUtil_computeStartOfNextSecond_1_SBTest {

    @Test
    public void testComputeStartOfNextSecond() {
        // Preserve the original default time zone and restore it after the test
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Use UTC to make the test deterministic regardless of the host environment
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // A known instant: 2021‑01‑01T00:00:00.123Z (epoch millis = 1609459200123)
            long now = 1609459200123L;

            // Expected start of the next second: 2021‑01‑01T00:00:01.000Z (epoch millis = 1609459201000)
            long expected = 1609459201000L;

            long actual = TimeUtil.computeStartOfNextSecond(now);

            assertEquals("The computed start of the next second is incorrect.", expected, actual);
        } finally {
            // Restore the original time zone to avoid side‑effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}
