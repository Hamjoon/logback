package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /* -------------------------------------------------------------
     *  leftPad tests
     * ------------------------------------------------------------- */

    @Test
    public void leftPad_nullStringGetsOnlyPadding() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, null, 5);
        assertEquals("     ", sb.toString()); // 5 spaces
    }

    @Test
    public void leftPad_stringShorterThanDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abc", 6);
        assertEquals("   abc", sb.toString()); // 3 spaces + "abc"
    }

    @Test
    public void leftPad_stringExactlyDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "hello", 5);
        assertEquals("hello", sb.toString());
    }

    @Test
    public void leftPad_stringLongerThanDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "exceeds", 3);
        // No padding, original string is kept unchanged
        assertEquals("exceeds", sb.toString());
    }

    @Test
    public void leftPad_emptyStringWithPadding() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "", 4);
        assertEquals("    ", sb.toString()); // 4 spaces
    }

    @Test
    public void leftPad_zeroDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "data", 0);
        assertEquals("data", sb.toString());
    }

    /* -------------------------------------------------------------
     *  rightPad tests
     * ------------------------------------------------------------- */

    @Test
    public void rightPad_nullStringGetsOnlyPadding() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, null, 4);
        assertEquals("    ", sb.toString()); // 4 spaces
    }

    @Test
    public void rightPad_stringShorterThanDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "xyz", 5);
        assertEquals("xyz  ", sb.toString()); // "xyz" + 2 spaces
    }

    @Test
    public void rightPad_stringExactlyDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "world", 5);
        assertEquals("world", sb.toString());
    }

    @Test
    public void rightPad_stringLongerThanDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "longerString", 5);
        // No padding added, original string stays
        assertEquals("longerString", sb.toString());
    }

    @Test
    public void rightPad_emptyStringWithPadding() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "", 3);
        assertEquals("   ", sb.toString()); // 3 spaces
    }

    @Test
    public void rightPad_zeroDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "data", 0);
        assertEquals("data", sb.toString());
    }

    /* -------------------------------------------------------------
     *  spacePad tests – internal fast padding logic
     * ------------------------------------------------------------- */

    @Test
    public void spacePad_zeroLengthAddsNothing() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 0);
        assertEquals("", sb.toString());
    }

    @Test
    public void spacePad_variousLengthsUseCorrectSpaceBlocks() {
        // Helper to compute expected padding using the same SPACES constants
        String expected1 = " ";                       // 1
        String expected2 = "  ";                      // 2
        String expected3 = "   ";                     // 1+2
        String expected4 = "    ";                    // 4
        String expected5 = "     ";                   // 4+1
        String expected6 = "      ";                  // 4+2
        String expected7 = "       ";                 // 4+2+1
        String expected8 = "        ";                // 8
        String expected15 = "               ";        // 8+4+2+1
        String expected16 = "                ";        // 16
        String expected31 = "                              "; // 16+8+4+2+1 (31 spaces)
        String expected32 = "                                "; // 32
        String expected33 = "                                 "; // 32+1
        String expected64 = "                                                                "; // 32+32

        assertEquals(expected1, pad(1));
        assertEquals(expected2, pad(2));
        assertEquals(expected3, pad(3));
        assertEquals(expected4, pad(4));
        assertEquals(expected5, pad(5));
        assertEquals(expected6, pad(6));
        assertEquals(expected7, pad(7));
        assertEquals(expected8, pad(8));
        assertEquals(expected15, pad(15));
        assertEquals(expected16, pad(16));
        assertEquals(expected31, pad(31));
        assertEquals(expected32, pad(32));
        assertEquals(expected33, pad(33));
        assertEquals(expected64, pad(64));
    }

    @Test
    public void spacePad_largeLengthMultipleOf32() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 96); // 3 * 32
        String expected = SpacePadder.Spaces[5] + SpacePadder.Spaces[5] + SpacePadder.Spaces[5];
        assertEquals(expected, sb.toString());
    }

    @Test
    public void spacePad_negativeLengthProducesSpacesAccordingToBitPattern() {
        // The implementation does not guard against negative values.
        // For -1 (all low 5 bits are 1) we expect spaces for 1,2,4,8,16 = 31 spaces.
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, -1);
        String expected = SpacePadder.Spaces[4]   // 16
                        + SpacePadder.Spaces[3]   // 8
                        + SpacePadder.Spaces[2]   // 4
                        + SpacePadder.Spaces[1]   // 2
                        + SpacePadder.Spaces[0];  // 1
        assertEquals(expected, sb.toString());
    }

    @Test
    public void spacePad_lengthJustBelowPowerOfTwo() {
        // 31 = 16+8+4+2+1, should be a concatenation of the first five entries.
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 31);
        String expected = SpacePadder.Spaces[4]   // 16
                        + SpacePadder.Spaces[3]   // 8
                        + SpacePadder.Spaces[2]   // 4
                        + SpacePadder.Spaces[1]   // 2
                        + SpacePadder.Spaces[0];  // 1
        assertEquals(expected, sb.toString());
    }

    /* -------------------------------------------------------------
     *  Integration style tests – leftPad/rightPad combined with spacePad
     * ------------------------------------------------------------- */

    @Test
    public void leftPad_combinesPaddingAndStringCorrectlyForLargeDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "log", 100);
        // 100 - 3 = 97 spaces + "log"
        StringBuilder expected = new StringBuilder();
        SpacePadder.spacePad(expected, 97);
        expected.append("log");
        assertEquals(expected.toString(), sb.toString());
    }

    @Test
    public void rightPad_combinesStringAndPaddingCorrectlyForLargeDesiredLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "log", 100);
        // "log" + 97 spaces
        StringBuilder expected = new StringBuilder();
        expected.append("log");
        SpacePadder.spacePad(expected, 97);
        assertEquals(expected.toString(), sb.toString());
    }

    /* -------------------------------------------------------------
     *  Helper method used by spacePad_variousLengthsUseCorrectSpaceBlocks()
     * ------------------------------------------------------------- */
    private String pad(int length) {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, length);
        return sb.toString();
    }
}
