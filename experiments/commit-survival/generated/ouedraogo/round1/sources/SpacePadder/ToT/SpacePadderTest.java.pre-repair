package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /** Helper that returns the number of space characters in the provided StringBuilder. */
    private int countSpaces(StringBuilder sb) {
        int count = 0;
        for (int i = 0; i < sb.length(); i++) {
            if (sb.charAt(i) == ' ') {
                count++;
            }
        }
        return count;
    }

    @Test
    public void leftPadAddsSpacesWhenStringShorterThanDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "abc", 6);
        // Expected: 3 spaces followed by "abc"
        assertEquals("   abc", buf.toString());
        assertEquals(3, countSpaces(buf));
    }

    @Test
    public void leftPadDoesNotAddSpacesWhenStringLengthEqualsDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "hello", 5);
        assertEquals("hello", buf.toString());
        assertEquals(0, countSpaces(buf));
    }

    @Test
    public void leftPadDoesNotAddSpacesWhenStringLongerThanDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "longer", 3);
        // No truncation – the method only pads, never cuts.
        assertEquals("longer", buf.toString());
        assertEquals(0, countSpaces(buf));
    }

    @Test
    public void leftPadHandlesNullStringByOnlyPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 4);
        assertEquals("    ", buf.toString());
        assertEquals(4, countSpaces(buf));
    }

    @Test
    public void rightPadAddsSpacesWhenStringShorterThanDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "xyz", 7);
        // Expected: "xyz" followed by 4 spaces
        assertEquals("xyz    ", buf.toString());
        assertEquals(4, countSpaces(buf));
    }

    @Test
    public void rightPadDoesNotAddSpacesWhenStringLengthEqualsDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "world", 5);
        assertEquals("world", buf.toString());
        assertEquals(0, countSpaces(buf));
    }

    @Test
    public void rightPadDoesNotAddSpacesWhenStringLongerThanDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "excessive", 4);
        // No truncation – only padding is performed.
        assertEquals("excessive", buf.toString());
        assertEquals(0, countSpaces(buf));
    }

    @Test
    public void rightPadHandlesNullStringByOnlyPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 5);
        assertEquals("     ", buf.toString());
        assertEquals(5, countSpaces(buf));
    }

    @Test
    public void spacePadAddsExactMultipleOf32Spaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.spacePad(buf, 64); // two blocks of 32 spaces
        assertEquals(64, buf.length());
        assertEquals(64, countSpaces(buf));
    }

    @Test
    public void spacePadCombinesBitMaskingForNonMultipleLengths() {
        StringBuilder buf = new StringBuilder();
        // 5 = 4 (2^2) + 1 (2^0) => should use SPACES[2] (4 spaces) + SPACES[0] (1 space)
        SpacePadder.spacePad(buf, 5);
        assertEquals(5, buf.length());
        assertEquals(5, countSpaces(buf));
        assertEquals("     ", buf.toString());
    }

    @Test
    public void spacePadZeroLengthLeavesBufferUnchanged() {
        StringBuilder buf = new StringBuilder("initial");
        SpacePadder.spacePad(buf, 0);
        assertEquals("initial", buf.toString());
    }

    @Test
    public void spacePadHandlesLargeLengthsWithMixedBlocks() {
        StringBuilder buf = new StringBuilder();
        // 78 = 2*32 + 8 + 4 + 2
        SpacePadder.spacePad(buf, 78);
        assertEquals(78, buf.length());
        assertEquals(78, countSpaces(buf));
    }

    @Test
    public void spacePadNegativeLengthUsesOnlyLowOrderBits() {
        StringBuilder buf = new StringBuilder();
        // For -1, low‑order 5 bits are all 1 => 1+2+4+8+16 = 31 spaces
        SpacePadder.spacePad(buf, -1);
        assertEquals(31, buf.length());
        assertEquals(31, countSpaces(buf));
        assertEquals("                               ", buf.toString()); // 31 spaces
    }

    @Test
    public void leftPadIntegratesSpacePadCorrectlyForComplexScenario() {
        StringBuilder buf = new StringBuilder();
        // Desired length 40, string length 7 => need 33 spaces (32 + 1)
        SpacePadder.leftPad(buf, "testing", 40);
        assertEquals(40, buf.length());
        assertEquals(33, countSpaces(buf));
        assertTrue(buf.toString().startsWith("                                 t"));
    }

    @Test
    public void rightPadIntegratesSpacePadCorrectlyForComplexScenario() {
        StringBuilder buf = new StringBuilder();
        // Desired length 50, string length 10 => need 40 spaces (32 + 8)
        SpacePadder.rightPad(buf, "logback", 50);
        assertEquals(50, buf.length());
        assertEquals(43, countSpaces(buf)); // "logback" has 7 chars, so 43 spaces
        assertTrue(buf.toString().endsWith("                                          "));
    }
}
