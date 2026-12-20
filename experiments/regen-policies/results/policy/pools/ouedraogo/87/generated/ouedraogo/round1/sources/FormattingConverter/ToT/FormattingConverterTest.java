package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Simple concrete implementation of {@link FormattingConverter}
     * that just returns the supplied event (a {@link String}) from {@code convert}.
     */
    private static class StringFormattingConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;          // may be null – useful for null‑handling tests
        }
    }

    /*** getFormattingInfo / setFormattingInfo ***/

    @Test
    public void formattingInfoInitiallyNull() {
        StringFormattingConverter c = new StringFormattingConverter();
        assertNull("formattingInfo should be null before it is set", c.getFormattingInfo());
    }

    @Test
    public void setFormattingInfoSucceedsOnce() {
        StringFormattingConverter c = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(5, 10);
        c.setFormattingInfo(fi);
        assertSame("formattingInfo should be the instance we set", fi, c.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void setFormattingInfoTwiceThrows() {
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(new FormatInfo(1, 2));
        // second call must fail
        c.setFormattingInfo(new FormatInfo(3, 4));
    }

    /*** write – no FormattingInfo (raw pass‑through) ***/

    @Test
    public void writeWithoutFormattingInfoAppendsConvertedString() {
        StringFormattingConverter c = new StringFormattingConverter();
        StringBuilder sb = new StringBuilder();
        c.write(sb, "hello");
        assertEquals("hello", sb.toString());
    }

    @Test
    public void writeWithoutFormattingInfoWithNullConvertedStringAppendsNullString() {
        // convert(null) returns null, the method should treat it as a normal string (null -> "null")
        StringFormattingConverter c = new StringFormattingConverter();
        StringBuilder sb = new StringBuilder();
        c.write(sb, null);
        // The implementation of write() does not guard against a null result when formattingInfo is null,
        // it simply appends the null reference which results in the string "null".
        assertEquals("null", sb.toString());
    }

    /*** write – FormattingInfo present ***/

    @Test
    public void writeNullStringWithPositiveMinPadsSpaces() {
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE)); // min = 4, max irrelevant
        StringBuilder sb = new StringBuilder();
        c.write(sb, null); // convert(null) -> null
        assertEquals("    ", sb.toString()); // four spaces
    }

    @Test
    public void writeNullStringWithZeroMinAppendsNothing() {
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(new FormatInfo(0, Integer.MAX_VALUE));
        StringBuilder sb = new StringBuilder();
        c.write(sb, null);
        assertEquals("", sb.toString());
    }

    @Test
    public void writeStringLongerThanMaxLeftTruncateKeepsRightmost() {
        // leftTruncate = true => keep rightmost characters
        FormatInfo fi = new FormatInfo(0, 3, false, true);
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        c.write(sb, "ABCDEFGHI"); // length 9 > max 3
        assertEquals("GHI", sb.toString());
    }

    @Test
    public void writeStringLongerThanMaxRightTruncateKeepsLeftmost() {
        // leftTruncate = false (default) => keep leftmost characters
        FormatInfo fi = new FormatInfo(0, 3, false, false);
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        c.write(sb, "ABCDEFGHI");
        assertEquals("ABC", sb.toString());
    }

    @Test
    public void writeStringShorterThanMinLeftPadAddsSpacesOnLeft() {
        // leftPad = true => pad on the left
        FormatInfo fi = new FormatInfo(6, Integer.MAX_VALUE, true, false);
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        c.write(sb, "XYZ"); // length 3 < min 6
        assertEquals("   XYZ", sb.toString()); // three spaces on the left
    }

    @Test
    public void writeStringShorterThanMinRightPadAddsSpacesOnRight() {
        // leftPad = false => pad on the right
        FormatInfo fi = new FormatInfo(6, Integer.MAX_VALUE, false, false);
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        c.write(sb, "XYZ");
        assertEquals("XYZ   ", sb.toString()); // three spaces on the right
    }

    @Test
    public void writeStringLengthWithinMinMaxAppendsUnchanged() {
        FormatInfo fi = new FormatInfo(2, 10); // min 2, max 10
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        c.write(sb, "12345"); // length 5 within bounds
        assertEquals("12345", sb.toString());
    }

    /*** combination of min/max with padding/truncation flags ***/

    @Test
    public void writeStringExactlyMaxButLeftTruncateFlagIgnored() {
        // When length == max, no truncation should happen regardless of the flag.
        FormatInfo fi = new FormatInfo(0, 4, false, true);
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        c.write(sb, "WXYZ"); // length == max
        assertEquals("WXYZ", sb.toString());
    }

    @Test
    public void writeStringExactlyMinButLeftPadFlagIgnored() {
        // When length == min, no padding should happen regardless of the flag.
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, true, false);
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        c.write(sb, "12345"); // length == min
        assertEquals("12345", sb.toString());
    }

    /*** verify that subsequent writes reuse the same FormattingInfo ***/

    @Test
    public void multipleWritesReuseFormattingInfo() {
        FormatInfo fi = new FormatInfo(5, 5, false, false); // force exact length 5
        StringFormattingConverter c = new StringFormattingConverter();
        c.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();

        c.write(sb, "12");   // padded to 5 chars on right (default)
        c.write(sb, "ABCDEFGHI"); // truncated to first 5 chars
        assertEquals("12   ABCDE", sb.toString());
    }
}
