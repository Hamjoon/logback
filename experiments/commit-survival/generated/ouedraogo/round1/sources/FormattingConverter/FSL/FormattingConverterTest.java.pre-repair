package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link FormattingConverter}
     * that returns a predefined string from {@link #convert(Object)}.
     */
    private static class StubConverter extends FormattingConverter<String> {
        private final String valueToReturn;

        StubConverter(String valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public String convert(String event) {
            // The event is irrelevant for this stub – we always return the preset value.
            return valueToReturn;
        }
    }

    // ------------------------------------------------------------------------
    // Tests for getFormattingInfo / setFormattingInfo
    // ------------------------------------------------------------------------

    @Test
    public void setFormattingInfoSucceedsWhenNotPreviouslySet() {
        StubConverter conv = new StubConverter("any");
        FormatInfo fi = new FormatInfo(2, 5);
        conv.setFormattingInfo(fi);
        assertSame("FormattingInfo should be the same instance that was set", fi, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void setFormattingInfoThrowsIfAlreadySet() {
        StubConverter conv = new StubConverter("any");
        conv.setFormattingInfo(new FormatInfo(1, 3));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(2, 4));
    }

    // ------------------------------------------------------------------------
    // Tests for write(StringBuilder, E) – no FormattingInfo (raw pass‑through)
    // ------------------------------------------------------------------------

    @Test
    public void writeAppendsResultWhenFormattingInfoIsNull() {
        StubConverter conv = new StubConverter("hello");
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("hello", sb.toString());
    }

    @Test
    public void writeAppendsNullWhenFormattingInfoIsNullAndConvertReturnsNull() {
        StubConverter conv = new StubConverter(null);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // StringBuilder.append((String) null) appends the literal "null"
        assertEquals("null", sb.toString());
    }

    // ------------------------------------------------------------------------
    // Tests for write when FormattingInfo is present
    // ------------------------------------------------------------------------

    @Test
    public void writePadsSpacesWhenConvertReturnsNullAndMinIsPositive() {
        StubConverter conv = new StubConverter(null);
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE); // min = 4, max huge
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("    ", sb.toString()); // four spaces
    }

    @Test
    public void writeTruncatesFromLeftWhenLeftTruncateIsTrue() {
        StubConverter conv = new StubConverter("ABCDEFGHIJ"); // length = 10
        // max = 6, leftTruncate = true
        FormatInfo fi = new FormatInfo(0, 6, false, true);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // Expected: keep rightmost 6 characters -> "FGHIJ"
        // Actually substring(len - max) = substring(10 - 6) = substring(4) = "EFGHIJ"
        assertEquals("EFGHIJ", sb.toString());
    }

    @Test
    public void writeTruncatesFromRightWhenLeftTruncateIsFalse() {
        StubConverter conv = new StubConverter("ABCDEFGHIJ"); // length = 10
        // max = 6, leftTruncate = false (default)
        FormatInfo fi = new FormatInfo(0, 6, false, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // Expected: keep leftmost 6 characters -> "ABCDEF"
        assertEquals("ABCDEF", sb.toString());
    }

    @Test
    public void writeLeftPadsWhenStringShorterThanMinAndLeftPadIsTrue() {
        StubConverter conv = new StubConverter("XY"); // length = 2
        // min = 5, leftPad = true
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, true, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // Expected: three leading spaces then "XY"
        assertEquals("   XY", sb.toString());
    }

    @Test
    public void writeRightPadsWhenStringShorterThanMinAndLeftPadIsFalse() {
        StubConverter conv = new StubConverter("XY"); // length = 2
        // min = 5, leftPad = false (right pad)
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, false, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // Expected: "XY" followed by three spaces
        assertEquals("XY   ", sb.toString());
    }

    @Test
    public void writeAppendsUnchangedWhenLengthWithinMinAndMax() {
        StubConverter conv = new StubConverter("12345"); // length = 5
        // min = 3, max = 10
        FormatInfo fi = new FormatInfo(3, 10, false, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("12345", sb.toString());
    }

    @Test
    public void writeHandlesExactMinLengthWithoutPadding() {
        StubConverter conv = new StubConverter("ABC"); // length = 3
        // min = 3, max = 10
        FormatInfo fi = new FormatInfo(3, 10, true, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // Length equals min, no padding should be added
        assertEquals("ABC", sb.toString());
    }

    @Test
    public void writeHandlesExactMaxLengthWithoutTruncation() {
        StubConverter conv = new StubConverter("123456"); // length = 6
        // max = 6
        FormatInfo fi = new FormatInfo(0, 6, false, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // Length equals max, string should be unchanged
        assertEquals("123456", sb.toString());
    }

    @Test
    public void writeWithMinGreaterThanMaxStillFollowsLogic() {
        // This is an edge case – the library does not forbid min > max.
        // According to the implementation:
        //   * If len > max → truncation path
        //   * else if len < min → padding path
        // We'll verify that padding takes precedence when len < min even if max is smaller.
        StubConverter conv = new StubConverter("AB"); // length = 2
        // min = 5, max = 3, leftPad = true
        FormatInfo fi = new FormatInfo(5, 3, true, false);
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // Expected: left‑pad to 5 characters → three spaces + "AB"
        assertEquals("   AB", sb.toString());
    }
}
