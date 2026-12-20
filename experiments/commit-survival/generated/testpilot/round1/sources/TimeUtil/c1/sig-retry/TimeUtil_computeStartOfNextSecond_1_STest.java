package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextSecond_1_STest {

    @Test
    public void testComputeStartOfNextSecond() {
        long[] testValues = {
                0L,                     // exactly on the epoch boundary
                1L,                     // just after a boundary
                999L,                   // just before the next boundary
                1000L,                  // exactly on a second boundary
                1234567L,               // arbitrary timestamp
                -1L,                    // just before zero (negative timestamps)
                -1000L,                 // exactly on a negative second boundary
                Long.MAX_VALUE - 1      // near overflow edge case
        };

        for (long now : testValues) {
            // The smallest multiple of 1000 that is strictly greater than 'now'
            long expected = (Math.floorDiv(now, 1000L) + 1L) * 1000L;
            long actual = TimeUtil.computeStartOfNextSecond(now);
            assertEquals("computeStartOfNextSecond failed for now = " + now,
                         expected, actual);
        }
    }
}
