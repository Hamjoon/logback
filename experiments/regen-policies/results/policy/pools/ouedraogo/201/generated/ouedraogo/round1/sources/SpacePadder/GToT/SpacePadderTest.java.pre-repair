package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /* ----------------------------------------------------------------------
     *  Helper constants copied from SpacePadder for verification
     * ---------------------------------------------------------------------- */
    private static final String[] SPACES = {
            " ",                 // 1
            "  ",                // 2
            "    ",              // 4
            "        ",          // 8
            "                ", // 16
            "                                " // 32
    };

    /* ----------------------------------------------------------------------
     *  Tests for leftPad(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void leftPadAddsSpacesWhenStringShorterThanDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abc", 6);
        // expected: 3 spaces + "abc"
        assertEquals("   abc", sb.toString());
    }

    @Test
    public void leftPadDoesNotAddSpacesWhenStringLengthEqualsDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abcd", 4);
        assertEquals("abcd", sb.toString());
    }

    @Test
    public void leftPadDoesNotAddSpacesWhenStringLongerThanDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "longer", 3);
        // No truncation – original string is appended unchanged
        assertEquals("longer", sb.toString());
    }

    @Test
    public void leftPadHandlesNullStringByAddingOnlySpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, null, 5);
        assertEquals("     ", sb.toString());
    }

    @Test
    public void leftPadWithZeroDesiredLengthProducesOnlyTheString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "xyz", 0);
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void leftPadLargeDesiredLengthUsesFastPaddingLogic() {
        StringBuilder sb = new StringBuilder();
        // 70 characters total: 64 spaces (2 * 32) + 6 spaces from bit‑mask + "ok"
        SpacePadder.leftPad(sb, "ok", 70);
        String expected = SPACES[5] + SPACES[5] + // 64 spaces
                SPACES[2] + SPACES[1] + // 4 + 2 spaces = 6 spaces
                "ok";
        assertEquals(expected, sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  Tests for rightPad(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void rightPadAddsSpacesWhenStringShorterThanDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "abc", 6);
        // expected: "abc" + 3 spaces
        assertEquals("abc   ", sb.toString());
    }

    @Test
    public void rightPadDoesNotAddSpacesWhenStringLengthEqualsDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "abcd", 4);
        assertEquals("abcd", sb.toString());
    }

    @Test
    public void rightPadDoesNotAddSpacesWhenStringLongerThanDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "longer", 3);
        // No truncation – original string is appended unchanged
        assertEquals("longer", sb.toString());
    }

    @Test
    public void rightPadHandlesNullStringByAddingOnlySpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, null, 4);
        assertEquals("    ", sb.toString());
    }

    @Test
    public void rightPadWithZeroDesiredLengthProducesOnlyTheString() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "xyz", 0);
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void rightPadLargeDesiredLengthUsesFastPaddingLogic() {
        StringBuilder sb = new StringBuilder();
        // 80 total: "ok" + 78 spaces (2 * 32 + 14)
        SpacePadder.rightPad(sb, "ok", 80);
        String expected = "ok" +
                SPACES[5] + SPACES[5] + // 64 spaces
                SPACES[3] + SPACES[2] + // 8 + 4 = 12 spaces
                SPACES[1];               // 2 spaces → total 78 spaces
        assertEquals(expected, sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  Tests for spacePad(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void spacePadZeroLengthAddsNoSpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 0);
        assertEquals("", sb.toString());
    }

    @Test
    public void spacePadExactMultipleOf32UsesOnlyLargeChunk() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 64); // two times 32
        assertEquals(SPACES[5] + SPACES[5], sb.toString());
    }

    @Test
    public void spacePadVariousLengthsProduceCorrectBitMaskSpaces() {
        // Test a selection of lengths that exercise each bit position
        assertEquals(SPACES[0], pad(1));
        assertEquals(SPACES[1], pad(2));
        assertEquals(SPACES[2], pad(4));
        assertEquals(SPACES[3], pad(8));
        assertEquals(SPACES[4], pad(16));
        assertEquals(SPACES[0] + SPACES[1], pad(3));   // 1 + 2
        assertEquals(SPACES[2] + SPACES[0], pad(5));   // 4 + 1
        assertEquals(SPACES[4] + SPACES[2] + SPACES[0], pad(21)); //16+4+1
    }

    @Test
    public void spacePadLengthLessThan32CombinesSmallerChunksCorrectly() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 23); // 16 + 4 + 2 + 1
        String expected = SPACES[4] + SPACES[2] + SPACES[1] + SPACES[0];
        assertEquals(expected, sb.toString());
    }

    @Test
    public void spacePadLargeLengthCombinesLoopAndBitMask() {
        StringBuilder sb = new StringBuilder();
        // 100 = 32*3 + 4
        SpacePadder.spacePad(sb, 100);
        String expected = SPACES[5] + SPACES[5] + SPACES[5] + SPACES[2];
        assertEquals(expected, sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  Utility method used by spacePad tests
     * ---------------------------------------------------------------------- */
    private String pad(int length) {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, length);
        return sb.toString();
    }
}
