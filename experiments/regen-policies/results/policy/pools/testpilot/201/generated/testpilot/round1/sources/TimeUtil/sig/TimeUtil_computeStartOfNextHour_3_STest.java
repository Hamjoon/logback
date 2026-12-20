package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextHour_3_STest {

    @Test
    public void testComputeStartOfNextHour() {
        // Scenario 1: a typical timestamp that is not on an hour boundary.
        // 2021-01-01T10:15:30.123Z  => epoch millis = 1609504530123
        long now = 1609504530123L;
        long expected = ((now / 3600000L) + 1) * 3600000L; // round up to next hour
        assertEquals("The start of the next hour should be rounded up correctly",
                expected, TimeUtil.computeStartOfNextHour(now));

        // Scenario 2: a timestamp that lies exactly on an hour boundary.
        // 2021-01-01T10:00:00.000Z  => epoch millis = 1609502400000
        long nowExact = 1609502400000L;
        long expectedExact = nowExact + 3600000L; // next hour start
        assertEquals("When the input is exactly on the hour, the next hour start should be one hour later",
                expectedExact, TimeUtil.computeStartOfNextHour(nowExact));
    }
}
