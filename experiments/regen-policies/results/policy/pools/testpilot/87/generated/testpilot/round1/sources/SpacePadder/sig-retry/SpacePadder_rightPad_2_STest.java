package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_rightPad_2_STest {

    @Test
    public void testRightPad() {
        // 1. Pad when the string is shorter than the desired length
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.rightPad(sb1, "abc", 5);
        assertEquals("abc  ", sb1.toString());

        // 2. No padding when the string length equals the desired length
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.rightPad(sb2, "hello", 5);
        assertEquals("hello", sb2.toString());

        // 3. No padding (and no truncation) when the string is longer than the desired length
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.rightPad(sb3, "longer", 3);
        assertEquals("longer", sb3.toString());

        // 4. Null input string should be treated as an empty string and padded accordingly
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.rightPad(sb4, null, 4);
        assertEquals("    ", sb4.toString());

        // 5. Null input string with padding required
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.rightPad(sb5, null, 6);
        assertEquals("      ", sb5.toString());
    }
}
