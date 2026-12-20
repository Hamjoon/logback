package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_8_STest {

    @Test
    public void testComputeElapsedPeriodsSinceLastClean() {
        // Create the remover and configure a 1‑second period (1000 ms)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setPeriod(1000L); // period = 1 second

        // First call – no previous clean period, should return 0
        int elapsed1 = remover.computeElapsedPeriodsSinceLastClean(5_000L); // 5 seconds
        assertEquals("First call should report 0 elapsed periods", 0, elapsed1);

        // Second call – 3 seconds later (8 seconds total). 
        // Expected elapsed periods = (8 / 1) - (5 / 1) = 3
        int elapsed2 = remover.computeElapsedPeriodsSinceLastClean(8_000L); // 8 seconds
        assertEquals("Second call should report 3 elapsed periods", 3, elapsed2);

        // Third call – still within the same period (8.4 seconds). 
        // No new period has started, so elapsed should be 0.
        int elapsed3 = remover.computeElapsedPeriodsSinceLastClean(8_400L); // 8.4 seconds
        assertEquals("Third call within same period should report 0 elapsed periods", 0, elapsed3);
    }
}
