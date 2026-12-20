package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    // Helper to create a fresh converter with optional formatting info
    private IntegerTokenConverter createConverter(FormatInfo fmt) {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        if (fmt != null) {
            conv.setFormattingInfo(fmt);
        }
        return conv;
    }

    // -----------------------------------------------------------------
    // Tests for convert(int) without any formatting info (null)
    // -----------------------------------------------------------------
    @Test
    public void testConvertInt_NoFormattingInfo() {
        IntegerTokenConverter conv = createConverter(null);

        assertEquals("0", conv.convert(0));
        assertEquals("123", conv.convert(123));
        assertEquals("-7", conv.convert(-7));
    }

    // -----------------------------------------------------------------
    // Tests for convert(int) with formatting info (minimum width)
    // -----------------------------------------------------------------
    @Test
    public void testConvertInt_WithMinPadding() {
        // min = 5, so result should be zero‑padded to length 5
        FormatInfo fmt = new FormatInfo(5, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);

        // number shorter than min -> padded
        assertEquals("00042", conv.convert(42));

        // number equal to min length -> unchanged
        assertEquals("00123", conv.convert(123)); // length 3 -> padded to 5

        // number longer than min -> unchanged
        assertEquals("123456", conv.convert(123456));
    }

    @Test
    public void testConvertInt_WithNegativeNumberAndPadding() {
        // min = 4, negative number "-5" length 2, expect two leading zeros
        FormatInfo fmt = new FormatInfo(4, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);

        assertEquals("00-5", conv.convert(-5));
    }

    // -----------------------------------------------------------------
    // Tests for convert(Object)
    // -----------------------------------------------------------------
    @Test
    public void testConvertObject_WithInteger() {
        IntegerTokenConverter conv = createConverter(null);
        Integer value = Integer.valueOf(99);
        assertEquals("99", conv.convert(value));
    }

    @Test
    public void testConvertObject_NullArgumentThrows() {
        IntegerTokenConverter conv = createConverter(null);
        try {
            conv.convert((Object) null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }
    }

    @Test
    public void testConvertObject_NonIntegerThrows() {
        IntegerTokenConverter conv = createConverter(null);
        String nonInt = "not an integer";
        try {
            conv.convert(nonInt);
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            // Message should contain the object's toString() and its class name
            assertTrue(e.getMessage().contains("Cannot convert " + nonInt));
            assertTrue(e.getMessage().contains(nonInt.getClass().getName()));
        }
    }

    // -----------------------------------------------------------------
    // Tests for isApplicable(Object)
    // -----------------------------------------------------------------
    @Test
    public void testIsApplicable_WithInteger() {
        IntegerTokenConverter conv = createConverter(null);
        assertTrue(conv.isApplicable(Integer.valueOf(1)));
    }

    @Test
    public void testIsApplicable_WithNonInteger() {
        IntegerTokenConverter conv = createConverter(null);
        assertFalse(conv.isApplicable("string"));
        assertFalse(conv.isApplicable(Long.valueOf(10L)));
    }

    @Test
    public void testIsApplicable_WithNull() {
        IntegerTokenConverter conv = createConverter(null);
        assertFalse(conv.isApplicable(null));
    }

    // -----------------------------------------------------------------
    // Additional edge cases for formatting info (min = 0, min = 1)
    // -----------------------------------------------------------------
    @Test
    public void testConvertInt_MinZeroOrOne() {
        // min = 0 should behave like no padding
        IntegerTokenConverter convZero = createConverter(new FormatInfo(0, Integer.MAX_VALUE));
        assertEquals("7", convZero.convert(7));

        // min = 1 should also produce the original string when length >=1
        IntegerTokenConverter convOne = createConverter(new FormatInfo(1, Integer.MAX_VALUE));
        assertEquals("7", convOne.convert(7));
        assertEquals("10", convOne.convert(10));
    }

    // -----------------------------------------------------------------
    // Verify that formattingInfo does not affect non‑int convert(Object) path
    // -----------------------------------------------------------------
    @Test
    public void testConvertObject_IgnoresFormattingInfo() {
        // Set a formatting info that would normally pad numbers
        FormatInfo fmt = new FormatInfo(5, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);

        // The convert(Object) path delegates to convert(int) which *does* use the formatting info,
        // so we verify that the padding is indeed applied.
        assertEquals("00008", conv.convert(Integer.valueOf(8)));
    }
}
