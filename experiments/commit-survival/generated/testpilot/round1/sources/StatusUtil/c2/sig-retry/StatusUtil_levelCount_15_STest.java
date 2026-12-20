package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_levelCount_15_STest {

    @Test
    public void testLevelCount() {
        // Create an instance of StatusUtil (the method under test is non‑static)
        StatusUtil statusUtil = new StatusUtil();

        // Build a threshold that enables INFO and WARN levels only
        long infoWarnThreshold = (1L << Status.INFO) | (1L << Status.WARN);

        // From INFO we should see both INFO and WARN enabled → count = 2
        assertEquals(2, statusUtil.levelCount(Status.INFO, infoWarnThreshold));

        // From WARN we should see only WARN enabled → count = 1
        assertEquals(1, statusUtil.levelCount(Status.WARN, infoWarnThreshold));

        // From ERROR we should see none enabled → count = 0
        assertEquals(0, statusUtil.levelCount(Status.ERROR, infoWarnThreshold));

        // Build a threshold that enables all three levels
        long allLevelsThreshold = (1L << Status.INFO) | (1L << Status.WARN) | (1L << Status.ERROR);

        // From INFO we should see INFO, WARN and ERROR → count = 3
        assertEquals(3, statusUtil.levelCount(Status.INFO, allLevelsThreshold));

        // From WARN we should see WARN and ERROR → count = 2
        assertEquals(2, statusUtil.levelCount(Status.WARN, allLevelsThreshold));

        // From ERROR we should see only ERROR → count = 1
        assertEquals(1, statusUtil.levelCount(Status.ERROR, allLevelsThreshold));

        // Zero threshold disables everything → count = 0 for any start level
        assertEquals(0, statusUtil.levelCount(Status.INFO, 0L));
        assertEquals(0, statusUtil.levelCount(Status.WARN, 0L));
        assertEquals(0, statusUtil.levelCount(Status.ERROR, 0L));
    }
}
