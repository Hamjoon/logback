package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /* -----------------------------------------------------------
     * Helper method to create a string consisting of N spaces
     * ----------------------------------------------------------- */
    private String spaces(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    /* -----------------------------------------------------------
     * leftPad tests
     * ----------------------------------------------------------- */

    @Test
    public void leftPad_NullString_NoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 0);
        assertEquals("", buf.toString());
    }

    @Test
    public void leftPad_NullString_WithPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 5);
        assertEquals(spaces(5), buf.toString());
    }

    @Test
    public void leftPad_EmptyString_WithPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "", 3);
        assertEquals(spaces(3), buf.toString());
    }

    @Test
    public void leftPad_StringShorterThanDesired() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "abc", 6);
        assertEquals(spaces(3) + "abc", buf.toString());
    }

    @Test
    public void leftPad_StringEqualDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "hello", 5);
        assertEquals("hello", buf.toString());
    }

    @Test
    public void leftPad_StringLongerThanDesired() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "longer", 3);
        // No padding should be added, original string kept as‑is
        assertEquals("longer", buf.toString());
    }

    @Test
    public void leftPad_MultiChunkPadding() {
        StringBuilder buf = new StringBuilder();
        // Desired length 70, string length 2 -> need 68 spaces (2*32 + 4)
        SpacePadder.leftPad(buf, "xy", 70);
        assertEquals(spaces(68) + "xy", buf.toString());
        assertEquals(70, buf.length());
    }

    /* -----------------------------------------------------------
     * rightPad tests
     * ----------------------------------------------------------- */

    @Test
    public void rightPad_NullString_NoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 0);
        assertEquals("", buf.toString());
    }

    @Test
    public void rightPad_NullString_WithPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 4);
        assertEquals(spaces(4), buf.toString());
    }

    @Test
    public void rightPad_EmptyString_WithPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "", 2);
        assertEquals(spaces(2), buf.toString());
    }

    @Test
    public void rightPad_StringShorterThanDesired() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "ab", 5);
        assertEquals("ab" + spaces(3), buf.toString());
    }

    @Test
    public void rightPad_StringEqualDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "world", 5);
        assertEquals("world", buf.toString());
    }

    @Test
    public void rightPad_StringLongerThanDesired() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "excessive", 4);
        // No padding, original string kept
        assertEquals("excessive", buf.toString());
    }

    @Test
    public void rightPad_MultiChunkPadding() {
        StringBuilder buf = new StringBuilder();
        // Desired length 66, string length 3 -> need 63 spaces (1*32 + 16 + 8 + 4 + 2 + 1)
        SpacePadder.rightPad(buf, "XYZ", 66);
        assertEquals("XYZ" + spaces(63), buf.toString());
        assertEquals(66, buf.length());
    }

    /* -----------------------------------------------------------
     * spacePad tests – validate exact number of spaces and internal
     * usage of the SPACES array via bit‑mask logic.
     * ----------------------------------------------------------- */

    @Test
    public void spacePad_NoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.spacePad(buf, 0);
        assertEquals("", buf.toString());
    }

    @Test
    public void spacePad_SingleSpaceVariations() {
        for (int i = 1; i <= 8; i++) {
            StringBuilder buf = new StringBuilder();
            SpacePadder.spacePad(buf, i);
            assertEquals(i, buf.length());
            assertThat(buf.toString(), everyChar(is(' ')));
        }
    }

    @Test
    public void spacePad_PowerOfTwoLengths() {
        int[] powers = {1, 2, 4, 8, 16, 32, 64, 128};
        for (int len : powers) {
            StringBuilder buf = new StringBuilder();
            SpacePadder.spacePad(buf, len);
            assertEquals(len, buf.length());
            assertThat(buf.toString(), everyChar(is(' ')));
        }
    }

    @Test
    public void spacePad_NonPowerOfTwoLengths() {
        int[] lengths = {3, 5, 7, 9, 15, 17, 31, 33, 45, 70, 99};
        for (int len : lengths) {
            StringBuilder buf = new StringBuilder();
            SpacePadder.spacePad(buf, len);
            assertEquals(len, buf.length());
            assertThat(buf.toString(), everyChar(is(' ')));
        }
    }

    @Test
    public void spacePad_LargeLengthMultipleChunks() {
        int len = 200; // 6*32 = 192 + 8
        StringBuilder buf = new StringBuilder();
        SpacePadder.spacePad(buf, len);
        assertEquals(len, buf.length());
        assertThat(buf.toString(), everyChar(is(' ')));
    }

    @Test
    public void leftPad_AndRightPad_CombinedBehaviour() {
        // Build a buffer with left padding, then right padding and ensure final length.
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "mid", 10);   // expects 7 leading spaces + "mid"
        SpacePadder.rightPad(buf, null, 5);   // adds 5 trailing spaces
        assertEquals(spaces(7) + "mid" + spaces(5), buf.toString());
        assertEquals(15, buf.length());
    }

    @Test
    public void leftPad_WithUnicodeCharacters() {
        StringBuilder buf = new StringBuilder();
        // Unicode character counts as one code unit in Java's length()
        SpacePadder.leftPad(buf, "☃", 4);
        assertEquals(spaces(3) + "☃", buf.toString());
    }

    @Test
    public void rightPad_WithUnicodeCharacters() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "Ω", 5);
        assertEquals("Ω" + spaces(4), buf.toString());
    }
}
