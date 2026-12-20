package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for convert(int)                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void convertInt_withoutFormattingInfo_returnsPlainString() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // By default FormattingInfo is null
        assertNull("FormattingInfo should be null by default", converter.getFormattingInfo());

        assertEquals("0", converter.convert(0));
        assertEquals("123", converter.convert(123));
        assertEquals("-7", converter.convert(-7));
    }

    @Test
    public void convertInt_withMinPaddingAddsLeadingZeros() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // min = 5, max is irrelevant for this test
        FormatInfo fmt = new FormatInfo(5, Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        // Length 1 -> 4 zeros added
        assertEquals("00007", converter.convert(7));

        // Length equal to min -> no padding
        assertEquals("00123", converter.convert(123));

        // Length greater than min -> unchanged
        assertEquals("123456", converter.convert(123456));
    }

    @Test
    public void convertInt_withExactLengthDoesNotPad() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(3, Integer.MAX_VALUE));

        assertEquals("123", converter.convert(123));
        assertEquals("-12", converter.convert(-12)); // length 3, min 3 -> no padding
    }

    @Test
    public void convertInt_negativeNumberIsPaddedBeforeSign() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // Expect 5 total characters, zeros are placed before the sign according to implementation
        converter.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));

        assertEquals("000-1", converter.convert(-1));
        assertEquals("00-12", converter.convert(-12));
    }

    @Test
    public void convertInt_leftPadFlagDoesNotAffectZeroPadding() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fmt = new FormatInfo(4, Integer.MAX_VALUE, true, false); // leftPad = true
        converter.setFormattingInfo(fmt);

        // Regardless of leftPad, zeros are added to the left of the number string
        assertEquals("0005", converter.convert(5));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for convert(Object)                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void convertObject_withIntegerDelegatesToConvertInt() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));

        // Integer value 9 -> padded to 4 digits
        assertEquals("0009", converter.convert(Integer.valueOf(9)));
    }

    @Test
    public void convertObject_nullArgumentThrowsIllegalArgumentException() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        try {
            converter.convert(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }
    }

    @Test
    public void convertObject_nonIntegerArgumentThrowsIllegalArgumentException() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        String notAnInteger = "not an int";
        try {
            converter.convert(notAnInteger);
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the offending object",
                    e.getMessage().contains("Cannot convert " + notAnInteger));
            assertTrue("Exception message should contain the class name",
                    e.getMessage().contains(notAnInteger.getClass().getName()));
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for isApplicable(Object)                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void isApplicable_returnsTrueOnlyForIntegerInstances() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        assertTrue(converter.isApplicable(Integer.valueOf(1)));
        assertFalse(converter.isApplicable(Long.valueOf(1L)));
        assertFalse(converter.isApplicable("123"));
        assertFalse(converter.isApplicable(null));
    }
}
