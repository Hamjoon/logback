package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_leftPad_1_SBTest {

    @Test
    public void testLeftPad() {
        // 1. Normal padding when string is shorter than desired length
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.leftPad(sb1, "abc", 5);
        assertEquals("  abc", sb1.toString());

        // 2. No padding when string length equals desired length
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.leftPad(sb2, "test", 4);
        assertEquals("test", sb2.toString());

        // 3. No padding when string length exceeds desired length (should not truncate)
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.leftPad(sb3, "abcdef", 4);
        assertEquals("abcdef", sb3.toString());

        // 4. Null string should result in only spaces
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.leftPad(sb4, null, 3);
        assertEquals("   ", sb4.toString());

        // 5. Empty string should be padded like a null string
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.leftPad(sb5, "", 2);
        assertEquals("  ", sb5.toString());

        // 6. Desired length zero should produce just the original string (or nothing if null)
        StringBuilder sb6 = new StringBuilder();
        SpacePadder.leftPad(sb6, "xyz", 0);
        assertEquals("xyz", sb6.toString());

        StringBuilder sb7 = new StringBuilder();
        SpacePadder.leftPad(sb7, null, 0);
        assertEquals("", sb7.toString());
    }
}
