package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    // -----------------------------------------------------------------
    // Helper to create a string of N spaces using the class under test.
    // -----------------------------------------------------------------
    private static String generateSpaces(int count) {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, count);
        return sb.toString();
    }

    // -----------------------------------------------------------------
    // leftPad tests
    // -----------------------------------------------------------------
    @Test
    public void leftPad_nullStringProducesOnlySpaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 5);
        assertEquals("     ", buf.toString()); // 5 spaces
    }

    @Test
    public void leftPad_nullStringZeroLengthProducesEmpty() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 0);
        assertEquals("", buf.toString());
    }

    @Test
    public void leftPad_emptyStringPadsCorrectly() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "", 3);
        assertEquals("   ", buf.toString()); // 3 spaces
    }

    @Test
    public void leftPad_stringShorterThanDesiredIsLeftPadded() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "abc", 6);
        assertEquals("   abc", buf.toString()); // 3 spaces + "abc"
    }

    @Test
    public void leftPad_stringExactlyDesiredLengthAddsNoSpaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "abcd", 4);
        assertEquals("abcd", buf.toString());
    }

    @Test
    public void leftPad_stringLongerThanDesiredLengthIsAppendedUnchanged() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "longerString", 5);
        assertEquals("longerString", buf.toString()); // no truncation, no padding
    }

    // -----------------------------------------------------------------
    // rightPad tests
    // -----------------------------------------------------------------
    @Test
    public void rightPad_nullStringProducesOnlySpaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 4);
        assertEquals("    ", buf.toString()); // 4 spaces
    }

    @Test
    public void rightPad_emptyStringPadsCorrectly() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "", 2);
        assertEquals("  ", buf.toString()); // 2 spaces
    }

    @Test
    public void rightPad_stringShorterThanDesiredIsRightPadded() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "xyz", 5);
        assertEquals("xyz  ", buf.toString()); // "xyz" + 2 spaces
    }

    @Test
    public void rightPad_stringExactlyDesiredLengthAddsNoSpaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "12345", 5);
        assertEquals("12345", buf.toString());
    }

    @Test
    public void rightPad_stringLongerThanDesiredLengthIsAppendedUnchanged() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "veryLongString", 3);
        assertEquals("veryLongString", buf.toString()); // no truncation, no padding
    }

    // -----------------------------------------------------------------
    // spacePad tests – covering the bit‑mask logic and the 32‑space loop
    // -----------------------------------------------------------------
    @Test
    public void spacePad_zeroLengthAddsNothing() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 0);
        assertEquals("", sb.toString());
    }

    @Test
    public void spacePad_lengthLessThan32_usesBitMask() {
        // 5 = 4 + 1 => should be 4 spaces (index 2) followed by 1 space (index 0)
        String result = generateSpaces(5);
        assertEquals(5, result.length());
        assertEquals("     ", result); // five spaces
    }

    @Test
    public void spacePad_length31_usesAllBitMasksExcept32() {
        String result = generateSpaces(31);
        assertEquals(31, result.length());
        // Verify that the result consists solely of spaces
        assertThat(result, matchesPattern("^\\s{31}$"));
    }

    @Test
    public void spacePad_exactly32_usesSingleChunk() {
        String result = generateSpaces(32);
        assertEquals(32, result.length());
        assertThat(result, matchesPattern("^\\s{32}$"));
        // Ensure that the internal SPACES[5] constant was used (cannot access directly,
        // but length verification suffices)
    }

    @Test
    public void spacePad_33_usesOneChunkPlusOne() {
        String result = generateSpaces(33);
        assertEquals(33, result.length());
        // 32 from SPACES[5] + 1 from SPACES[0]
        assertThat(result, matchesPattern("^\\s{33}$"));
    }

    @Test
    public void spacePad_64_usesTwoFullChunks() {
        String result = generateSpaces(64);
        assertEquals(64, result.length());
        assertThat(result, matchesPattern("^\\s{64}$"));
    }

    @Test
    public void spacePad_variousLengthsCombineLoopAndMask() {
        // 70 = 2*32 + 4 + 2
        String result = generateSpaces(70);
        assertEquals(70, result.length());

        // Build expected string manually using the known constants
        StringBuilder expected = new StringBuilder();
        // two times 32‑space chunk
        expected.append(SpacePadder.SPACES[5]);
        expected.append(SpacePadder.SPACES[5]);
        // remaining 6 = 4 + 2
        expected.append(SpacePadder.SPACES[2]); // 4 spaces
        expected.append(SpacePadder.SPACES[1]); // 2 spaces

        assertEquals(expected.toString(), result);
    }

    // -----------------------------------------------------------------
    // Integration style tests – mixing leftPad/rightPad with spacePad
    // -----------------------------------------------------------------
    @Test
    public void leftPad_thenAppendMoreTextKeepsPaddingIntact() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "mid", 8); // should produce 5 spaces + "mid"
        buf.append("END");
        assertEquals("     midEND", buf.toString());
    }

    @Test
    public void rightPad_thenAppendMoreTextKeepsPaddingIntact() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "start", 9); // "start" + 4 spaces
        buf.append("FIN");
        assertEquals("start    FIN", buf.toString());
    }
}
