package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_rightPad_2_STest {

    @Test
    public void testRightPad() {
        // 1. String shorter than desired length – should be padded with spaces.
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.rightPad(sb1, "ab", 5);
        assertEquals("ab   ", sb1.toString());

        // 2. String exactly the desired length – no padding added.
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.rightPad(sb2, "abcd", 4);
        assertEquals("abcd", sb2.toString());

        // 3. String longer than desired length – should be appended unchanged (no truncation).
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.rightPad(sb3, "abcdef", 4);
        assertEquals("abcdef", sb3.toString());

        // 4. Null input string – treated as empty and padded to the desired length.
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.rightPad(sb4, null, 3);
        assertEquals("   ", sb4.toString());

        // 5. Desired length zero – should simply append the string without padding.
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.rightPad(sb5, "x", 0);
        assertEquals("x", sb5.toString());
    }
}
