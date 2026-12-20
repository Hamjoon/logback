package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_leftPad_1_STest {

    @Test
    public void testLeftPad() {
        // case 1: padding needed (desiredLength > string length)
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.leftPad(sb1, "abc", 5);
        assertEquals("  abc", sb1.toString());

        // case 2: exact length (no padding)
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.leftPad(sb2, "abcd", 4);
        assertEquals("abcd", sb2.toString());

        // case 3: string longer than desired length (no truncation, just append)
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.leftPad(sb3, "abcdef", 4);
        assertEquals("abcdef", sb3.toString());

        // case 4: empty string with padding
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.leftPad(sb4, "", 3);
        assertEquals("   ", sb4.toString());

        // case 5: zero desired length (should just append the string)
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.leftPad(sb5, "x", 0);
        assertEquals("x", sb5.toString());
    }
}
