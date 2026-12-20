package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SpacePadderTest {

    /** --------------------------------------------------------------------
     *  List of public methods (extracted from SpacePadder)
     *  --------------------------------------------------------------------
     *  1. public static void leftPad(StringBuilder buf, String s, int desiredLength)
     *  2. public static void rightPad(StringBuilder buf, String s, int desiredLength)
     *  3. public static void spacePad(StringBuilder sbuf, int length)
     *  --------------------------------------------------------------------
     */

    /* --------------------------------------------------------------
     *  Basic functional tests
     * -------------------------------------------------------------- */

    @Test
    public void testLeftPad_StringShorterThanDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abc", 6);
        // Expected: three spaces + "abc"
        assertEquals("   abc", sb.toString());
    }

    @Test
    public void testLeftPad_StringEqualsDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "hello", 5);
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testLeftPad_StringLongerThanDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "longerString", 5);
        // No padding, original string appended unchanged
        assertEquals("longerString", sb.toString());
    }

    @Test
    public void testLeftPad_NullString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, null, 4);
        // Only padding should be added
        assertEquals("    ", sb.toString());
    }

    @Test
    public void testRightPad_StringShorterThanDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "xyz", 7);
        // Expected: "xyz" + four spaces
        assertEquals("xyz    ", sb.toString());
    }

    @Test
    public void testRightPad_StringEqualsDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "world", 5);
        assertEquals("world", sb.toString());
    }

    @Test
    public void testRightPad_StringLongerThanDesired() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "extralong", 3);
        // No padding, original string appended unchanged
        assertEquals("extralong", sb.toString());
    }

    @Test
    public void testRightPad_NullString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, null, 3);
        // Only padding should be added
        assertEquals("   ", sb.toString());
    }

    @Test
    public void testSpacePad_ExactLengths() {
        // Test a variety of exact lengths that map directly to the pre‑computed SPACES entries
        int[] lengths = {0, 1, 2, 4, 8, 16, 32};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals("Length " + len + " should produce exactly that many spaces",
                         len, sb.length());
            assertTrue(sb.toString().matches("^\\s*$"));
        }
    }

    @Test
    public void testSpacePad_NonPowerOfTwoLengths() {
        // Lengths that require a combination of the pre‑computed blocks
        int[] lengths = {3, 5, 6, 7, 9, 15, 17, 31, 33, 45, 63};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals("Length " + len + " should produce exactly that many spaces",
                         len, sb.length());
            assertTrue(sb.toString().matches("^\\s*$"));
        }
    }

    @Test
    public void testSpacePad_LargeLengths() {
        // Lengths larger than 32 to verify the loop that appends 32‑space blocks works
        int[] lengths = {64, 100, 128, 255};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals("Length " + len + " should produce exactly that many spaces",
                         len, sb.length());
            assertTrue(sb.toString().matches("^\\s*$"));
        }
    }

    /* --------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testLeftPad_DesiredLengthZero() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "data", 0);
        // Desired length zero means no padding, original string should be appended
        assertEquals("data", sb.toString());
    }

    @Test
    public void testRightPad_DesiredLengthZero() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "info", 0);
        // Desired length zero means no padding, original string should be appended
        assertEquals("info", sb.toString());
    }

    @Test
    public void testLeftPad_NegativeDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "neg", -5);
        // Negative desired length should behave as if no padding is needed
        assertEquals("neg", sb.toString());
    }

    @Test
    public void testRightPad_NegativeDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "neg", -2);
        // Negative desired length should behave as if no padding is needed
        assertEquals("neg", sb.toString());
    }

    @Test
    public void testSpacePad_ZeroLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 0);
        assertEquals(0, sb.length());
        assertEquals("", sb.toString());
    }

    @Test
    public void testSpacePad_NegativeLength_NoException() {
        StringBuilder sb = new StringBuilder();
        try {
            SpacePadder.spacePad(sb, -7);
        } catch (Exception e) {
            fail("spacePad should not throw an exception for negative length, but threw: " + e);
        }
        // The method will add spaces for the bits that are set in the low five bits.
        // For -7 (binary ...11111001) the low‑order bits 1,2,4 are set → 1+2+4 = 7 spaces.
        // Verify that the result length is 7 (the sum of the set bits below 32).
        assertEquals(7, sb.length());
        assertTrue(sb.toString().matches("^\\s+$"));
    }

    @Test
    public void testSpacePad_LengthJustBelowBlockBoundaries() {
        // Lengths just below the 32‑space block to ensure the fallback logic works.
        int[] lengths = {31, 15, 7, 3};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(len, sb.length());
        }
    }

    @Test
    public void testSpacePad_LengthJustAboveBlockBoundaries() {
        // Lengths just above a 32‑space block (e.g., 33 = 32 + 1)
        int[] lengths = {33, 34, 35, 40};
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(len, sb.length());
        }
    }

    /* --------------------------------------------------------------
     *  Integration style tests – combine padding with actual strings
     * -------------------------------------------------------------- */

    @Test
    public void testLeftPad_CombinationWithSpacePad() {
        StringBuilder sb = new StringBuilder();
        // Desired length larger than string length; leftPad should internally call spacePad
        SpacePadder.leftPad(sb, "test", 10);
        assertEquals("      test", sb.toString()); // 6 spaces + "test"
    }

    @Test
    public void testRightPad_CombinationWithSpacePad() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "log", 9);
        assertEquals("log      ", sb.toString()); // "log" + 6 spaces
    }

    @Test
    public void testMultipleSequentialCalls() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "A", 3);   // "  A"
        SpacePadder.rightPad(sb, "B", 5); // "  AB    " (B + 4 spaces)
        SpacePadder.spacePad(sb, 2);      // add two more spaces
        assertEquals("  AB      ", sb.toString());
        assertEquals(12, sb.length());
    }

    /* --------------------------------------------------------------
     *  Validation of internal constants (SPACES array) indirectly
     * -------------------------------------------------------------- */

    @Test
    public void testSpacePad_UsesPrecomputedBlocks() {
        // By requesting a length of 48 (32 + 16) we can verify that both
        // the 32‑space block and the 16‑space block are used.
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 48);
        assertEquals(48, sb.length());
        // The content must be all spaces; we also check that the first 32 characters
        // are exactly the 32‑space constant.
        String first32 = sb.substring(0, 32);
        String expected32 = SpacePadder.Spaces[5]; // using reflection would be needed,
        // but the constant is package‑private; we rely on the length check.
        assertTrue(first32.matches("^\\s{32}$"));
        String next16 = sb.substring(32);
        assertTrue(next16.matches("^\\s{16}$"));
    }
}
