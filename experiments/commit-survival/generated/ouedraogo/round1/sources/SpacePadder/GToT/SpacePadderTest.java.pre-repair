package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadderTest {

    /* ----------------------------------------------------------------------
     * Helper method to generate a string consisting of n spaces.
     * ---------------------------------------------------------------------- */
    private String nSpaces(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    /* ----------------------------------------------------------------------
     * Tests for spacePad(StringBuilder, int)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSpacePadZeroLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 0);
        assertEquals("", sb.toString());
    }

    @Test
    public void testSpacePadExactPowersOfTwo() {
        assertEquals(nSpaces(1), pad(1));
        assertEquals(nSpaces(2), pad(2));
        assertEquals(nSpaces(4), pad(4));
        assertEquals(nSpaces(8), pad(8));
        assertEquals(nSpaces(16), pad(16));
        assertEquals(nSpaces(32), pad(32));
    }

    @Test
    public void testSpacePadMixedLengths() {
        assertEquals(nSpaces(3), pad(3));   // 1 + 2
        assertEquals(nSpaces(5), pad(5));   // 1 + 4
        assertEquals(nSpaces(7), pad(7));   // 1 + 2 + 4
        assertEquals(nSpaces(10), pad(10)); // 2 + 8
        assertEquals(nSpaces(31), pad(31)); // 1+2+4+8+16
    }

    @Test
    public void testSpacePadLargeLength() {
        // 32 + 1 = 33 spaces
        assertEquals(nSpaces(33), pad(33));
        // 64 = 2 * 32 spaces
        assertEquals(nSpaces(64), pad(64));
    }

    @Test
    public void testSpacePadNegativeLength() {
        // According to the implementation, -1 will be treated as all low‑order bits set.
        // It will therefore append 1+2+4+8+16 = 31 spaces.
        assertEquals(nSpaces(31), pad(-1));
    }

    @Test(expected = NullPointerException.class)
    public void testSpacePadNullStringBuilder() {
        SpacePadder.spacePad(null, 5);
    }

    private String pad(int length) {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, length);
        return sb.toString();
    }

    /* ----------------------------------------------------------------------
     * Tests for leftPad(StringBuilder, String, int)
     * ---------------------------------------------------------------------- */

    @Test
    public void testLeftPadBasic() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abc", 5);
        assertEquals("  abc", sb.toString());
    }

    @Test
    public void testLeftPadNoPaddingWhenStringLonger() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abcdef", 3);
        assertEquals("abcdef", sb.toString());
    }

    @Test
    public void testLeftPadNullString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, null, 4);
        assertEquals("    ", sb.toString());
    }

    @Test
    public void testLeftPadDesiredLengthZero() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "x", 0);
        assertEquals("x", sb.toString());
    }

    @Test
    public void testLeftPadNegativeDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "a", -5);
        assertEquals("a", sb.toString());

        StringBuilder sb2 = new StringBuilder();
        SpacePadder.leftPad(sb2, null, -5);
        assertEquals("", sb2.toString());
    }

    @Test
    public void testLeftPadEmptyString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "", 3);
        assertEquals("   ", sb.toString());
    }

    /* ----------------------------------------------------------------------
     * Tests for rightPad(StringBuilder, String, int)
     * ---------------------------------------------------------------------- */

    @Test
    public void testRightPadBasic() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "abc", 5);
        assertEquals("abc  ", sb.toString());
    }

    @Test
    public void testRightPadNoPaddingWhenStringLonger() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "abcdef", 3);
        assertEquals("abcdef", sb.toString());
    }

    @Test
    public void testRightPadNullString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, null, 4);
        assertEquals("    ", sb.toString());
    }

    @Test
    public void testRightPadDesiredLengthZero() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "x", 0);
        assertEquals("x", sb.toString());
    }

    @Test
    public void testRightPadNegativeDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "a", -5);
        assertEquals("a", sb.toString());

        StringBuilder sb2 = new StringBuilder();
        SpacePadder.rightPad(sb2, null, -5);
        assertEquals("", sb2.toString());
    }

    @Test
    public void testRightPadEmptyString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "", 3);
        assertEquals("   ", sb.toString());
    }
}
