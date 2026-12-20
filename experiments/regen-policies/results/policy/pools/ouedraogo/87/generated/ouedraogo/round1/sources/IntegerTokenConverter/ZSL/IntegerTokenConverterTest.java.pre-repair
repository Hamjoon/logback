package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IntegerTokenConverterTest {

    /**
     * Helper to create a fresh converter with optional formatting info.
     */
    private IntegerTokenConverter createConverter(FormatInfo fi) {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        if (fi != null) {
            conv.setFormattingInfo(fi);
        }
        return conv;
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for convert(int)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void convertInt_withoutFormattingInfo_returnsPlainString() {
        IntegerTokenConverter conv = createConverter(null);
        assertEquals("0", conv.convert(0));
        assertEquals("123", conv.convert(123));
        assertEquals("-5", conv.convert(-5));
    }

    @Test
    public void convertInt_withMinSmallerThanNumberLength_returnsPlainString() {
        // min = 2, number length = 3 -> no padding
        FormatInfo fi = new FormatInfo(2, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fi);
        assertEquals("123", conv.convert(123));
    }

    @Test
    public void convertInt_withMinEqualToNumberLength_returnsPlainString() {
        FormatInfo fi = new FormatInfo(3, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fi);
        assertEquals("123", conv.convert(123));
    }

    @Test
    public void convertInt_withMinGreaterThanNumberLength_padsWithZeros() {
        // min = 5, number = 42 -> "00042"
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fi);
        assertEquals("00042", conv.convert(42));

        // also test negative numbers: min = 6, number = -7 -> "000-7"? 
        // The implementation pads before the sign because it works on the string returned by Integer.toString.
        // Integer.toString(-7) => "-7", length 2, need 4 zeros -> "0000-7"
        FormatInfo fiNeg = new FormatInfo(6, Integer.MAX_VALUE);
        IntegerTokenConverter convNeg = createConverter(fiNeg);
        assertEquals("0000-7", convNeg.convert(-7));
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for convert(Object)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void convertObject_withInteger_returnsSameAsConvertInt() {
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE);
        IntegerTokenConverter conv = createConverter(fi);
        Integer value = Integer.valueOf(9);
        assertEquals(conv.convert(9), conv.convert((Object) value));
        assertEquals("0009", conv.convert((Object) value));
    }

    @Test
    public void convertObject_nullArgument_throwsIllegalArgumentException() {
        IntegerTokenConverter conv = createConverter(null);
        try {
            conv.convert((Object) null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Null argument forbidden"));
        }
    }

    @Test
    public void convertObject_nonIntegerArgument_throwsIllegalArgumentException() {
        IntegerTokenConverter conv = createConverter(null);
        String notAnInt = "123";
        try {
            conv.convert(notAnInt);
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), allOf(
                    containsString("Cannot convert"),
                    containsString(notAnInt),
                    containsString(notAnInt.getClass().getName())
            ));
        }
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for isApplicable(Object)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void isApplicable_returnsTrueForInteger() {
        IntegerTokenConverter conv = createConverter(null);
        assertTrue(conv.isApplicable(Integer.valueOf(10)));
    }

    @Test
    public void isApplicable_returnsFalseForOtherTypes() {
        IntegerTokenConverter conv = createConverter(null);
        assertFalse(conv.isApplicable("string"));
        assertFalse(conv.isApplicable(Long.valueOf(5L)));
        assertFalse(conv.isApplicable(null)); // null is not an instance of Integer
    }

    /* --------------------------------------------------------------------- */
    /*                     Additional edge cases                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void convertInt_zeroPaddingWhenMinIsZeroOrNegative() {
        // min = 0 -> no padding
        FormatInfo fiZero = new FormatInfo(0, Integer.MAX_VALUE);
        IntegerTokenConverter convZero = createConverter(fiZero);
        assertEquals("7", convZero.convert(7));

        // min = -3 (illegal but accepted by FormatInfo) -> behaves like 0
        FormatInfo fiNeg = new FormatInfo(-3, Integer.MAX_VALUE);
        IntegerTokenConverter convNeg = createConverter(fiNeg);
        assertEquals("7", convNeg.convert(7));
    }

    @Test
    public void convertInt_ignoresMaxAndLeftPadFlags() {
        // max = 2, leftPad = true (irrelevant for the current implementation)
        FormatInfo fi = new FormatInfo(5, 2, true, false);
        IntegerTokenConverter conv = createConverter(fi);
        // min = 5 still applies
        assertEquals("00123", conv.convert(123));
    }
}
