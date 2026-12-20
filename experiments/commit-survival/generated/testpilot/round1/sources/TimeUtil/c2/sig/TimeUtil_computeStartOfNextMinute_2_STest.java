package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextMinute_2_STest {

    @Test
    public void testComputeStartOfNextMinute() {
        // 1. Epoch start (0 ms) → start of next minute is 60 000 ms
        assertEquals(60_000L, TimeUtil.computeStartOfNextMinute(0L));

        // 2. A time inside the first minute (12 345 ms) → still 60 000 ms
        assertEquals(60_000L, TimeUtil.computeStartOfNextMinute(12_345L));

        // 3. Exactly on a minute boundary (180 000 ms = 3 minutes) → next minute is 240 000 ms
        assertEquals(240_000L, TimeUtil.computeStartOfNextMinute(180_000L));

        // 4. A large, realistic timestamp (e.g., 1 599 999 999 999 ms)
        long largeNow = 1_599_999_999_999L;
        long expectedLarge = ((largeNow / 60_000L) + 1) * 60_000L;
        assertEquals(expectedLarge, TimeUtil.computeStartOfNextMinute(largeNow));

        // 5. Negative timestamp (before the epoch) – e.g., -30 000 ms → next minute starts at 0 ms
        assertEquals(0L, TimeUtil.computeStartOfNextMinute(-30_000L));
    }
}
