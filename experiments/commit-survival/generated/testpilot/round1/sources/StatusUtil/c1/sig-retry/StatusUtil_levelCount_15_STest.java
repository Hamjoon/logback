package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#levelCount(int, long)}.
 *
 * The method interprets the {@code threshold} argument as a bit‑mask where each
 * bit position corresponds to a {@link Status} level (ERROR=0, WARN=1, INFO=2,
 * DEBUG=3, …). {@code levelCount} returns the number of bits that are set for
 * levels up to and including the supplied {@code level}.
 *
 * The original test used undefined constants (e.g. {@code Status.DEBUG}) and
 * called the non‑static {@code levelCount} method in a static way. Both issues
 * are fixed below.
 */
public class StatusUtil_levelCount_15_STest {

    @Test
    public void testLevelCount() {
        // Build a threshold that enables ERROR and INFO levels only.
        long threshold = (1L << Status.ERROR) | (1L << Status.INFO); // bits 0 and 2 set

        StatusUtil util = new StatusUtil();

        // level = DEBUG (3) → count bits for levels 0‑3 → both bits are set → 2
        int debugLevel = 3; // DEBUG is not defined in Status, use the numeric value directly
        assertEquals(2, util.levelCount(debugLevel, threshold));

        // level = INFO (2) → count bits for levels 0‑2 → both bits are set → 2
        assertEquals(2, util.levelCount(Status.INFO, threshold));

        // level = WARN (1) → count bits for levels 0‑1 → only ERROR bit set → 1
        assertEquals(1, util.levelCount(Status.WARN, threshold));

        // level = ERROR (0) → count bits for level 0 only → ERROR bit set → 1
        assertEquals(1, util.levelCount(Status.ERROR, threshold));

        // A threshold with no bits set should always return 0
        long emptyThreshold = 0L;
        assertEquals(0, util.levelCount(debugLevel, emptyThreshold));
        assertEquals(0, util.levelCount(Status.ERROR, emptyThreshold));
    }
}
