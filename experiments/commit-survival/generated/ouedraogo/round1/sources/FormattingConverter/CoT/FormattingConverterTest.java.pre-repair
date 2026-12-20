package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /** 
     * Simple concrete implementation of FormattingConverter that just returns the
     * event (assumed to be a String) from {@link #convert(Object)}.
     */
    private static class StringFormattingConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /*** 1. List of public methods ***/
    // public FormatInfo getFormattingInfo()
    // public void setFormattingInfo(FormatInfo formattingInfo)
    // public void write(StringBuilder buf, String event)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testSetAndGetFormattingInfo() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(5, 10);
        conv.setFormattingInfo(fi);
        assertSame("FormattingInfo returned by getter must be the same instance set", fi, conv.getFormattingInfo());
    }

    @Test
    public void testWriteWithoutFormattingInfoSimplyAppends() {
        StringFormattingConverter conv = new StringFormattingConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hello");
        assertEquals("hello", sb.toString());
    }

    /*** 3. Edge‑case & exception tests ***/

    @Test(expected = IllegalStateException.class)
    public void testSetFormattingInfoTwiceThrows() {
        StringFormattingConverter conv = new StringFormattingConverter();
        conv.setFormattingInfo(new FormatInfo(1, 2));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(3, 4));
    }

    @Test
    public void testWriteWithNullResultAndMinPadding() {
        // Converter that returns null
        FormattingConverter<String> conv = new FormattingConverter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE); // min = 4, max irrelevant
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "any");
        // Expect 4 spaces because result is null and min > 0
        assertEquals("    ", sb.toString());
        assertEquals(4, sb.length());
    }

    @Test
    public void testWriteTruncateRightWhenTooLongAndLeftTruncateFalse() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(0, 5, false, false); // max =5, leftTruncate = false
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ABCDEFGHIJ"); // length 10 > max 5
        // Should keep first 5 characters
        assertEquals("ABCDE", sb.toString());
    }

    @Test
    public void testWriteTruncateLeftWhenTooLongAndLeftTruncateTrue() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(0, 3, false, true); // max =3, leftTruncate = true
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "1234567"); // length 7 > max 3
        // Should keep last 3 characters
        assertEquals("567", sb.toString());
    }

    @Test
    public void testWritePadLeftWhenShorterThanMinAndLeftPadTrue() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(6, Integer.MAX_VALUE, true, false); // min =6, leftPad = true
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abc"); // length 3 < min 6
        // Expect 3 leading spaces then "abc"
        assertEquals("   abc", sb.toString());
    }

    @Test
    public void testWritePadRightWhenShorterThanMinAndLeftPadFalse() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, false, false); // min =5, leftPad = false
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "xy"); // length 2 < min 5
        // Expect "xy" followed by 3 spaces
        assertEquals("xy   ", sb.toString());
    }

    @Test
    public void testWriteWhenLengthBetweenMinAndMaxLeavesStringUnchanged() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(2, 10, true, false); // min=2, max=10
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "12345"); // length 5 fits between 2 and 10
        assertEquals("12345", sb.toString());
    }

    @Test
    public void testWriteWithZeroMinAndMaxDoesNotAlterString() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(0, 0, false, false); // max=0 forces truncation to empty string
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "data");
        // max = 0, so result should be empty string (leftTruncate false -> substring(0,0))
        assertEquals("", sb.toString());
    }

    @Test
    public void testWriteWhenFormattingInfoIsNullEvenIfConvertReturnsNull() {
        StringFormattingConverter conv = new StringFormattingConverter() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        // Do NOT set FormattingInfo (remains null)
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // According to implementation, if formattingInfo == null, it just appends the raw string (null -> "null")
        // However, StringBuilder.append(null) appends "null". Verify that behaviour.
        assertEquals("null", sb.toString());
    }

    /*** 4. Additional sanity checks ***/

    @Test
    public void testFormattingInfoCanBeSetToNullViaConstructorDefaults() {
        StringFormattingConverter conv = new StringFormattingConverter();
        // No formattingInfo set – should be null
        assertNull(conv.getFormattingInfo());
    }

    @Test
    public void testWriteWithEmptyStringAndPositiveMinPadsSpaces() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE, false, false); // min=4, right pad
        conv.setFormattingInfo(fi);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, ""); // empty string length 0 < min 4
        assertEquals("    ", sb.toString()); // four spaces
    }
}
