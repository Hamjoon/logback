package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class TimeUtil_computeStartOfNextHour_3_STest {

    @Test
    public void testComputeStartOfNextHour() {
        // Timestamp not on an hour boundary: 2021-01-01T10:15:30.123Z
        long now = Instant.parse("2021-01-01T10:15:30.123Z").toEpochMilli();
        long expected = Instant.parse("2021-01-01T11:00:00.000Z").toEpochMilli();
        assertEquals("Should round up to the start of the next hour", expected,
                TimeUtil.computeStartOfNextHour(now));

        // Timestamp exactly on an hour boundary: 2021-01-01T10:00:00.000Z
        long nowExact = Instant.parse("2021-01-01T10:00:00.000Z").toEpochMilli();
        long expectedExact = Instant.parse("2021-01-01T11:00:00.000Z").toEpochMilli();
        assertEquals("Exact hour should still advance to the next hour", expectedExact,
                TimeUtil.computeStartOfNextHour(nowExact));
    }
}
