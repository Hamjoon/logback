package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_rightPad_2_SBTest {

    @Test
    public void testRightPad() {
        // 1. Normal string shorter than desired length
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "abc", 5);
        assertEquals("abc  ", sb.toString());

        // 2. Null string should be treated as empty and padded
        sb.setLength(0);
        SpacePadder.rightPad(sb, null, 3);
        assertEquals("   ", sb.toString());

        // 3. String longer than desired length – no padding, original string kept
        sb.setLength(0);
        SpacePadder.rightPad(sb, "abcdef", 4);
        assertEquals("abcdef", sb.toString());

        // 4. Desired length equal to string length – no padding
        sb.setLength(0);
        SpacePadder.rightPad(sb, "xyz", 3);
        assertEquals("xyz", sb.toString());

        // 5. Desired length zero – string is appended unchanged
        sb.setLength(0);
        SpacePadder.rightPad(sb, "x", 0);
        assertEquals("x", sb.toString());

        // 6. Empty string with positive desired length – only spaces are added
        sb.setLength(0);
        SpacePadder.rightPad(sb, "", 2);
        assertEquals("  ", sb.toString());
    }
}
