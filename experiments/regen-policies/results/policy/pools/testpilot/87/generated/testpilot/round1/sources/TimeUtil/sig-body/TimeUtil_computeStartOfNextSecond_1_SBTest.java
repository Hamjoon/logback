package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextSecond_1_SBTest {

    @Test
    public void testComputeStartOfNextSecond() {
        // A timestamp that is not on a second boundary (2021-01-01T00:00:00.123Z)
        long nowMidSecond = 1609459200123L;
        // Expected: start of the next second = 2021-01-01T00:00:01.000Z
        long expectedMidSecond = 1609459201000L;
        assertEquals("Mid‑second value should round up to the start of the next second",
                expectedMidSecond, TimeUtil.computeStartOfNextSecond(nowMidSecond));

        // A timestamp that is exactly on a second boundary (2021-01-01T00:00:00.000Z)
        long nowExactSecond = 1609459200000L;
        // Expected: start of the next second = 2021-01-01T00:00:01.000Z
        long expectedExactSecond = 1609459201000L;
        assertEquals("Exact‑second value should advance by exactly one second",
                expectedExactSecond, TimeUtil.computeStartOfNextSecond(nowExactSecond));
    }
}
