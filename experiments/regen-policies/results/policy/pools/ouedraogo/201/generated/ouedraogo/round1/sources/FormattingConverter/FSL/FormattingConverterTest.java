package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Minimal concrete implementation of the abstract {@link FormattingConverter}
     * that simply returns the supplied event (which is a {@link String}) from
     * {@link #convert(Object)}.
     */
    private static class SimpleFormattingConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    @Test
    public void write_withoutFormattingInfo_appendsConvertedString() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        StringBuilder buf = new StringBuilder();

        conv.write(buf, "hello");

        assertEquals("hello", buf.toString());
    }

    @Test(expected = IllegalStateException.class)
    public void setFormattingInfo_twice_throwsIllegalStateException() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        conv.setFormattingInfo(new FormatInfo(1, 2));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(3, 4));
    }

    @Test
    public void write_leftPad_true_padsOnTheLeft() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        // min = 5, leftPad = true, max not relevant for this case
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, true, false);
        conv.setFormattingInfo(fi);

        StringBuilder buf = new StringBuilder();
        conv.write(buf, "a"); // length 1 < min 5

        // Expect 4 spaces on the left followed by "a"
        assertEquals("    a", buf.toString());
    }

    @Test
    public void write_leftPad_false_padsOnTheRight() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        // min = 5, leftPad = false (right pad)
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, false, false);
        conv.setFormattingInfo(fi);

        StringBuilder buf = new StringBuilder();
        conv.write(buf, "ab"); // length 2 < min 5

        // Expect "ab" followed by 3 spaces
        assertEquals("ab   ", buf.toString());
    }

    @Test
    public void write_leftTruncate_true_truncatesFromLeft() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        // max = 3, leftTruncate = true
        FormatInfo fi = new FormatInfo(0, 3, false, true);
        conv.setFormattingInfo(fi);

        StringBuilder buf = new StringBuilder();
        conv.write(buf, "abcdef"); // length 6 > max 3

        // Left‑truncate keeps the rightmost characters
        assertEquals("def", buf.toString());
    }

    @Test
    public void write_leftTruncate_false_truncatesFromRight() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        // max = 3, leftTruncate = false (default)
        FormatInfo fi = new FormatInfo(0, 3, false, false);
        conv.setFormattingInfo(fi);

        StringBuilder buf = new StringBuilder();
        conv.write(buf, "abcdef"); // length 6 > max 3

        // Right‑truncate keeps the leftmost characters
        assertEquals("abc", buf.toString());
    }

    @Test
    public void write_stringLengthExactlyBetweenMinAndMax_appendsUnchanged() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        // min = 2, max = 5
        FormatInfo fi = new FormatInfo(2, 5, false, false);
        conv.setFormattingInfo(fi);

        StringBuilder buf = new StringBuilder();
        conv.write(buf, "four"); // length 4 is between 2 and 5

        assertEquals("four", buf.toString());
    }

    @Test
    public void write_nullString_withPositiveMin_padsWithSpaces() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        // min = 4, max irrelevant when s == null
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE);
        conv.setFormattingInfo(fi);

        StringBuilder buf = new StringBuilder();
        conv.write(buf, null); // convert returns null

        // Expect exactly four spaces
        assertEquals("    ", buf.toString());
    }

    @Test
    public void write_nullString_withZeroMin_producesEmptyString() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        // min = 0
        FormatInfo fi = new FormatInfo(0, Integer.MAX_VALUE);
        conv.setFormattingInfo(fi);

        StringBuilder buf = new StringBuilder();
        conv.write(buf, null); // convert returns null

        assertEquals("", buf.toString());
    }

    @Test
    public void getFormattingInfo_returnsPreviouslySetInstance() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        FormatInfo fi = new FormatInfo(1, 2);
        conv.setFormattingInfo(fi);

        assertSame(fi, conv.getFormattingInfo());
    }

    @Test
    public void write_multipleCalls_respectsSameFormattingInfoEachTime() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter();
        // leftPad = true, min = 3
        FormatInfo fi = new FormatInfo(3, Integer.MAX_VALUE, true, false);
        conv.setFormattingInfo(fi);

        StringBuilder buf = new StringBuilder();
        conv.write(buf, "x");   // first call -> "  x"
        conv.write(buf, "yz");  // second call -> " yz"
        // buffer now contains concatenated results
        assertEquals("  x yz", buf.toString());
    }
}
