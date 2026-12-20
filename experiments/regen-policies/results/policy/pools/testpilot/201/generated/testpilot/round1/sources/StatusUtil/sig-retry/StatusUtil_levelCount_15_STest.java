package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_levelCount_15_STest {

    @Test
    public void testLevelCount() {
        StatusUtil util = new StatusUtil();

        // Scenario 1: simple overlapping bits
        int level1 = 0b1010;          // bits 1 and 3 set
        long threshold1 = 0b1100L;    // bits 2 and 3 set
        // Expected: only bit 3 overlaps -> count = 1
        int expected1 = Long.bitCount(((long) level1) & threshold1);
        assertEquals("Overlap of bits 1 and 3 with threshold 2 and 3 should be 1",
                expected1, util.levelCount(level1, threshold1));

        // Scenario 2: no overlapping bits
        int level2 = 0b0010;          // bit 1 set
        long threshold2 = 0b1000L;    // bit 3 set
        int expected2 = Long.bitCount(((long) level2) & threshold2);
        assertEquals("No overlapping bits should yield 0",
                expected2, util.levelCount(level2, threshold2));

        // Scenario 3: all bits overlap
        int level3 = 0b1111;          // bits 0‑3 set
        long threshold3 = 0b1111L;    // bits 0‑3 set
        int expected3 = Long.bitCount(((long) level3) & threshold3);
        assertEquals("All bits overlap should yield 4",
                expected3, util.levelCount(level3, threshold3));

        // Scenario 4: threshold contains bits beyond int range (should be ignored)
        int level4 = 0b0101;          // bits 0 and 2 set
        long threshold4 = 0b1_0000_0000_0000_0000L; // bit 48 set, outside int range
        int expected4 = Long.bitCount(((long) level4) & threshold4);
        assertEquals("Bits outside int range must not affect the count",
                expected4, util.levelCount(level4, threshold4));

        // Scenario 5: level is zero
        int level5 = 0;
        long threshold5 = 0b10101L;
        int expected5 = Long.bitCount(((long) level5) & threshold5);
        assertEquals("Zero level should always yield 0",
                expected5, util.levelCount(level5, threshold5));
    }
}
