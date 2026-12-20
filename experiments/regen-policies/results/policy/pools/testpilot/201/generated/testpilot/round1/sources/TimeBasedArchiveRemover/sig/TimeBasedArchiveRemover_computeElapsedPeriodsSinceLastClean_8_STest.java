package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_STest {

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() throws Exception {
        // Create the remover instance
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // --------------------------------------------------------------------
        // Prepare internal state via reflection:
        //   period   = 1_000 ms  (i.e. 1 second)
        //   lastClean = 0 ms
        // --------------------------------------------------------------------
        Field periodField = TimeBasedArchiveRemover.class.getDeclaredField("period");
        periodField.setAccessible(true);
        periodField.setLong(remover, 1_000L);

        Field lastCleanField = TimeBasedArchiveRemover.class.getDeclaredField("lastClean");
        lastCleanField.setAccessible(true);
        lastCleanField.setLong(remover, 0L);

        // --------------------------------------------------------------------
        // Case 1: now = 2_500 ms → 2 full periods have elapsed (2500 / 1000 = 2)
        // --------------------------------------------------------------------
        int elapsed1 = remover.computeElapsedPeriodsSinceLastClean(2_500L);
        assertEquals("Two full periods should be reported", 2, elapsed1);

        // --------------------------------------------------------------------
        // Case 2: now = 1_000 ms → exactly one period elapsed
        // --------------------------------------------------------------------
        int elapsed2 = remover.computeElapsedPeriodsSinceLastClean(1_000L);
        assertEquals("Exactly one period should be reported", 1, elapsed2);

        // --------------------------------------------------------------------
        // Case 3: now = 999 ms → no full period has elapsed yet
        // --------------------------------------------------------------------
        int elapsed3 = remover.computeElapsedPeriodsSinceLastClean(999L);
        assertEquals("No full period should be reported", 0, elapsed3);
    }
}
