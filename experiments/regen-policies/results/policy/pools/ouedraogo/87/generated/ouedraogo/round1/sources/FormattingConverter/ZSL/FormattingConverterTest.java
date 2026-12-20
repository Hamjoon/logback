package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Simple concrete implementation of {@link FormattingConverter} that simply
     * returns the supplied {@link String} event.
     */
    private static class StringConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    @Test
    public void testInitialConstants() {
        assertEquals("INITIAL_BUF_SIZE should be 256", 256, FormattingConverter.INITIAL_BUF_SIZE);
        assertEquals("MAX_CAPACITY should be 1024", 1024, FormattingConverter.MAX_CAPACITY);
    }

    @Test
    public void testSetAndGetFormattingInfo() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(5, 10);
        conv.setFormattingInfo(fi);
        assertSame("getFormattingInfo should return the same instance that was set", fi, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFormattingInfoTwiceThrows() {
        StringConverter conv = new StringConverter();
        conv.setFormattingInfo(new FormatInfo(1, 2));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(3, 4));
    }

    @Test
    public void testWriteWithoutFormattingInfoAppendsRawString() {
        StringConverter conv = new StringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "raw");
        assertEquals("raw", sb.toString());
    }

    @Test
    public void testWriteNullStringWithMinPadsSpaces() {
        StringConverter conv = new StringConverter();
        conv.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE)); // min=4, max large
        StringBuilder sb = new StringBuilder();
        conv.write(sb, null);
        assertEquals("    ", sb.toString()); // four spaces
    }

    @Test
    public void testWriteNullStringWithMinZeroDoesNotPad() {
        StringConverter conv = new StringConverter();
        conv.setFormattingInfo(new FormatInfo(0, Integer.MAX_VALUE));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, null);
        assertEquals("", sb.toString());
    }

    @Test
    public void testWriteStringLongerThanMaxLeftTruncate() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(0, 3, false, true); // leftTruncate = true
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdef");
        // keep last 3 characters
        assertEquals("def", sb.toString());
    }

    @Test
    public void testWriteStringLongerThanMaxRightTruncate() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(0, 3, false, false); // leftTruncate = false (default)
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdef");
        // keep first 3 characters
        assertEquals("abc", sb.toString());
    }

    @Test
    public void testWriteStringShorterThanMinLeftPad() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(6, Integer.MAX_VALUE, true, false); // leftPad = true
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hi");
        // left pad with spaces to length 6: "    hi"
        assertEquals("    hi", sb.toString());
    }

    @Test
    public void testWriteStringShorterThanMinRightPad() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(6, Integer.MAX_VALUE, false, false); // leftPad = false
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hi");
        // right pad with spaces to length 6: "hi    "
        assertEquals("hi    ", sb.toString());
    }

    @Test
    public void testWriteStringLengthWithinMinAndMax() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(2, 5); // min=2, max=5
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abc");
        // length 3 is within 2..5, should be unchanged
        assertEquals("abc", sb.toString());
    }

    @Test
    public void testWriteStringExactlyMinPadsWhenLeftPad() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE, true, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ab"); // length 2 < min 4
        assertEquals("  ab", sb.toString()); // two spaces left
    }

    @Test
    public void testWriteStringExactlyMinPadsWhenRightPad() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE, false, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ab");
        assertEquals("ab  ", sb.toString()); // two spaces right
    }

    @Test
    public void testWriteStringExactlyMaxTruncateLeft() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(0, 3, false, true); // max=3, leftTruncate
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcd"); // length 4 > max 3
        assertEquals("bcd", sb.toString()); // last 3 chars
    }

    @Test
    public void testWriteStringExactlyMaxTruncateRight() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(0, 3, false, false); // max=3, right truncate (default)
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcd");
        assertEquals("abc", sb.toString()); // first 3 chars
    }

    @Test
    public void testWriteWithFormattingInfoNullBehavesLikeNoFormatting() {
        StringConverter conv = new StringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "noInfo");
        assertEquals("noInfo", sb.toString());
    }

    @Test
    public void testFormattingInfoCanBeRetrievedAfterWrite() {
        StringConverter conv = new StringConverter();
        FormatInfo fi = new FormatInfo(1, 2);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "x");
        assertSame(fi, conv.getFormattingInfo());
    }

    @Test
    public void testWriteWhenEventStringIsEmptyAndMinIsPositive() {
        StringConverter conv = new StringConverter();
        conv.setFormattingInfo(new FormatInfo(3, 5, false, false)); // min=3, leftPad false
        StringBuilder sb = new StringBuilder();
        conv.write(sb, ""); // empty string length 0 < min 3
        assertEquals("   ", sb.toString()); // three spaces right padded
    }

    @Test
    public void testWriteWhenEventStringIsEmptyAndLeftPadTrue() {
        StringConverter conv = new StringConverter();
        conv.setFormattingInfo(new FormatInfo(3, 5, true, false)); // leftPad true
        StringBuilder sb = new StringBuilder();
        conv.write(sb, ""); // empty string length 0 < min 3
        assertEquals("   ", sb.toString()); // three spaces left padded (same visual result)
    }

    @Test
    public void testWriteWhenEventStringLengthEqualsMaxNoTruncation() {
        StringConverter conv = new StringConverter();
        conv.setFormattingInfo(new FormatInfo(0, 4)); // max=4
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "test"); // length 4 == max
        assertEquals("test", sb.toString());
    }

    @Test
    public void testWriteWhenEventStringLengthEqualsMinNoPadding() {
        StringConverter conv = new StringConverter();
        conv.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE)); // min=4
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "four"); // length 4 == min
        assertEquals("four", sb.toString());
    }

    @Test
    public void testWriteWithMixedPaddingAndTruncation() {
        // min > max is not typical but allowed; we test that logic respects order:
        // The code first checks length > max, then length < min.
        StringConverter conv = new StringConverter();
        // min=5, max=3, leftPad true, leftTruncate true (both true)
        FormatInfo fi = new FormatInfo(5, 3, true, true);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdefg"); // length 7 > max 3 => truncate left (keep last 3)
        // after truncation we have "efg" (length 3) which is < min 5 => pad left (since leftPad true)
        // final result should be two spaces + "efg"
        assertEquals("  efg", sb.toString());
    }
}
