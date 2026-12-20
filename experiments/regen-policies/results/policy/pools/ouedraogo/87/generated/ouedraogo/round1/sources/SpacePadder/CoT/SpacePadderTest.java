package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadderTest {

    /* ----------------------------------------------------------------------
     * List of public methods in SpacePadder
     * ----------------------------------------------------------------------
     * 1. public static void leftPad(StringBuilder buf, String s, int desiredLength)
     * 2. public static void rightPad(StringBuilder buf, String s, int desiredLength)
     * 3. public static void spacePad(StringBuilder sbuf, int length)
     * ---------------------------------------------------------------------- */

    /* --------------------------- Basic Tests --------------------------- */

    @Test
    public void testLeftPadBasic() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abc", 5);
        assertEquals("  abc", sb.toString()); // 2 spaces + "abc"
    }

    @Test
    public void testLeftPadNoPaddingWhenStringLonger() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abcdef", 3);
        assertEquals("abcdef", sb.toString()); // no truncation, no padding
    }

    @Test
    public void testLeftPadNullString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, null, 4);
        assertEquals("    ", sb.toString()); // 4 spaces
    }

    @Test(expected = NullPointerException.class)
    public void testLeftPadNullBufferThrows() {
        SpacePadder.leftPad(null, "test", 5);
    }

    @Test
    public void testRightPadBasic() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "xyz", 5);
        assertEquals("xyz  ", sb.toString()); // "xyz" + 2 spaces
    }

    @Test
    public void testRightPadNoPaddingWhenStringLonger() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "longstring", 5);
        assertEquals("longstring", sb.toString()); // no truncation, no padding
    }

    @Test
    public void testRightPadNullString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, null, 3);
        assertEquals("   ", sb.toString()); // 3 spaces
    }

    @Test(expected = NullPointerException.class)
    public void testRightPadNullBufferThrows() {
        SpacePadder.rightPad(null, "test", 5);
    }

    @Test
    public void testSpacePadExact32() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 32);
        assertEquals(repeat(' ', 32), sb.toString());
    }

    @Test
    public void testSpacePadMultipleAndBitwiseCombination() {
        StringBuilder sb = new StringBuilder();
        // 70 = 32 + 32 + 4 + 2
        SpacePadder.spacePad(sb, 70);
        assertEquals(repeat(' ', 32 + 32 + 4 + 2), sb.toString());
    }

    @Test
    public void testSpacePadZeroLength() {
        StringBuilder sb = new StringBuilder("prefix");
        SpacePadder.spacePad(sb, 0);
        assertEquals("prefix", sb.toString()); // unchanged
    }

    @Test
    public void testSpacePadNegativeLength() {
        StringBuilder sb = new StringBuilder();
        // For length = -1, low‑order bits 0‑4 are all set (1+2+4+8+16 = 31)
        SpacePadder.spacePad(sb, -1);
        assertEquals(repeat(' ', 31), sb.toString());
    }

    /* -------------------- Edge‑Case & Exception Tests -------------------- */

    @Test
    public void testLeftPadDesiredLengthExactlyStringLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "data", 4);
        assertEquals("data", sb.toString()); // no padding
    }

    @Test
    public void testRightPadDesiredLengthExactlyStringLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "data", 4);
        assertEquals("data", sb.toString()); // no padding
    }

    @Test
    public void testLeftPadEmptyString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "", 3);
        assertEquals(repeat(' ', 3), sb.toString());
    }

    @Test
    public void testRightPadEmptyString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "", 3);
        assertEquals(repeat(' ', 3), sb.toString());
    }

    @Test
    public void testSpacePadLargeLength() {
        StringBuilder sb = new StringBuilder();
        int large = 1000; // covers many iterations of the while‑loop
        SpacePadder.spacePad(sb, large);
        assertEquals(repeat(' ', large), sb.toString());
    }

    /* --------------------------- Helper Method --------------------------- */

    private static String repeat(char ch, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
}
