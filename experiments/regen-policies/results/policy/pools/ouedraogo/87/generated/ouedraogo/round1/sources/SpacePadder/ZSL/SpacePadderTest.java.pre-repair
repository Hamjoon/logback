package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /* ---------- leftPad tests ---------- */

    @Test
    public void leftPad_nullString_shouldPadOnlySpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, null, 5);
        assertEquals("     ", sb.toString());
    }

    @Test
    public void leftPad_stringShorterThanDesired_shouldPadOnTheLeft() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "abc", 8); // 5 spaces + "abc"
        assertEquals("     abc", sb.toString());
    }

    @Test
    public void leftPad_stringEqualDesiredLength_shouldNotAddSpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "hello", 5);
        assertEquals("hello", sb.toString());
    }

    @Test
    public void leftPad_stringLongerThanDesired_shouldAppendWithoutPadding() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "extralong", 4);
        assertEquals("extralong", sb.toString());
    }

    @Test
    public void leftPad_emptyString_shouldOnlyPadSpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "", 3);
        assertEquals("   ", sb.toString());
    }

    @Test
    public void leftPad_zeroDesiredLength_shouldAppendStringOnly() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.leftPad(sb, "x", 0);
        assertEquals("x", sb.toString());
    }

    @Test
    public void leftPad_existingBufferContent_isPreserved() {
        StringBuilder sb = new StringBuilder("prefix-");
        SpacePadder.leftPad(sb, "mid", 6); // 3 spaces before "mid"
        assertEquals("prefix-   mid", sb.toString());
    }

    /* ---------- rightPad tests ---------- */

    @Test
    public void rightPad_nullString_shouldPadOnlySpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, null, 3);
        assertEquals("   ", sb.toString());
    }

    @Test
    public void rightPad_stringShorterThanDesired_shouldPadOnTheRight() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "ab", 6); // "ab" + 4 spaces
        assertEquals("ab    ", sb.toString());
    }

    @Test
    public void rightPad_stringEqualDesiredLength_shouldNotAddSpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "world", 5);
        assertEquals("world", sb.toString());
    }

    @Test
    public void rightPad_stringLongerThanDesired_shouldAppendWithoutPadding() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "longer", 2);
        assertEquals("longer", sb.toString());
    }

    @Test
    public void rightPad_emptyString_shouldOnlyPadSpaces() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, "", 4);
        assertEquals("    ", sb.toString());
    }

    @Test
    public void rightPad_existingBufferContent_isPreserved() {
        StringBuilder sb = new StringBuilder("start-");
        SpacePadder.rightPad(sb, "end", 5); // "end" + 3 spaces
        assertEquals("start-end   ", sb.toString());
    }

    /* ---------- spacePad tests ---------- */

    @Test
    public void spacePad_lengthZero_appendsNothing() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 0);
        assertEquals("", sb.toString());
    }

    @Test
    public void spacePad_individualPowersOfTwo() {
        assertEquals(" ", pad(1));
        assertEquals("  ", pad(2));
        assertEquals("    ", pad(4));
        assertEquals("        ", pad(8));
        assertEquals("                ", pad(16));
        assertEquals("                                ", pad(32));
    }

    @Test
    public void spacePad_combinationOfBits_without32() {
        // 31 = 16 + 8 + 4 + 2 + 1
        String expected = "                " // 16
                        + "        "       // 8
                        + "    "          // 4
                        + "  "            // 2
                        + " ";            // 1
        assertEquals(expected, pad(31));
    }

    @Test
    public void spacePad_combinationIncluding32() {
        // 37 = 32 + 4 + 1
        String expected = "                                " // 32
                        + "    "                    // 4
                        + " ";                     // 1
        assertEquals(expected, pad(37));
    }

    @Test
    public void spacePad_lengthGreaterThan64_multipleIterations() {
        // 70 = 32 + 32 + 4 + 2
        String expected = "                                " // first 32
                        + "                                " // second 32
                        + "    "                    // 4
                        + "  ";                    // 2
        assertEquals(expected, pad(70));
    }

    private String pad(int length) {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, length);
        return sb.toString();
    }
}
