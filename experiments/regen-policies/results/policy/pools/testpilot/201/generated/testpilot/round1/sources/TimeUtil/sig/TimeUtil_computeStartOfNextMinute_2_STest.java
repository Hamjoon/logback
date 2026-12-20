package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextMinute_2_STest {

    @Test
    public void testComputeStartOfNextMinute() {
        // Case 1: exactly at the epoch (0 ms) -> start of next minute is 60,000 ms
        long now = 0L;
        assertEquals(60_000L, TimeUtil.computeStartOfNextMinute(now));

        // Case 2: just before the first minute boundary
        now = 59_999L;
        assertEquals(60_000L, TimeUtil.computeStartOfNextMinute(now));

        // Case 3: just after a minute boundary
        now = 60_001L;
        assertEquals(120_000L, TimeUtil.computeStartOfNextMinute(now));

        // Case 4: a typical arbitrary timestamp
        now = 1_234_567_890L;
        long expected = ((now / 60_000) + 1) * 60_000;
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }
}
