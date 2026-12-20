package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IntegerTokenConverterTest {

    /**
     * Verify that convert(int) returns the plain string representation when
     * no FormattingInfo is configured.
     */
    @Test
    public void testConvertIntWithoutFormattingInfo() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // No formatting info set – getFormattingInfo() should return null
        assertNull(conv.getFormattingInfo());

        assertEquals("0", conv.convert(0));
        assertEquals("123", conv.convert(123));
        assertEquals("-5", conv.convert(-5));
    }

    /**
     * Verify that convert(int) pads with leading zeros when a minimum width
     * (min) greater than the number of digits is supplied via FormatInfo.
     */
    @Test
    public void testConvertIntWithPadding() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // min = 5, max is irrelevant for the current implementation
        conv.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));

        // 3 digits -> expect 2 leading zeros
        assertEquals("00123", conv.convert(123));
        // 1 digit -> expect 4 leading zeros
        assertEquals("00007", conv.convert(7));
        // negative number: length includes the minus sign, padding applies to the remaining digits
        assertEquals("-0004", conv.convert(-4));
    }

    /**
     * Verify that when the configured minimum width is less than or equal to the
     * length of the integer string, no padding occurs.
     */
    @Test
    public void testConvertIntWithMinLessThanLength() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        conv.setFormattingInfo(new FormatInfo(2, Integer.MAX_VALUE));

        // Length of "123" is 3 > min (2) => no padding
        assertEquals("123", conv.convert(123));
        // Length of "-12" is 3 > min (2) => no padding
        assertEquals("-12", conv.convert(-12));
        // Length of "5" is 1 < min (2) => one leading zero
        assertEquals("05", conv.convert(5));
    }

    /**
     * Verify that convert(Object) correctly delegates to convert(int) when the
     * object is an Integer.
     */
    @Test
    public void testConvertObjectWithInteger() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        conv.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));

        Integer value = Integer.valueOf(42);
        assertEquals("0042", conv.convert(value));
    }

    /**
     * Verify that convert(Object) throws IllegalArgumentException for a null argument.
     */
    @Test
    public void testConvertObjectWithNullThrows() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        try {
            conv.convert(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Null argument forbidden"));
        }
    }

    /**
     * Verify that convert(Object) throws IllegalArgumentException for an unsupported type.
     */
    @Test
    public void testConvertObjectWithUnsupportedTypeThrows() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        String notAnInteger = "123";
        try {
            conv.convert(notAnInteger);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert"));
            assertThat(e.getMessage(), containsString(notAnInteger));
        }
    }

    /**
     * Verify the behaviour of isApplicable(Object) for various inputs.
     */
    @Test
    public void testIsApplicable() {
        IntegerTokenConverter conv = new IntegerTokenConverter();

        assertTrue("Integer should be applicable", conv.isApplicable(Integer.valueOf(10)));
        assertFalse("String should not be applicable", conv.isApplicable("10"));
        assertFalse("null should not be applicable", conv.isApplicable(null));
        assertFalse("Long should not be applicable", conv.isApplicable(Long.valueOf(10L)));
    }

    /**
     * Verify that the max field of FormatInfo does not affect conversion (as per current implementation).
     */
    @Test
    public void testFormattingInfoMaxIsIgnored() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // Set max to a small value; expect no truncation because convert(int) ignores max.
        conv.setFormattingInfo(new FormatInfo(5, 2)); // min=5, max=2 (truncation would be at 2 chars if used)

        assertEquals("00123", conv.convert(123)); // padded to min=5, not truncated to max=2
    }

    /**
     * Verify that leftPad flag in FormatInfo does not interfere with zero‑padding logic.
     */
    @Test
    public void testFormattingInfoLeftPadFlagIgnored() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // leftPad = true (normally means space padding on the right), but our converter always pads with zeros on the left.
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE, true, false);
        conv.setFormattingInfo(fi);

        assertEquals("0010", conv.convert(10));
    }
}
