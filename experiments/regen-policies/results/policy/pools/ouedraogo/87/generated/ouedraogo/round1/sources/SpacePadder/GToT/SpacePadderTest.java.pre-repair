package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /* ----------------------------------------------------------------------
     * Helper method to create a StringBuilder with initial content.
     * ---------------------------------------------------------------------- */
    private StringBuilder sb(String initial) {
        return new StringBuilder(initial);
    }

    /* ----------------------------------------------------------------------
     * 1. Tests for leftPad(StringBuilder, String, int)
     * ---------------------------------------------------------------------- */

    @Test
    public void leftPad_basicPadding() {
        StringBuilder buf = sb("");
        SpacePadder.leftPad(buf, "abc", 6);
        // expected: 3 spaces + "abc"
        assertEquals("   abc", buf.toString());
    }

    @Test
    public void leftPad_noPaddingWhenLengthEqual() {
        StringBuilder buf = sb("");
        SpacePadder.leftPad(buf, "hello", 5);
        assertEquals("hello", buf.toString());
    }

    @Test
    public void leftPad_noPaddingWhenStringLongerThanDesired() {
        StringBuilder buf = sb("");
        SpacePadder.leftPad(buf, "longerString", 5);
        // The method does not truncate; it just appends the string.
        assertEquals("longerString", buf.toString());
    }

    @Test
    public void leftPad_nullStringPadsOnlySpaces() {
        StringBuilder buf = sb("");
        SpacePadder.leftPad(buf, null, 4);
        assertEquals("    ", buf.toString()); // 4 spaces
    }

    @Test
    public void leftPad_zeroDesiredLength() {
        StringBuilder buf = sb("");
        SpacePadder.leftPad(buf, "data", 0);
        assertEquals("data", buf.toString());
    }

    @Test
    public void leftPad_negativeDesiredLength() {
        StringBuilder buf = sb("");
        SpacePadder.leftPad(buf, "x", -5);
        // desiredLength - actualLen = -6, spacePad receives negative length.
        // According to implementation, it will append 31 spaces (bits 0‑4 set).
        String expected = "                               x"; // 31 spaces + "x"
        assertEquals(expected, buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void leftPad_nullStringBuilderThrowsNPE() {
        SpacePadder.leftPad(null, "txt", 5);
    }

    /* ----------------------------------------------------------------------
     * 2. Tests for rightPad(StringBuilder, String, int)
     * ---------------------------------------------------------------------- */

    @Test
    public void rightPad_basicPadding() {
        StringBuilder buf = sb("");
        SpacePadder.rightPad(buf, "abc", 6);
        // expected: "abc" + 3 spaces
        assertEquals("abc   ", buf.toString());
    }

    @Test
    public void rightPad_noPaddingWhenLengthEqual() {
        StringBuilder buf = sb("");
        SpacePadder.rightPad(buf, "hello", 5);
        assertEquals("hello", buf.toString());
    }

    @Test
    public void rightPad_noPaddingWhenStringLongerThanDesired() {
        StringBuilder buf = sb("");
        SpacePadder.rightPad(buf, "longerString", 5);
        assertEquals("longerString", buf.toString());
    }

    @Test
    public void rightPad_nullStringPadsOnlySpaces() {
        StringBuilder buf = sb("");
        SpacePadder.rightPad(buf, null, 4);
        assertEquals("    ", buf.toString()); // 4 spaces
    }

    @Test
    public void rightPad_zeroDesiredLength() {
        StringBuilder buf = sb("");
        SpacePadder.rightPad(buf, "data", 0);
        assertEquals("data", buf.toString());
    }

    @Test
    public void rightPad_negativeDesiredLength() {
        StringBuilder buf = sb("");
        SpacePadder.rightPad(buf, "x", -5);
        // length = -6 passed to spacePad, result is 31 spaces after the "x"
        String expected = "x                               "; // "x" + 31 spaces
        assertEquals(expected, buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void rightPad_nullStringBuilderThrowsNPE() {
        SpacePadder.rightPad(null, "txt", 5);
    }

    /* ----------------------------------------------------------------------
     * 3. Tests for spacePad(StringBuilder, int)
     * ---------------------------------------------------------------------- */

    @Test
    public void spacePad_zeroLengthDoesNothing() {
        StringBuilder buf = sb("start");
        SpacePadder.spacePad(buf, 0);
        assertEquals("start", buf.toString());
    }

    @Test
    public void spacePad_smallLengths() {
        StringBuilder buf = sb("");
        SpacePadder.spacePad(buf, 1);
        assertEquals(" ", buf.toString());

        buf.setLength(0);
        SpacePadder.spacePad(buf, 2);
        assertEquals("  ", buf.toString());

        buf.setLength(0);
        SpacePadder.spacePad(buf, 3);
        // 3 = 1 + 2
        assertEquals("   ", buf.toString());

        buf.setLength(0);
        SpacePadder.spacePad(buf, 5);
        // 5 = 4 + 1
        assertEquals("     ", buf.toString()); // 4+1 spaces
    }

    @Test
    public void spacePad_boundaryAtPowerOfTwo() {
        StringBuilder buf = sb("");
        SpacePadder.spacePad(buf, 8);
        assertEquals("        ", buf.toString());

        buf.setLength(0);
        SpacePadder.spacePad(buf, 16);
        assertEquals("                ", buf.toString());

        buf.setLength(0);
        SpacePadder.spacePad(buf, 32);
        assertEquals("                                ", buf.toString());
    }

    @Test
    public void spacePad_lengthGreaterThan32Multiple() {
        StringBuilder buf = sb("");
        SpacePadder.spacePad(buf, 100); // 3*32 + 4
        // 3 times 32-space block + 4 spaces
        String expected = "                                " // 32
                        + "                                " // 32
                        + "                                " // 32
                        + "    ";                     // 4
        assertEquals(expected, buf.toString());
    }

    @Test
    public void spacePad_lengthJustBelowNextPower() {
        StringBuilder buf = sb("");
        SpacePadder.spacePad(buf, 31); // 16+8+4+2+1 = 31 spaces
        String expected = "                " // 16
                        + "        "         // 8
                        + "    "             // 4
                        + "  "               // 2
                        + " ";               // 1
        assertEquals(expected, buf.toString());
    }

    @Test
    public void spacePad_negativeLengthProduces31Spaces() {
        StringBuilder buf = sb("");
        SpacePadder.spacePad(buf, -1);
        // As explained, negative length results in bits 0‑4 set => 31 spaces
        String expected = "                               "; // 31 spaces
        assertEquals(expected, buf.toString());
    }

    @Test(expected = NullPointerException.class)
    public void spacePad_nullStringBuilderThrowsNPE() {
        SpacePadder.spacePad(null, 5);
    }

    /* ----------------------------------------------------------------------
     * 4. Integration style tests combining leftPad/rightPad with spacePad
     * ---------------------------------------------------------------------- */

    @Test
    public void leftPad_thenRightPad_combinedResult() {
        StringBuilder buf = sb("");
        SpacePadder.leftPad(buf, "mid", 7);   // pads 4 spaces before "mid"
        SpacePadder.rightPad(buf, null, 10); // pads 3 spaces after current content
        // Expected: 4 spaces + "mid" + 3 spaces = total length 10
        assertEquals("    mid   ", buf.toString());
    }

    @Test
    public void rightPad_thenLeftPad_combinedResult() {
        StringBuilder buf = sb("");
        SpacePadder.rightPad(buf, "mid", 7); // "mid" + 4 spaces
        SpacePadder.leftPad(buf, null, 10); // adds 3 spaces at the front
        // Expected: 3 spaces + "mid" + 4 spaces = total length 10
        assertEquals("   mid    ", buf.toString());
    }
}
