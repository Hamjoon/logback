package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    /**
     * Verify that {@code convert(int)} returns the plain string representation
     * when no {@link FormatInfo} is set.
     */
    @Test
    public void testConvertInt_NoFormattingInfo() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        assertEquals("0", converter.convert(0));
        assertEquals("123", converter.convert(123));
        assertEquals("-5", converter.convert(-5));
    }

    /**
     * Verify that {@code convert(int)} pads with leading zeros when a minimum
     * width is defined in {@link FormatInfo}.
     */
    @Test
    public void testConvertInt_WithMinPadding() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // min = 5, max = Integer.MAX_VALUE (no truncation)
        FormatInfo fmt = new FormatInfo(5, Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        // length < min -> padded
        assertEquals("00007", converter.convert(7));
        assertEquals("-0007", converter.convert(-7)); // sign is part of the string, padding after sign

        // length == min -> no extra padding
        assertEquals("00123", converter.convert(123));

        // length > min -> unchanged
        assertEquals("12345", converter.convert(12345));
    }

    /**
     * Verify that {@code convert(int)} respects a {@code min} value of zero
     * (i.e., no padding should be added regardless of the number's length).
     */
    @Test
    public void testConvertInt_MinZero() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fmt = new FormatInfo(0, Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        assertEquals("9", converter.convert(9));
        assertEquals("-123", converter.convert(-123));
    }

    /**
     * Verify that {@code convert(Object)} correctly delegates to {@code convert(int)}
     * for {@link Integer} arguments.
     */
    @Test
    public void testConvertObject_Integer() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fmt = new FormatInfo(4, Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        assertEquals("0010", converter.convert(Integer.valueOf(10)));
        assertEquals("-001", converter.convert(Integer.valueOf(-1)));
    }

    /**
     * Verify that {@code convert(Object)} throws {@link IllegalArgumentException}
     * when the argument is {@code null}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConvertObject_NullArgument() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.convert(null);
    }

    /**
     * Verify that {@code convert(Object)} throws {@link IllegalArgumentException}
     * when the argument is not an {@link Integer}.
     */
    @Test
    public void testConvertObject_NonInteger() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        try {
            converter.convert("not an integer");
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
            assertTrue(e.getMessage().contains("java.lang.String"));
        }
    }

    /**
     * Verify {@code isApplicable(Object)} returns {@code true} only for {@link Integer}
     * instances and {@code false} otherwise.
     */
    @Test
    public void testIsApplicable() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        assertTrue(converter.isApplicable(Integer.valueOf(1)));
        assertFalse(converter.isApplicable(Long.valueOf(1L)));
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(null)); // null is not an instance of Integer
    }

    /**
     * Edge case: large integer values with a small minimum width should not be truncated.
     */
    @Test
    public void testConvertInt_LargeNumberSmallMin() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fmt = new FormatInfo(2, Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        // 123456 has length 6 > min(2) -> unchanged
        assertEquals("123456", converter.convert(123456));
    }

    /**
     * Edge case: negative number with padding – the sign should be preserved and
     * zero padding applied after the sign.
     */
    @Test
    public void testConvertInt_NegativeWithPadding() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fmt = new FormatInfo(5, Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        // "-7" length = 2, need 3 leading zeros after the sign
        assertEquals("-0007", converter.convert(-7));
    }
}
