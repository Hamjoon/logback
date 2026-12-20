package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_leftPad_1_SBTest {

    @Test
    public void testLeftPad() {
        // Case 1: string shorter than desired length -> padded with spaces on the left
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.leftPad(sb1, "abc", 5);
        assertEquals("  abc", sb1.toString());

        // Case 2: null string -> only spaces are added
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.leftPad(sb2, null, 4);
        assertEquals("    ", sb2.toString());

        // Case 3: string longer than desired length -> no padding, string appended as‑is
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.leftPad(sb3, "hello", 3);
        assertEquals("hello", sb3.toString());

        // Case 4: empty string with positive desired length -> only spaces are added
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.leftPad(sb4, "", 2);
        assertEquals("  ", sb4.toString());
    }
}
