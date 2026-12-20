package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    // -------------------------------------------------------------------------
    // Helper utilities for the tests
    // -------------------------------------------------------------------------

    /**
     * Returns a string consisting of {@code count} space characters.
     */
    private static String spaces(int count) {
        if (count <= 0) {
            return "";
        }
        char[] arr = new char[count];
        for (int i = 0; i < count; i++) {
            arr[i] = ' ';
        }
        return new String(arr);
    }

    // -------------------------------------------------------------------------
    // Tests for leftPad(...)
    // -------------------------------------------------------------------------

    @Test
    public void leftPad_NullString_ShouldOnlyPadSpaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 5);
        assertEquals(spaces(5), buf.toString());
    }

    @Test
    public void leftPad_StringShorterThanDesired_ShouldPadThenAppend() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "ab", 5);
        // 5 - 2 = 3 spaces + "ab"
        assertEquals(spaces(3) + "ab", buf.toString());
    }

    @Test
    public void leftPad_StringExactlyDesiredLength_ShouldAppendWithoutPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "abcd", 4);
        assertEquals("abcd", buf.toString());
    }

    @Test
    public void leftPad_StringLongerThanDesired_ShouldAppendWithoutPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "longer", 3);
        // No padding because actual length (6) >= desiredLength (3)
        assertEquals("longer", buf.toString());
    }

    @Test
    public void leftPad_EmptyString_ShouldPadToDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "", 4);
        assertEquals(spaces(4), buf.toString());
    }

    // -------------------------------------------------------------------------
    // Tests for rightPad(...)
    // -------------------------------------------------------------------------

    @Test
    public void rightPad_NullString_ShouldOnlyPadSpaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 4);
        assertEquals(spaces(4), buf.toString());
    }

    @Test
    public void rightPad_StringShorterThanDesired_ShouldAppendThenPad() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "xy", 5);
        // "xy" + (5-2)=3 spaces
        assertEquals("xy" + spaces(3), buf.toString());
    }

    @Test
    public void rightPad_StringExactlyDesiredLength_ShouldAppendWithoutPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "1234", 4);
        assertEquals("1234", buf.toString());
    }

    @Test
    public void rightPad_StringLongerThanDesired_ShouldAppendWithoutPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "extralong", 5);
        // No padding because actual length (9) >= desiredLength (5)
        assertEquals("extralong", buf.toString());
    }

    @Test
    public void rightPad_EmptyString_ShouldPadToDesiredLength() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "", 3);
        assertEquals(spaces(3), buf.toString());
    }

    // -------------------------------------------------------------------------
    // Tests for spacePad(...)
    // -------------------------------------------------------------------------

    @Test
    public void spacePad_LengthZero_ShouldLeaveBuilderUnchanged() {
        StringBuilder buf = new StringBuilder("base");
        SpacePadder.spacePad(buf, 0);
        assertEquals("base", buf.toString());
    }

    @Test
    public void spacePad_SingleAndMultipleLengths_ShouldCreateExactNumberOfSpaces() {
        int[] lengths = {1, 2, 3, 4, 5, 7, 8, 15, 16, 31, 32, 33, 63, 64, 100};
        for (int len : lengths) {
            StringBuilder buf = new StringBuilder();
            SpacePadder.spacePad(buf, len);
            assertEquals("Failed for length=" + len, len, buf.length());
            assertThat(buf.toString(), equalTo(spaces(len)));
        }
    }

    @Test
    public void spacePad_LargeLength_ShouldHandleMultipleIterations() {
        int largeLen = 1000;
        StringBuilder buf = new StringBuilder();
        SpacePadder.spacePad(buf, largeLen);
        assertEquals(largeLen, buf.length());
        assertThat(buf.toString(), equalTo(spaces(largeLen)));
    }

    @Test
    public void spacePad_BoundaryCases_32AndMultiples_ShouldUseChunkedAppending() {
        // Verify that a length exactly equal to the biggest chunk (32) works
        StringBuilder buf32 = new StringBuilder();
        SpacePadder.spacePad(buf32, 32);
        assertEquals(32, buf32.length());
        assertThat(buf32.toString(), equalTo(spaces(32)));

        // Length 64 should result in two 32‑space chunks
        StringBuilder buf64 = new StringBuilder();
        SpacePadder.spacePad(buf64, 64);
        assertEquals(64, buf64.length());
        assertThat(buf64.toString(), equalTo(spaces(64)));
    }

    @Test
    public void spacePad_NegativeLength_ShouldNotModifyBuilder() {
        // The contract of SpacePadder does not define behavior for negative values.
        // The implementation will not enter the while‑loop and the bit test will
        // treat the sign bit as set, but none of the defined SPACES entries match
        // the low‑order bits of a negative number. The safest expectation is that
        // the buffer stays unchanged.
        StringBuilder buf = new StringBuilder("unchanged");
        SpacePadder.spacePad(buf, -5);
        assertEquals("unchanged", buf.toString());
    }

    // -------------------------------------------------------------------------
    // Integration style tests combining leftPad/rightPad with spacePad
    // -------------------------------------------------------------------------

    @Test
    public void leftPad_CombinedWithSpacePad_MultipleCallsAccumulateCorrectly() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "A", 5);   // "    A"
        SpacePadder.leftPad(buf, "BC", 4); // " BC"
        // Expected buffer: 4 spaces + "A" + 2 spaces + "BC"
        String expected = spaces(4) + "A" + spaces(2) + "BC";
        assertEquals(expected, buf.toString());
    }

    @Test
    public void rightPad_CombinedWithSpacePad_MultipleCallsAccumulateCorrectly() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "X", 3); // "X  "
        SpacePadder.rightPad(buf, "YZ", 5); // "YZ   "
        // Expected buffer: "X  YZ   "
        String expected = "X" + spaces(2) + "YZ" + spaces(3);
        assertEquals(expected, buf.toString());
    }
}
