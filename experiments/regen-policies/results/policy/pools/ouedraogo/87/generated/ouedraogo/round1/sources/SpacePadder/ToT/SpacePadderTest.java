package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SpacePadderTest {

    /* ----------------------------------------------------------------------
     * Helper constants – the exact space strings used by SpacePadder.
     * ---------------------------------------------------------------------- */
    private static final String ONE_SPACE   = " ";
    private static final String TWO_SPACES  = "  ";
    private static final String FOUR_SPACES = "    ";
    private static final String EIGHT_SPACES = "        ";
    private static final String SIXTEEN_SPACES = "                ";
    private static final String THIRTY_TWO_SPACES = "                                ";

    /* ----------------------------------------------------------------------
     * leftPad tests
     * ---------------------------------------------------------------------- */

    @Test
    public void leftPad_nullStringPadsOnlySpaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, null, 5);
        assertEquals("     ", buf.toString());
    }

    @Test
    public void leftPad_stringShorterThanDesiredIsPaddedOnLeft() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "abc", 5);
        // 2 spaces + "abc"
        assertEquals(TWO_SPACES + "abc", buf.toString());
    }

    @Test
    public void leftPad_stringEqualToDesiredLengthIsNotPadded() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "hello", 5);
        assertEquals("hello", buf.toString());
    }

    @Test
    public void leftPad_stringLongerThanDesiredLengthIsAppendedWithoutPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "longerThanDesired", 5);
        assertEquals("longerThanDesired", buf.toString());
    }

    @Test
    public void leftPad_desiredLengthMuchLargerThanStringUsesChunkedPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.leftPad(buf, "x", 45); // 44 spaces + "x"
        String expected = THIRTY_TWO_SPACES + SIXTEEN_SPACES.substring(0, 12) + "x";
        assertEquals(expected, buf.toString());
    }

    /* ----------------------------------------------------------------------
     * rightPad tests
     * ---------------------------------------------------------------------- */

    @Test
    public void rightPad_nullStringPadsOnlySpaces() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 4);
        assertEquals(FOUR_SPACES, buf.toString());
    }

    @Test
    public void rightPad_stringShorterThanDesiredIsPaddedOnRight() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "ab", 5);
        // "ab" + 3 spaces
        assertEquals("ab" + THREE_SPACES(), buf.toString());
    }

    @Test
    public void rightPad_stringEqualToDesiredLengthIsNotPadded() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "world", 5);
        assertEquals("world", buf.toString());
    }

    @Test
    public void rightPad_stringLongerThanDesiredLengthIsAppendedWithoutPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "excessivelyLong", 5);
        assertEquals("excessivelyLong", buf.toString());
    }

    @Test
    public void rightPad_desiredLengthMuchLargerThanStringUsesChunkedPadding() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "y", 70); // 69 spaces after y
        String expected = "y" + THIRTY_TWO_SPACES + THIRTY_TWO_SPACES + SIXTEEN_SPACES.substring(0, 5);
        assertEquals(expected, buf.toString());
    }

    /* ----------------------------------------------------------------------
     * spacePad tests – pure padding without any surrounding text.
     * ---------------------------------------------------------------------- */

    @Test
    public void spacePad_zeroLengthDoesNothing() {
        StringBuilder buf = new StringBuilder("base");
        SpacePadder.spacePad(buf, 0);
        assertEquals("base", buf.toString());
    }

    @Test
    public void spacePad_lengthsUnder32UseBitMaskLogic() {
        // Test a selection of lengths that exercise each bit position
        assertEquals(ONE_SPACE, pad(1));
        assertEquals(TWO_SPACES, pad(2));
        assertEquals(FOUR_SPACES, pad(4));
        assertEquals(EIGHT_SPACES, pad(8));
        assertEquals(SIXTEEN_SPACES, pad(16));
        // Composite lengths
        assertEquals(THREE_SPACES(), pad(3));   // 2 + 1
        assertEquals(SEVEN_SPACES(), pad(7));   // 4 + 2 + 1
        assertEquals(NINE_SPACES(), pad(9));   // 8 + 1
        assertEquals(TWENTY_FIVE_SPACES(), pad(25)); // 16 + 8 + 1
    }

    @Test
    public void spacePad_exactlyThirtyTwoAddsOneChunk() {
        assertEquals(THIRTY_TWO_SPACES, pad(32));
    }

    @Test
    public void spacePad_moreThanThirtyTwoUsesMultipleChunks() {
        // 70 = 32 + 32 + 6
        String expected = THIRTY_TWO_SPACES + THIRTY_TWO_SPACES + SIX_SPACES();
        assertEquals(expected, pad(70));
    }

    @Test
    public void spacePad_veryLargeLengthIsHandledEfficiently() {
        // 200 = 6 * 32 + 8
        String expected = repeat(THIRTY_TWO_SPACES, 6) + EIGHT_SPACES;
        assertEquals(expected, pad(200));
    }

    @Test
    public void spacePad_negativeLengthDoesNotAddSpaces() {
        // The implementation does not guard against negatives.
        // With the current algorithm a negative length results in no spaces
        // because the while loop condition fails and the bit‑mask loop never
        // matches any positive power‑of‑two bit.
        StringBuilder buf = new StringBuilder("start");
        SpacePadder.spacePad(buf, -5);
        assertEquals("start", buf.toString());
    }

    /* ----------------------------------------------------------------------
     * Private utility methods used by the tests
     * ---------------------------------------------------------------------- */

    /** Helper that pads a fresh StringBuilder and returns the resulting string. */
    private String pad(int length) {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, length);
        return sb.toString();
    }

    /** Repeats a given string N times. */
    private static String repeat(String s, int times) {
        StringBuilder sb = new StringBuilder(s.length() * times);
        for (int i = 0; i < times; i++) {
            sb.append(s);
        }
        return sb.toString();
    }

    /** Composite space strings used in assertions – they keep the test code readable. */
    private static String THREE_SPACES()   { return TWO_SPACES + ONE_SPACE; }
    private static String SIX_SPACES()      { return FOUR_SPACES + TWO_SPACES; }
    private static String SEVEN_SPACES()   { return FOUR_SPACES + TWO_SPACES + ONE_SPACE; }
    private static String NINE_SPACES()    { return EIGHT_SPACES + ONE_SPACE; }
    private static String TWENTY_FIVE_SPACES() {
        return SIXTEEN_SPACES + EIGHT_SPACES + ONE_SPACE;
    }
}
