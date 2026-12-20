package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_rightPad_2_SBTest {

    @Test
    public void testRightPad() {
        // 1. Normal string shorter than desired length
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.rightPad(sb1, "abc", 5);
        assertEquals("abc  ", sb1.toString());

        // 2. String exactly the desired length
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.rightPad(sb2, "hello", 5);
        assertEquals("hello", sb2.toString());

        // 3. String longer than desired length (no truncation, no padding)
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.rightPad(sb3, "world!", 5);
        assertEquals("world!", sb3.toString());

        // 4. Null string should result in only spaces
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.rightPad(sb4, null, 3);
        assertEquals("   ", sb4.toString());

        // 5. Empty string with padding
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.rightPad(sb5, "", 2);
        assertEquals("  ", sb5.toString());
    }
}
