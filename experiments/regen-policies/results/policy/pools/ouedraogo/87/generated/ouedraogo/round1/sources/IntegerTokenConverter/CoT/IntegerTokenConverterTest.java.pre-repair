package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IntegerTokenConverterTest {

    /*** 1. List of public methods ***/
    // public String convert(int i)
    // public String convert(Object o)
    // public boolean isApplicable(Object o)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testConvertIntWithoutFormattingInfo() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // No formatting info set => should return plain string representation
        assertEquals("0", conv.convert(0));
        assertEquals("123", conv.convert(123));
        assertEquals("-45", conv.convert(-45));
    }

    @Test
    public void testConvertIntWithPadding() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // set min width = 5, no max, leftPad default (true)
        conv.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));
        assertEquals("00000", conv.convert(0));          // length 1 -> 4 zeros + "0"
        assertEquals("00123", conv.convert(123));        // length 3 -> 2 zeros + "123"
        assertEquals("-0012", conv.convert(-12));        // length 3 ("-12") -> 2 zeros + "-12"
    }

    @Test
    public void testConvertIntWithMinLessThanLength() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        conv.setFormattingInfo(new FormatInfo(2, Integer.MAX_VALUE));
        // min = 2, number length already >=2, no padding
        assertEquals("99", conv.convert(99));
        assertEquals("-5", conv.convert(-5)); // length 2 (including '-') -> no padding
    }

    @Test
    public void testConvertObjectWithInteger() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        Integer value = Integer.valueOf(777);
        assertEquals("777", conv.convert(value));
    }

    @Test
    public void testIsApplicable() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        assertTrue(conv.isApplicable(Integer.valueOf(10)));
        assertFalse(conv.isApplicable("not an integer"));
        assertFalse(conv.isApplicable(null));
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectNullThrowsException() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        conv.convert((Object) null);
    }

    @Test
    public void testConvertObjectNonIntegerThrowsException() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        try {
            conv.convert("string");
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert"));
        }
    }

    @Test
    public void testConvertObjectRespectsFormattingInfo() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        conv.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));
        // The formatting info is stored in the converter, so convert(Object) should honour it
        assertEquals("0010", conv.convert(Integer.valueOf(10)));
        assertEquals("0000", conv.convert(Integer.valueOf(0)));
    }

    @Test
    public void testConvertIntWithVeryLargeNumber() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // No formatting info, just ensure no overflow or truncation
        long large = 123456789012345L;
        // IntegerTokenConverter only works with int, so we test the max int value
        assertEquals(String.valueOf(Integer.MAX_VALUE), conv.convert(Integer.MAX_VALUE));
    }

    @Test
    public void testConvertIntWithNegativeAndPadding() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        conv.setFormattingInfo(new FormatInfo(6, Integer.MAX_VALUE));
        // "-123" length = 4, need 2 leading zeros before the sign
        assertEquals("-00123", conv.convert(-123));
    }

    @Test
    public void testConvertIntWhenFormattingInfoIsNullExplicitly() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // Explicitly set formattingInfo to null (though setter never used, we can simulate by reflection)
        // Since we cannot change the internal state without reflection, we rely on default (null)
        assertEquals("42", conv.convert(42));
    }
}
