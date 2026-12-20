package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_rightPad_2_STest {

    @Test
    public void testRightPad() {
        // 1. String shorter than desired length – should be padded with spaces on the right
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.rightPad(sb1, "abc", 6);
        assertEquals("abc   ", sb1.toString());

        // 2. String exactly the desired length – should be unchanged
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.rightPad(sb2, "hello", 5);
        assertEquals("hello", sb2.toString());

        // 3. String longer than desired length – should be unchanged (no truncation)
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.rightPad(sb3, "longer", 3);
        assertEquals("longer", sb3.toString());

        // 4. Empty string with a positive desired length – should produce only spaces
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.rightPad(sb4, "", 4);
        assertEquals("    ", sb4.toString());

        // 5. Desired length zero – should result in the original string only
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.rightPad(sb5, "data", 0);
        assertEquals("data", sb5.toString());
    }
}
