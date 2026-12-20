package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextSecond_1_SBTest {

    @Test
    public void testComputeStartOfNextSecond() {
        // Case 1: timestamp not aligned to a second boundary
        long now1 = 1_234L;               // 1.234 seconds after epoch
        long expected1 = 2_000L;          // start of the next whole second (2.000 s)
        long actual1 = TimeUtil.computeStartOfNextSecond(now1);
        assertEquals("Failed for non‑boundary timestamp", expected1, actual1);

        // Case 2: timestamp exactly on a second boundary
        long now2 = 2_000L;               // exactly 2 seconds after epoch
        long expected2 = 3_000L;          // next second start (3.000 s)
        long actual2 = TimeUtil.computeStartOfNextSecond(now2);
        assertEquals("Failed for exact‑boundary timestamp", expected2, actual2);
    }
}
