package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    /* --------------------------------------------------------------
     *  convert(int) – without any FormattingInfo (default behaviour)
     * -------------------------------------------------------------- */
    @Test
    public void convertInt_withoutFormattingInfo_returnsPlainString() {
        IntegerTokenConverter conv = new IntegerTokenConverter();

        assertEquals("0", conv.convert(0));
        assertEquals("123", conv.convert(123));
        assertEquals("-7", conv.convert(-7));
    }

    /* --------------------------------------------------------------
     *  convert(int) – with a minimum width (zero‑padding)
     * -------------------------------------------------------------- */
    @Test
    public void convertInt_withPadding_addsLeadingZeros() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // min = 5, max = Integer.MAX_VALUE (no truncation)
        conv.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));

        // length < min → zeros are added
        assertEquals("00007", conv.convert(7));

        // length == min → no padding
        assertEquals("00123", conv.convert(123));

        // length > min → original string is returned unchanged
        assertEquals("12345", conv.convert(12345));

        // negative numbers: sign is part of the string, zeros are added before it
        conv.setFormattingInfo(new FormatInfo(6, Integer.MAX_VALUE));
        assertEquals("000-12", conv.convert(-12));
    }

    /* --------------------------------------------------------------
     *  convert(Object) – valid Integer instance
     * -------------------------------------------------------------- */
    @Test
    public void convertObject_withInteger_returnsSameAsConvertInt() {
        IntegerTokenConverter conv = new IntegerTokenConverter();

        // default (no FormattingInfo)
        assertEquals("42", conv.convert(Integer.valueOf(42)));

        // with padding
        conv.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));
        assertEquals("0042", conv.convert(Integer.valueOf(42)));
    }

    /* --------------------------------------------------------------
     *  convert(Object) – null argument
     * -------------------------------------------------------------- */
    @Test
    public void convertObject_nullArgument_throwsIllegalArgumentException() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        try {
            conv.convert(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  convert(Object) – unsupported type
     * -------------------------------------------------------------- */
    @Test
    public void convertObject_unsupportedType_throwsIllegalArgumentException() {
        IntegerTokenConverter conv = new IntegerTokenConverter();

        Object notAnInteger = "not an int";
        try {
            conv.convert(notAnInteger);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            // Message must contain the string representation of the object and its class name
            assertTrue(e.getMessage().contains("Cannot convert"));
            assertTrue(e.getMessage().contains(notAnInteger.toString()));
            assertTrue(e.getMessage().contains(notAnInteger.getClass().getName()));
        }
    }

    /* --------------------------------------------------------------
     *  isApplicable(Object) – various inputs
     * -------------------------------------------------------------- */
    @Test
    public void isApplicable_correctlyIdentifiesIntegerObjects() {
        IntegerTokenConverter conv = new IntegerTokenConverter();

        assertTrue(conv.isApplicable(Integer.valueOf(1)));
        assertTrue(conv.isApplicable(0));                     // autoboxed int → Integer
        assertFalse(conv.isApplicable(Long.valueOf(1L)));
        assertFalse(conv.isApplicable("123"));
        assertFalse(conv.isApplicable(null));
    }

    /* --------------------------------------------------------------
     *  convert(int) – ensure that a custom max value does not affect output
     * -------------------------------------------------------------- */
    @Test
    public void convertInt_withMaxDoesNotTruncate() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        // Set min = 3, max = 2 (max is ignored by the current implementation)
        conv.setFormattingInfo(new FormatInfo(3, 2));

        // length 2 (< min) → padded to 3 characters
        assertEquals("001", conv.convert(1));

        // length 4 (> min) → returned unchanged, max is not applied
        assertEquals("1234", conv.convert(1234));
    }

    /* --------------------------------------------------------------
     *  convert(Object) – verify that formattingInfo set on the converter
     *  influences the object conversion path as well
     * -------------------------------------------------------------- */
    @Test
    public void convertObject_respectsFormattingInfo() {
        IntegerTokenConverter conv = new IntegerTokenConverter();
        conv.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));

        assertEquals("00099", conv.convert(Integer.valueOf(99)));
    }
}
