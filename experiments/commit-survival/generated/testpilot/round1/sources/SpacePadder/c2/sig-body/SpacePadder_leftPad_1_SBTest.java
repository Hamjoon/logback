package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_leftPad_1_SBTest {

    @Test
    public void testLeftPad() {
        // 1. null string, desired length > 0 -> only spaces
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.leftPad(sb1, null, 5);
        assertEquals("     ", sb1.toString());

        // 2. empty string, desired length > 0 -> only spaces
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.leftPad(sb2, "", 3);
        assertEquals("   ", sb2.toString());

        // 3. string shorter than desired length -> left‑pad with spaces
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.leftPad(sb3, "abc", 6);
        assertEquals("   abc", sb3.toString());

        // 4. string length equals desired length -> no padding
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.leftPad(sb4, "hello", 5);
        assertEquals("hello", sb4.toString());

        // 5. string longer than desired length -> no padding, original string only
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.leftPad(sb5, "longer", 3);
        assertEquals("longer", sb5.toString());

        // 6. desired length zero with a non‑null string -> original string only
        StringBuilder sb6 = new StringBuilder();
        SpacePadder.leftPad(sb6, "x", 0);
        assertEquals("x", sb6.toString());
    }
}
