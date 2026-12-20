package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    /* -------------------------------------------------
     *  Public method signatures extracted from the class
     * -------------------------------------------------
     *  public String convert(int i)
     *  public String convert(Object o)
     *  public boolean isApplicable(Object o)
     * ------------------------------------------------- */

    /**
     * Helper to create a fresh converter without any formatting info.
     */
    private IntegerTokenConverter newConverter() {
        return new IntegerTokenConverter();
    }

    /* ==========================
     *  Basic functionality tests
     * ========================== */

    @Test
    public void testConvertIntWithoutFormattingInfo() {
        IntegerTokenConverter conv = newConverter();
        // default formattingInfo is null
        assertEquals("0", conv.convert(0));
        assertEquals("123", conv.convert(123));
        assertEquals("-45", conv.convert(-45));
    }

    @Test
    public void testConvertIntWithPaddingWhenMinGreaterThanLength() {
        IntegerTokenConverter conv = newConverter();
        // set a formattingInfo with min = 5 (pad with leading zeros)
        conv.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));
        assertEquals("00001", conv.convert(1));
        assertEquals("00123", conv.convert(123));
        // negative numbers keep the sign, padding counts the sign character
        assertEquals("-0012", conv.convert(-12));
    }

    @Test
    public void testConvertIntWithPaddingWhenMinLessThanOrEqualLength() {
        IntegerTokenConverter conv = newConverter();
        conv.setFormattingInfo(new FormatInfo(2, Integer.MAX_VALUE));
        // length == min, no extra zeros
        assertEquals("12", conv.convert(12));
        // length > min, also no padding
        assertEquals("1234", conv.convert(1234));
    }

    @Test
    public void testConvertIntWithZeroMin() {
        IntegerTokenConverter conv = newConverter();
        conv.setFormattingInfo(new FormatInfo(0, Integer.MAX_VALUE));
        assertEquals("7", conv.convert(7));
        assertEquals("-7", conv.convert(-7));
    }

    @Test
    public void testConvertObjectWithInteger() {
        IntegerTokenConverter conv = newConverter();
        Integer value = Integer.valueOf(42);
        assertEquals("42", conv.convert(value));
    }

    @Test
    public void testConvertObjectNullThrowsIllegalArgumentException() {
        IntegerTokenConverter conv = newConverter();
        try {
            conv.convert(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }
    }

    @Test
    public void testConvertObjectUnsupportedTypeThrowsIllegalArgumentException() {
        IntegerTokenConverter conv = newConverter();
        String notAnInteger = "not an int";
        try {
            conv.convert(notAnInteger);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
            assertTrue(e.getMessage().contains(notAnInteger));
        }
    }

    @Test
    public void testIsApplicableWithInteger() {
        IntegerTokenConverter conv = newConverter();
        assertTrue(conv.isApplicable(Integer.valueOf(10)));
    }

    @Test
    public void testIsApplicableWithNonInteger() {
        IntegerTokenConverter conv = newConverter();
        assertFalse(conv.isApplicable("string"));
        assertFalse(conv.isApplicable(Long.valueOf(5L)));
    }

    @Test
    public void testIsApplicableWithNullReturnsFalse() {
        IntegerTokenConverter conv = newConverter();
        assertFalse(conv.isApplicable(null));
    }

    /* ==========================
     *  Edge‑case & formatting tests
     * ========================== */

    @Test
    public void testConvertIntNegativeNumberPaddingBehaviour() {
        IntegerTokenConverter conv = newConverter();
        // min = 4, number "-9" has length 2 (including sign)
        conv.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));
        assertEquals("-009", conv.convert(-9));
    }

    @Test
    public void testConvertIntLargeNumberWithSmallMinDoesNotTruncate() {
        IntegerTokenConverter conv = newConverter();
        conv.setFormattingInfo(new FormatInfo(2, Integer.MAX_VALUE));
        // number length (10) > min (2) -> should be unchanged
        assertEquals("1234567890", conv.convert(1234567890));
    }

    @Test
    public void testConvertIntWhenFormattingInfoIsSetToNullRestoresDefaultBehaviour() {
        IntegerTokenConverter conv = newConverter();
        conv.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));
        assertEquals("00099", conv.convert(99));

        // Reset formattingInfo to null (simulating no formatting)
        conv.setFormattingInfo(null);
        assertEquals("99", conv.convert(99));
    }
}
