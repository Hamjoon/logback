// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextMinute_2_STest {

    @Test
    public void testComputeStartOfNextMinute() {
        // 0 ms -> start of the first minute (60 000 ms)
        assertEquals(60_000L, TimeUtil.computeStartOfNextMinute(0L));

        // Exactly on a minute boundary (2 minutes)
        assertEquals(180_000L, TimeUtil.computeStartOfNextMinute(120_000L));

        // One millisecond before the next minute
        assertEquals(120_000L, TimeUtil.computeStartOfNextMinute(119_999L));

        // Arbitrary timestamp – verify the mathematical formula
        long now = 1_234_567L; // 20 min 34.567 s
        long expected = ((now / 60_000L) + 1) * 60_000L;
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));

        // Large value close to Long.MAX_VALUE – result should be greater than the input
        // (or wrap around to a negative value if overflow occurs)
        long large = Long.MAX_VALUE - 60_000L;
        long result = TimeUtil.computeStartOfNextMinute(large);
        assertTrue("Result should be after the input (or overflow to negative)", result > large || result < 0);
    }
}
