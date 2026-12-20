package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextDay_4_STest {

    @Test
    public void testComputeStartOfNextDay() {
        // Epoch start (1970‑01‑01 00:00:00.000 UTC)
        long epoch = 0L;
        long expectedNextDay = 24L * 60 * 60 * 1000; // 86_400_000 ms
        assertEquals(expectedNextDay, TimeUtil.computeStartOfNextDay(epoch));

        // One millisecond before the first midnight
        long justBeforeMidnight = expectedNextDay - 1;
        assertEquals(expectedNextDay, TimeUtil.computeStartOfNextDay(justBeforeMidnight));

        // Exactly at midnight of the first day
        assertEquals(2 * expectedNextDay, TimeUtil.computeStartOfNextDay(expectedNextDay));

        // A random timestamp: 2021‑06‑01 00:00:00.123 UTC
        long sampleNow = 1622505600123L; // 2021‑06‑01 00:00:00.123
        long expectedStartOfNextDay = 1622592000000L; // 2021‑06‑02 00:00:00.000
        assertEquals(expectedStartOfNextDay, TimeUtil.computeStartOfNextDay(sampleNow));

        // Verify that the result is always a multiple of one day (86_400_000 ms)
        long result = TimeUtil.computeStartOfNextDay(123456789L);
        assertEquals(0L, result % (24L * 60 * 60 * 1000));
    }
}
