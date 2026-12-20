package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    // -----------------------------------------------------------------------
    // Helper utilities
    // -----------------------------------------------------------------------

    /**
     * Returns a string consisting of {@code count} space characters.
     */
    private String spaces(int count) {
        char[] arr = new char[count];
        for (int i = 0; i < count; i++) {
            arr[i] = ' ';
        }
        return new String(arr);
    }

    // -----------------------------------------------------------------------
    // Tests for spacePad(...)
    // -----------------------------------------------------------------------

    @Test
    public void testSpacePadZeroLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 0);
        assertEquals("", sb.toString());
    }

    @Test
    public void testSpacePadSingleLengths() {
        for (int len = 1; len <= 8; len++) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(len, sb.length());
            assertEquals(spaces(len), sb.toString());
        }
    }

    @Test
    public void testSpacePadMixedBitLengths() {
        // Test a few lengths that trigger the bit‑mask logic (e.g., 3 = 2+1, 5 = 4+1, 7 = 4+2+1)
        int[] lengths = {3, 5, 7, 9, 15, 17, 31};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals("Incorrect length for " + len, len, sb.length());
            assertEquals("Incorrect padding for " + len, spaces(len), sb.toString());
        }
    }

    @Test
    public void testSpacePadBoundaryAndBeyond() {
        int[] lengths = {16, 32, 33, 63, 64, 65, 100};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals("Length mismatch for " + len, len, sb.length());
            assertEquals("Content mismatch for " + len, spaces(len), sb.toString());
        }
    }

    @Test
    public void testSpacePadLargeLengthsMultipleOf32() {
        int[] lengths = {32, 64, 96, 128};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(len, sb.length());
            assertEquals(spaces(len), sb.toString());
        }
    }

    // -----------------------------------------------------------------------
    // Tests for leftPad(...)
    // -----------------------------------------------------------------------

    @Test
    public void testLeftPadStringShorterThanDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abc", 6);
        // Expected: 3 spaces + "abc"
        assertEquals("   abc", sb.toString());
    }

    @Test
    public void testLeftPadStringEqualToDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "hello", 5);
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testLeftPadStringLongerThanDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "extralong", 5);
        // No padding, original string kept intact
        assertEquals("extralong", sb.toString());
    }

    @Test
    public void testLeftPadNullString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, null, 4);
        assertEquals("    ", sb.toString());
    }

    @Test
    public void testLeftPadEmptyString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "", 3);
        assertEquals("   ", sb.toString());
    }

    @Test
    public void testLeftPadDesiredLengthZero() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "data", 0);
        assertEquals("data", sb.toString());
    }

    @Test
    public void testLeftPadNegativeDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "test", -5);
        // Negative desired length behaves like no padding
        assertEquals("test", sb.toString());
    }

    // -----------------------------------------------------------------------
    // Tests for rightPad(...)
    // -----------------------------------------------------------------------

    @Test
    public void testRightPadStringShorterThanDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "xyz", 5);
        // Expected: "xyz" + 2 spaces
        assertEquals("xyz  ", sb.toString());
    }

    @Test
    public void testRightPadStringEqualToDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "world", 5);
        assertEquals("world", sb.toString());
    }

    @Test
    public void testRightPadStringLongerThanDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "longerthandesired", 5);
        // No padding, original string kept intact
        assertEquals("longerthandesired", sb.toString());
    }

    @Test
    public void testRightPadNullString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, null, 3);
        assertEquals("   ", sb.toString());
    }

    @Test
    public void testRightPadEmptyString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "", 2);
        assertEquals("  ", sb.toString());
    }

    @Test
    public void testRightPadDesiredLengthZero() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "data", 0);
        assertEquals("data", sb.toString());
    }

    @Test
    public void testRightPadNegativeDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "test", -4);
        // Negative desired length behaves like no padding
        assertEquals("test", sb.toString());
    }

    // -----------------------------------------------------------------------
    // Combined behaviour tests
    // -----------------------------------------------------------------------

    @Test
    public void testLeftAndRightPadCombined() {
        StringBuilder sbLeft = new StringBuilder();
        StringBuilder sbRight = new StringBuilder();

        SpacePadder.leftPad(sbLeft, "A", 4);   // Expected "   A"
        SpacePadder.rightPad(sbRight, "A", 4); // Expected "A   "

        assertEquals("   A", sbLeft.toString());
        assertEquals("A   ", sbRight.toString());
    }

    @Test
    public void testMultipleSequentialPads() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "X", 2);   // " X"
        SpacePadder.rightPad(sb, "Y", 5); // " XY  "

        // After leftPad: " X", after rightPad (desired 5) we have " XY  "
        assertEquals(" XY  ", sb.toString());
    }

    // -----------------------------------------------------------------------
    // Edge case verification for internal SPACES array usage
    // -----------------------------------------------------------------------

    @Test
    public void testSpacePadUsesAllPredefinedBlocks() {
        // Length 63 = 32 + 16 + 8 + 4 + 2 + 1
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 63);
        assertEquals(63, sb.length());
        assertEquals(spaces(63), sb.toString());
    }

    @Test
    public void testSpacePadExact32Multiple() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 96); // 32 * 3
        assertEquals(96, sb.length());
        assertEquals(spaces(96), sb.toString());
    }
}
