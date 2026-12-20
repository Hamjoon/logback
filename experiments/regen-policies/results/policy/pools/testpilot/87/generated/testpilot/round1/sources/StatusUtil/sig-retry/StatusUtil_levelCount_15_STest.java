package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_levelCount_15_STest {

    @Test
    public void testLevelCount() {
        // Create an instance of StatusUtil because levelCount is an instance method
        StatusUtil util = new StatusUtil();

        // Build a threshold that enables INFO (bit 0) and WARN (bit 1) levels only
        long infoWarnMask = (1L << Status.INFO) | (1L << Status.WARN);

        // 1. From INFO (0) we should see both INFO and WARN enabled → count = 2
        assertEquals(2, util.levelCount(Status.INFO, infoWarnMask));

        // 2. From WARN (1) we should see only WARN enabled → count = 1
        assertEquals(1, util.levelCount(Status.WARN, infoWarnMask));

        // 3. From ERROR (2) we should see none enabled (ERROR not set) → count = 0
        assertEquals(0, util.levelCount(Status.ERROR, infoWarnMask));

        // 4. With an empty threshold no levels are enabled regardless of start level
        assertEquals(0, util.levelCount(Status.INFO, 0L));
        assertEquals(0, util.levelCount(Status.WARN, 0L));
        assertEquals(0, util.levelCount(Status.ERROR, 0L));

        // 5. Bits outside the defined status range must be ignored.
        // Use a high bit (e.g., bit 5) that does not correspond to any known level.
        long highBitMask = (1L << 5);
        assertEquals(0, util.levelCount(Status.INFO, highBitMask));
        assertEquals(0, util.levelCount(Status.WARN, highBitMask));
        assertEquals(0, util.levelCount(Status.ERROR, highBitMask));
    }
}
