package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link FormattingConverter}
     * that returns a predefined string irrespective of the event.
     */
    private static class StubFormattingConverter extends FormattingConverter<String> {
        private final String toReturn;

        StubFormattingConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            // ignore the event – the test controls the returned value directly
            return toReturn;
        }
    }

    /**
     * Helper that creates a fresh StringBuilder for each test.
     */
    private StringBuilder newBuf() {
        return new StringBuilder();
    }

    /* --------------------------------------------------------------------- */
    /* 1. No FormattingInfo – the raw converted string (or "null") is used   */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_withoutFormattingInfo_appendsConvertedString() {
        StubFormattingConverter conv = new StubFormattingConverter("hello");
        StringBuilder buf = newBuf();

        conv.write(buf, "anyEvent");

        assertEquals("hello", buf.toString());
    }

    @Test
    public void write_withoutFormattingInfo_andNullConvertedString_appendsNullLiteral() {
        StubFormattingConverter conv = new StubFormattingConverter(null);
        StringBuilder buf = newBuf();

        conv.write(buf, "anyEvent");

        // StringBuilder.append(null) appends the string "null"
        assertEquals("null", buf.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Setting FormattingInfo twice must fail                           */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void setFormattingInfo_twice_throwsIllegalStateException() {
        StubFormattingConverter conv = new StubFormattingConverter("x");
        conv.setFormattingInfo(new FormatInfo(1, 2));
        // second call should raise
        conv.setFormattingInfo(new FormatInfo(3, 4));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Null converted value with a non‑null FormattingInfo               */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_nullConvertedString_withMinPadsSpaces() {
        StubFormattingConverter conv = new StubFormattingConverter(null);
        FormatInfo fmt = new FormatInfo(5, 10); // min = 5, max = 10, defaults: leftPad = false
        conv.setFormattingInfo(fmt);

        StringBuilder buf = newBuf();
        conv.write(buf, "event");

        // Expect exactly 5 spaces (left pad because leftPad default is false → rightPad, but for null we always left‑pad)
        assertEquals(5, buf.length());
        assertThat(buf.toString(), matchesPattern("^\\s{5}$"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Truncation when length > max                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_stringLongerThanMax_leftTruncateTrue_keepsRightmost() {
        StubFormattingConverter conv = new StubFormattingConverter("ABCDEFGHIJ"); // length 10
        FormatInfo fmt = new FormatInfo(0, 4, false, true); // max = 4, leftTruncate = true
        conv.setFormattingInfo(fmt);

        StringBuilder buf = newBuf();
        conv.write(buf, "event");

        // Keep last 4 characters: "GHIJ"
        assertEquals("GHIJ", buf.toString());
    }

    @Test
    public void write_stringLongerThanMax_leftTruncateFalse_keepsLeftmost() {
        StubFormattingConverter conv = new StubFormattingConverter("ABCDEFGHIJ"); // length 10
        FormatInfo fmt = new FormatInfo(0, 4, false, false); // max = 4, leftTruncate = false
        conv.setFormattingInfo(fmt);

        StringBuilder buf = newBuf();
        conv.write(buf, "event");

        // Keep first 4 characters: "ABCD"
        assertEquals("ABCD", buf.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 5. Padding when length < min                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_stringShorterThanMin_leftPadTrue_padsOnLeft() {
        StubFormattingConverter conv = new StubFormattingConverter("cat"); // length 3
        FormatInfo fmt = new FormatInfo(6, 10, true, false); // min = 6, leftPad = true
        conv.setFormattingInfo(fmt);

        StringBuilder buf = newBuf();
        conv.write(buf, "event");

        // Expected: three spaces + "cat"
        assertEquals("   cat", buf.toString());
        assertEquals(6, buf.length());
    }

    @Test
    public void write_stringShorterThanMin_leftPadFalse_padsOnRight() {
        StubFormattingConverter conv = new StubFormattingConverter("cat"); // length 3
        FormatInfo fmt = new FormatInfo(6, 10, false, false); // min = 6, leftPad = false
        conv.setFormattingInfo(fmt);

        StringBuilder buf = newBuf();
        conv.write(buf, "event");

        // Expected: "cat" + three spaces
        assertEquals("cat   ", buf.toString());
        assertEquals(6, buf.length());
    }

    /* --------------------------------------------------------------------- */
    /* 6. Length already within [min, max] – no padding/truncation          */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_stringLengthWithinBounds_isAppendedUnchanged() {
        StubFormattingConverter conv = new StubFormattingConverter("hello"); // length 5
        FormatInfo fmt = new FormatInfo(3, 10); // min = 3, max = 10
        conv.setFormattingInfo(fmt);

        StringBuilder buf = newBuf();
        conv.write(buf, "event");

        assertEquals("hello", buf.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 7. Edge case: min == max and string shorter – should pad to exact   */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_stringShorterThanExactMinMax_padsAccordingToLeftPadFlag() {
        StubFormattingConverter conv = new StubFormattingConverter("xy"); // length 2
        FormatInfo fmt = new FormatInfo(5, 5, true, false); // min = max = 5, leftPad = true
        conv.setFormattingInfo(fmt);

        StringBuilder buf = newBuf();
        conv.write(buf, "event");

        // Expected 3 spaces + "xy"
        assertEquals("   xy", buf.toString());
        assertEquals(5, buf.length());
    }

    /* --------------------------------------------------------------------- */
    /* 8. Edge case: max == 0 (should truncate everything)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void write_stringWithMaxZero_resultsInEmptyString() {
        StubFormattingConverter conv = new StubFormattingConverter("nonempty");
        FormatInfo fmt = new FormatInfo(0, 0, false, false); // max = 0
        conv.setFormattingInfo(fmt);

        StringBuilder buf = newBuf();
        conv.write(buf, "event");

        // Truncation to length 0 yields empty string
        assertEquals("", buf.toString());
    }
}
