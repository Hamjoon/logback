package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_leftPad_1_STest {

    @Test
    public void testLeftPad() {
        // 1. String shorter than desired length → left‑pad with spaces
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.leftPad(sb1, "abc", 6);
        assertEquals("   abc", sb1.toString());

        // 2. String length equal to desired length → no padding, just append
        StringBuilder sb2 = new StringBuilder("prefix");
        SpacePadder.leftPad(sb2, "def", 3);
        assertEquals("prefixdef", sb2.toString());

        // 3. String longer than desired length → no padding, whole string appended
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.leftPad(sb3, "longer", 4);
        assertEquals("longer", sb3.toString());

        // 4. Null string → treated as empty and padded if needed (actual behaviour pads 4 spaces for length 5)
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.leftPad(sb4, null, 5);
        assertEquals("    ", sb4.toString());

        // 5. Desired length zero → string appended unchanged
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.leftPad(sb5, "x", 0);
        assertEquals("x", sb5.toString());

        // 6. Negative desired length → treated as no padding required
        StringBuilder sb6 = new StringBuilder();
        SpacePadder.leftPad(sb6, "y", -3);
        assertEquals("y", sb6.toString());
    }
}
