package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextSecond_1_STest {

    @Test
    public void testComputeStartOfNextSecond() {
        // Exact second boundary: should move to the next second
        assertEquals(2000L, TimeUtil.computeStartOfNextSecond(1000L));

        // Mid‑second: should round up to the next whole second
        assertEquals(2000L, TimeUtil.computeStartOfNextSecond(1500L));

        // Just before the next second: still round up
        assertEquals(2000L, TimeUtil.computeStartOfNextSecond(1999L));

        // Zero epoch: next second starts at 1000 ms
        assertEquals(1000L, TimeUtil.computeStartOfNextSecond(0L));

        // Negative timestamp (e.g., before epoch): next whole second is 0
        assertEquals(0L, TimeUtil.computeStartOfNextSecond(-500L));

        // A typical large timestamp: verify the arithmetic
        long now = 1234567890123L;
        long expected = ((now / 1000) + 1) * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }
}
