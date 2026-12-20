package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /** Helper to count the number of space characters in a string. */
    private int countSpaces(String s) {
        int cnt = 0;
        for (char c : s.toCharArray()) {
            if (c == ' ') cnt++;
        }
        return cnt;
    }

    @Test
    public void testLeftPad_NullString_WithPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 5);
        assertEquals("     ", buf.toString()); // 5 spaces
        assertEquals(5, countSpaces(buf.toString()));
    }

    @Test
    public void testLeftPad_NullString_NoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 0);
        assertEquals("", buf.toString());
    }

    @Test
    public void testLeftPad_StringShorterThanDesired() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "abc", 6);
        // Expect 3 spaces followed by "abc"
        assertEquals("   abc", buf.toString());
        assertEquals(3, countSpaces(buf.toString()));
        assertTrue(buf.toString().endsWith("abc"));
    }

    @Test
    public void testLeftPad_StringEqualsDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "hello", 5);
        assertEquals("hello", buf.toString());
    }

    @Test
    public void testLeftPad_StringLongerThanDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "longerString", 5);
        // No padding should be added, original string kept as‑is
        assertEquals("longerString", buf.toString());
    }

    @Test
    public void testRightPad_NullString_WithPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 4);
        assertEquals("    ", buf.toString());
        assertEquals(4, countSpaces(buf.toString()));
    }

    @Test
    public void testRightPad_NullString_NoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 0);
        assertEquals("", buf.toString());
    }

    @Test
    public void testRightPad_StringShorterThanDesired() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "xy", 5);
        // Expect "xy" followed by 3 spaces
        assertEquals("xy   ", buf.toString());
        assertEquals(3, countSpaces(buf.toString()));
        assertTrue(buf.toString().startsWith("xy"));
    }

    @Test
    public void testRightPad_StringEqualsDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "world", 5);
        assertEquals("world", buf.toString());
    }

    @Test
    public void testRightPad_StringLongerThanDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "exceeds", 4);
        // No padding, original string stays
        assertEquals("exceeds", buf.toString());
    }

    // -----------------------------------------------------------------
    // Tests for the low‑level spacePad method
    // -----------------------------------------------------------------

    @Test
    public void testSpacePad_LengthZero() {
        StringBuilder sb = new StringBuilder("init");
        SpacePadder.spacePad(sb, 0);
        assertEquals("init", sb.toString());
    }

    @Test
    public void testSpacePad_SingleSpaces() {
        for (int len = 1; len <= 8; len++) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(len, sb.length());
            assertEquals(len, countSpaces(sb.toString()));
        }
    }

    @Test
    public void testSpacePad_PowerOfTwoLengths() {
        int[] powers = {1, 2, 4, 8, 16, 32, 64, 128};
        for (int len : powers) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(len, sb.length());
            assertEquals(len, countSpaces(sb.toString()));
        }
    }

    @Test
    public void testSpacePad_NonPowerOfTwoLengths() {
        int[] lengths = {3, 5, 7, 9, 15, 17, 31, 33, 45, 63, 65, 100};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals("Failed for length " + len, len, sb.length());
            assertEquals("Failed for length " + len, len, countSpaces(sb.toString()));
        }
    }

    @Test
    public void testSpacePad_CombinedWithLeftPad() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "test", 10);
        // Expected: 6 spaces + "test"
        assertEquals("      test", buf.toString());
        assertEquals(6, countSpaces(buf.toString()));
        assertTrue(buf.toString().endsWith("test"));
    }

    @Test
    public void testSpacePad_CombinedWithRightPad() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "data", 9);
        // Expected: "data" + 5 spaces
        assertEquals("data     ", buf.toString());
        assertEquals(5, countSpaces(buf.toString()));
        assertTrue(buf.toString().startsWith("data"));
    }

    @Test
    public void testSpacePad_MultipleCallsAccumulateCorrectly() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 10);
        SpacePadder.spacePad(sb, 22);
        // Total expected spaces = 32
        assertEquals(32, sb.length());
        assertEquals(32, countSpaces(sb.toString()));
    }

    @Test
    public void testSpacePad_ExactBoundaryCases() {
        // Length exactly 32 should use the fast path (append SPACES[5] once)
        StringBuilder sb32 = new StringBuilder();
        SpacePadder.spacePad(sb32, 32);
        assertEquals(32, sb32.length());
        assertEquals(32, countSpaces(sb32.toString()));
        // Length 31 should use the bit‑mask loop only
        StringBuilder sb31 = new StringBuilder();
        SpacePadder.spacePad(sb31, 31);
        assertEquals(31, sb31.length());
        assertEquals(31, countSpaces(sb31.toString()));
    }
}
