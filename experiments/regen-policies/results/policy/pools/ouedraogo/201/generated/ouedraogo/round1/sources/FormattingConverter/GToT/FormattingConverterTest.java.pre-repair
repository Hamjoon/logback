package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link FormattingConverter}
     * that returns a predefined string from {@link #convert(Object)}.
     */
    private static class SimpleFormattingConverter extends FormattingConverter<String> {
        private final String valueToReturn;

        SimpleFormattingConverter(String valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public String convert(String event) {
            // In this test converter the event is ignored – we just return the preset value.
            return valueToReturn;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 1.  Tests for getFormattingInfo() / setFormattingInfo()                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFormattingInfo() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter("foo");
        FormatInfo fi = new FormatInfo(2, 5);
        conv.setFormattingInfo(fi);
        assertSame("FormattingInfo returned by getter must be the same instance set earlier",
                fi, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFormattingInfoTwiceThrows() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter("foo");
        conv.setFormattingInfo(new FormatInfo(1, 3));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(2, 4));
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  Tests for write(StringBuilder, E) – no FormattingInfo set          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteWithoutFormattingInfoAppendsRawString() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter("raw");
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "anyEvent");
        assertEquals("raw", sb.toString());
    }

    @Test
    public void testWriteWithoutFormattingInfoWhenConvertReturnsNull() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter(null);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "anyEvent");
        // According to the implementation, a null string is appended unchanged
        // (i.e., nothing is appended)
        assertEquals("", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Tests for write when FormattingInfo is present – various branches   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteWhenStringIsNullAndMinIsPositivePadsSpaces() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter(null);
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE); // min = 4, max irrelevant
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "event");
        assertEquals("    ", sb.toString()); // 4 spaces
    }

    @Test
    public void testWriteWhenStringIsNullAndMinIsZeroAddsNothing() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter(null);
        FormatInfo fi = new FormatInfo(0, Integer.MAX_VALUE);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "event");
        assertEquals("", sb.toString());
    }

    @Test
    public void testWriteWhenStringLongerThanMax_LeftTruncateTrue() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter("ABCDEFGHIJ");
        // max = 5, leftTruncate = true -> keep rightmost 5 chars
        FormatInfo fi = new FormatInfo(0, 5, false, true);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "event");
        assertEquals("FGHIJ", sb.toString());
    }

    @Test
    public void testWriteWhenStringLongerThanMax_LeftTruncateFalse() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter("ABCDEFGHIJ");
        // max = 5, leftTruncate = false -> keep leftmost 5 chars
        FormatInfo fi = new FormatInfo(0, 5, false, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "event");
        assertEquals("ABCDE", sb.toString());
    }

    @Test
    public void testWriteWhenStringShorterThanMin_LeftPadTrue() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter("ab");
        // min = 5, leftPad = true -> spaces on the left
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, true, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "event");
        assertEquals("   ab", sb.toString()); // 3 spaces + "ab"
    }

    @Test
    public void testWriteWhenStringShorterThanMin_LeftPadFalse() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter("ab");
        // min = 5, leftPad = false -> spaces on the right
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, false, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "event");
        assertEquals("ab   ", sb.toString()); // "ab" + 3 spaces
    }

    @Test
    public void testWriteWhenStringLengthWithinMinAndMaxAppendsUnchanged() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter("hello");
        // min = 2, max = 10 -> length 5 fits
        FormatInfo fi = new FormatInfo(2, 10);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "event");
        assertEquals("hello", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  Edge‑case tests for illegal arguments in FormatInfo (if any)      */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testFormatInfoValueOfWithInvalidStringThrows() {
        // According to the public API, valueOf should throw IllegalArgumentException
        // for malformed input. The exact format is not defined here, but any
        // obviously invalid string will trigger the exception.
        FormatInfo.valueOf("invalid-format-info");
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  Verify that write does not modify the buffer when no conversion   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteDoesNotAlterBufferWhenConvertReturnsNullAndMinZero() {
        SimpleFormattingConverter conv = new SimpleFormattingConverter(null);
        FormatInfo fi = new FormatInfo(0, 10);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder("prefix");
        conv.write(sb, "event");
        assertEquals("prefix", sb.toString());
    }
}
