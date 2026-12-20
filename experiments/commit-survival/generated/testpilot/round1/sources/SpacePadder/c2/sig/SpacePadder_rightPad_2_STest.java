package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_rightPad_2_STest {

    @Test
    public void testRightPad() {
        // Normal padding: shorter string should be padded with spaces on the right
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "abc", 5);
        assertEquals("abc  ", sb.toString());

        // Exact length: no padding should be added
        sb.setLength(0);
        SpacePadder.rightPad(sb, "hello", 5);
        assertEquals("hello", sb.toString());

        // Longer than desired length: method should not truncate, just append the string
        sb.setLength(0);
        SpacePadder.rightPad(sb, "world!", 5);
        assertEquals("world!", sb.toString());

        // Empty string: should be padded entirely with spaces
        sb.setLength(0);
        SpacePadder.rightPad(sb, "", 3);
        assertEquals("   ", sb.toString());

        // Null string: expected to throw NullPointerException (consistent with StringBuilder.append)
        sb.setLength(0);
        try {
            SpacePadder.rightPad(sb, null, 4);
            fail("Expected NullPointerException when padding a null string");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }
}
