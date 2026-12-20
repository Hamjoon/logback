package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    private IntegerTokenConverter converter;

    @Before
    public void setUp() {
        converter = new IntegerTokenConverter();
    }

    /* -------------------------------------------------------------
     *  Tests for convert(int)
     * ------------------------------------------------------------- */

    @Test
    public void convertInt_withoutFormattingInfo_returnsPlainString() {
        assertEquals("0", converter.convert(0));
        assertEquals("42", converter.convert(42));
        assertEquals("-7", converter.convert(-7));
    }

    @Test
    public void convertInt_withMinLessThanLength_returnsUnpaddedString() {
        // min = 2, number length = 3 (123) -> no padding
        converter.setFormattingInfo(new FormatInfo(2, Integer.MAX_VALUE));
        assertEquals("123", converter.convert(123));

        // min = 1, number length = 3 (negative) -> no padding
        converter.setFormattingInfo(new FormatInfo(1, Integer.MAX_VALUE));
        assertEquals("-99", converter.convert(-99));
    }

    @Test
    public void convertInt_withMinEqualToLength_returnsExactString() {
        // 3 digits, min = 3
        converter.setFormattingInfo(new FormatInfo(3, Integer.MAX_VALUE));
        assertEquals("123", converter.convert(123));

        // negative number, length = 3 ("-12"), min = 3
        converter.setFormattingInfo(new FormatInfo(3, Integer.MAX_VALUE));
        assertEquals("-12", converter.convert(-12));
    }

    @Test
    public void convertInt_withMinGreaterThanLength_padsWithZeros() {
        // min = 5, number = 123 -> "00123"
        converter.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));
        assertEquals("00123", converter.convert(123));

        // min = 6, number = -5 -> "00-5"
        converter.setFormattingInfo(new FormatInfo(6, Integer.MAX_VALUE));
        assertEquals("00-5", converter.convert(-5));

        // min = 4, number = 0 -> "0000"
        converter.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));
        assertEquals("0000", converter.convert(0));
    }

    @Test
    public void convertInt_ignoresMaxValueOfFormatInfo() {
        // max is irrelevant for current implementation
        converter.setFormattingInfo(new FormatInfo(5, 2));
        assertEquals("00123", converter.convert(123));
    }

    /* -------------------------------------------------------------
     *  Tests for convert(Object)
     * ------------------------------------------------------------- */

    @Test
    public void convertObject_withIntegerDelegatesToConvertInt() {
        converter.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));
        assertEquals("0012", converter.convert(Integer.valueOf(12)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void convertObject_withNull_throwsException() {
        converter.convert(null);
    }

    @Test
    public void convertObject_withNonInteger_throwsExceptionWithMessage() {
        try {
            converter.convert("not an integer");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
            assertTrue(e.getMessage().contains("java.lang.String"));
        }
    }

    /* -------------------------------------------------------------
     *  Tests for isApplicable(Object)
     * ------------------------------------------------------------- */

    @Test
    public void isApplicable_returnsTrueForInteger() {
        assertTrue(converter.isApplicable(Integer.valueOf(5)));
    }

    @Test
    public void isApplicable_returnsFalseForNonInteger() {
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(Long.valueOf(10L)));
    }

    @Test
    public void isApplicable_returnsFalseForNull() {
        assertFalse(converter.isApplicable(null));
    }
}
