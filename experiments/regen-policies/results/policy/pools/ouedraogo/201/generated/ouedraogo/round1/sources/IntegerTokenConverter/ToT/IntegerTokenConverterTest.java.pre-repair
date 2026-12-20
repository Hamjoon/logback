package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    /**
     * Helper to create a fresh converter with optional {@link FormatInfo}.
     */
    private IntegerTokenConverter createConverter(FormatInfo fmt) {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        if (fmt != null) {
            conv.setFormattingInfo(fmt);
        }
        return conv;
    }

    /* -------------------------------------------------------
     *  Tests for convert(int)
     * ------------------------------------------------------- */

    @Test
    public void convertInt_withoutFormattingInfo_returnsPlainString() {
        IntegerTokenConverter conv = createConverter(null);
        assertEquals("0", conv.convert(0));
        assertEquals("42", conv.convert(42));
        assertEquals("-7", conv.convert(-7));
    }

    @Test
    public void convertInt_withFormattingInfoPadsWithZerosWhenNeeded() {
        // min = 5, so numbers shorter than 5 digits get leading zeros
        FormatInfo fmt = new FormatInfo(5, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);

        assertEquals("00001", conv.convert(1));
        assertEquals("00042", conv.convert(42));
        assertEquals("-0007", conv.convert(-7)); // sign is part of length, padding after sign
        assertEquals("00123", conv.convert(123));
        // number already 5 digits, no extra padding
        assertEquals("12345", conv.convert(12345));
    }

    @Test
    public void convertInt_withFormattingInfo_minSmallerOrEqualLength_NoPadding() {
        FormatInfo fmt = new FormatInfo(2, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);

        assertEquals("0", conv.convert(0));   // length 1 < min 2 => padded
        assertEquals("00", conv.convert(0)); // actually need to test; but 0 length=1, min=2 -> padded to "00"
        // Let's verify:
        assertEquals("00", conv.convert(0));

        // length 2 equals min, no extra padding
        assertEquals("10", conv.convert(10));
        // length > min, unchanged
        assertEquals("123", conv.convert(123));
    }

    @Test
    public void convertInt_withFormattingInfo_minZeroBehavesLikeNoFormatting() {
        FormatInfo fmt = new FormatInfo(0, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);

        assertEquals("7", conv.convert(7));
        assertEquals("-7", conv.convert(-7));
        assertEquals("123456", conv.convert(123456));
    }

    /* -------------------------------------------------------
     *  Tests for convert(Object)
     * ------------------------------------------------------- */

    @Test
    public void convertObject_withIntegerDelegatesToConvertInt() {
        IntegerTokenConverter conv = createConverter(null);
        Integer input = 123;
        assertEquals("123", conv.convert((Object) input));
    }

    @Test
    public void convertObject_withNullThrowsIllegalArgumentException() {
        IntegerTokenConverter conv = createConverter(null);
        try {
            conv.convert((Object) null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }
    }

    @Test
    public void convertObject_withNonIntegerThrowsIllegalArgumentException() {
        IntegerTokenConverter conv = createConverter(null);
        String notAnInt = "abc";
        try {
            conv.convert(notAnInt);
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            // message must contain the offending object and its class name
            assertTrue(e.getMessage().contains(notAnInt));
            assertTrue(e.getMessage().contains(notAnInt.getClass().getName()));
        }
    }

    /* -------------------------------------------------------
     *  Tests for isApplicable(Object)
     * ------------------------------------------------------- */

    @Test
    public void isApplicable_returnsTrueOnlyForIntegerInstances() {
        IntegerTokenConverter conv = createConverter(null);
        assertTrue(conv.isApplicable(Integer.valueOf(5)));
        assertFalse(conv.isApplicable(Long.valueOf(5L)));
        assertFalse(conv.isApplicable("5"));
        assertFalse(conv.isApplicable(null));
    }

    /* -------------------------------------------------------
     *  Edge‑case tests (negative numbers and large min values)
     * ------------------------------------------------------- */

    @Test
    public void convertInt_negativeNumberWithLargeMinPadsAfterSign() {
        // min = 6, number "-12" length = 3 (sign + digits)
        FormatInfo fmt = new FormatInfo(6, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);
        assertEquals("-00012", conv.convert(-12));
    }

    @Test
    public void convertInt_minMuchLargerThanNumberProducesOnlyZerosAndNumber() {
        FormatInfo fmt = new FormatInfo(10, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);
        assertEquals("0000000015", conv.convert(15));
    }

    @Test
    public void convertInt_zeroWithFormattingInfoPadsCorrectly() {
        FormatInfo fmt = new FormatInfo(4, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fmt);
        assertEquals("0000", conv.convert(0));
    }
}
