package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /** --------------------------------------------------------------------
     *  List of public methods in SpacePadder (including signatures)
     * -------------------------------------------------------------------- */
    // public static void leftPad(StringBuilder buf, String s, int desiredLength)
    // public static void rightPad(StringBuilder buf, String s, int desiredLength)
    // public static void spacePad(StringBuilder sbuf, int length)

    /** --------------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------------- */

    @Test
    public void testLeftPadBasic() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "abc", 5);
        // 2 spaces added before "abc"
        assertEquals("  abc", buf.toString());
    }

    @Test
    public void testRightPadBasic() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "xyz", 6);
        // "xyz" + 3 spaces
        assertEquals("xyz   ", buf.toString());
    }

    @Test
    public void testSpacePadExactMultiplesOf32() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.spacePad(buf, 64); // two blocks of 32 spaces
        assertEquals(repeat(' ', 64), buf.toString());
    }

    @Test
    public void testSpacePadVariousLengths() {
        for (int len = 0; len <= 40; len++) {
            StringBuilder buf = new StringBuilder();
            SpacePadder.spacePad(buf, len);
            assertEquals("Failed for length " + len, repeat(' ', len), buf.toString());
        }
    }

    /** --------------------------------------------------------------------
     *  Edge‑case / null handling tests
     * -------------------------------------------------------------------- */

    @Test
    public void leftPad_NullString_NoPaddingWhenDesiredLengthZero() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 0);
        assertEquals("", buf.toString());
    }

    @Test
    public void leftPad_NullString_WithPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 4);
        assertEquals("    ", buf.toString());
    }

    @Test
    public void rightPad_NullString_WithPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 3);
        assertEquals("   ", buf.toString());
    }

    @Test
    public void leftPad_StringLongerThanDesiredLength_NoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "longer", 4); // actual length 6 > desired 4
        assertEquals("longer", buf.toString());
    }

    @Test
    public void rightPad_StringLongerThanDesiredLength_NoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "exceeds", 5); // actual length 7 > desired 5
        assertEquals("exceeds", buf.toString());
    }

    @Test
    public void leftPad_EmptyString_PadsToDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "", 3);
        assertEquals("   ", buf.toString());
    }

    @Test
    public void rightPad_EmptyString_PadsToDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "", 2);
        assertEquals("  ", buf.toString());
    }

    @Test
    public void spacePad_ZeroLength_NoChange() {
        StringBuilder buf = new StringBuilder("seed");
        SpacePadder.spacePad(buf, 0);
        assertEquals("seed", buf.toString());
    }

    /** --------------------------------------------------------------------
     *  Exception handling / illegal arguments
     * -------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void leftPad_NullBuffer_ThrowsNPE() {
        SpacePadder.leftPad(null, "foo", 5);
    }

    @Test(expected = NullPointerException.class)
    public void rightPad_NullBuffer_ThrowsNPE() {
        SpacePadder.rightPad(null, "bar", 5);
    }

    @Test(expected = NullPointerException.class)
    public void spacePad_NullBuffer_ThrowsNPE() {
        SpacePadder.spacePad(null, 10);
    }

    /** --------------------------------------------------------------------
     *  Negative length edge case – method does not throw but should not add spaces
     * -------------------------------------------------------------------- */
    @Test
    public void spacePad_NegativeLength_NoSpacesAdded() {
        StringBuilder buf = new StringBuilder("base");
        SpacePadder.spacePad(buf, -5);
        // Behaviour: no padding is added, original content unchanged
        assertEquals("base", buf.toString());
    }

    @Test
    public void leftPad_NegativeDesiredLength_TreatedAsNoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "txt", -2);
        // No padding because desiredLength < actual length
        assertEquals("txt", buf.toString());
    }

    @Test
    public void rightPad_NegativeDesiredLength_TreatedAsNoPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "data", -1);
        assertEquals("data", buf.toString());
    }

    /** --------------------------------------------------------------------
     *  Helper method to generate a string consisting of `count` repetitions of `c`
     * -------------------------------------------------------------------- */
    private static String repeat(char c, int count) {
        char[] arr = new char[count];
        java.util.Arrays.fill(arr, c);
        return new String(arr);
    }
}
