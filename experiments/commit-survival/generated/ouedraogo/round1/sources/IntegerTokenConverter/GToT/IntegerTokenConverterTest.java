package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IntegerTokenConverterTest {

    /* --------------------------------------------------------------------- *
     *  Public method: String convert(int i)
     * --------------------------------------------------------------------- */

    @Test
    public void convertInt_withoutFormattingInfo_returnsPlainString() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // No formatting info set – should return plain integer string
        assertEquals("123", converter.convert(123));
        assertEquals("-5", converter.convert(-5));
        assertEquals("0", converter.convert(0));
    }

    @Test
    public void convertInt_withPadding_formatsWithLeadingZeros() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // min = 5, max is irrelevant for this converter
        FormatInfo fi = new FormatInfo(5, 10);
        converter.setFormattingInfo(fi);

        assertEquals("00123", converter.convert(123));   // length 3 → 2 zeros
        assertEquals("00000", converter.convert(0));     // length 1 → 4 zeros
    }

    @Test
    public void convertInt_minSmallerThanLength_returnsUnchangedString() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fi = new FormatInfo(2, 10); // min smaller than number length
        converter.setFormattingInfo(fi);

        assertEquals("12345", converter.convert(12345)); // length 5 > min 2
    }

    @Test
    public void convertInt_negativeNumberWithPadding_prependsZerosBeforeMinusSign() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fi = new FormatInfo(6, 10);
        converter.setFormattingInfo(fi);

        // "-7" has length 2, need 4 leading zeros -> "0000-7"
        assertEquals("0000-7", converter.convert(-7));
    }

    @Test
    public void convertInt_negativeMin_isIgnoredAndReturnsPlainString() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fi = new FormatInfo(-3, 10);
        converter.setFormattingInfo(fi);

        assertEquals("-42", converter.convert(-42));
    }

    /* --------------------------------------------------------------------- *
     *  Public method: String convert(Object o)
     * --------------------------------------------------------------------- */

    @Test
    public void convertObject_withIntegerDelegatesToConvertInt() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        FormatInfo fi = new FormatInfo(4, 10);
        converter.setFormattingInfo(fi);

        // Integer object should be converted with the same formatting rules
        assertEquals("0010", converter.convert(Integer.valueOf(10)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void convertObject_nullArgument_throwsIllegalArgumentException() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.convert(null);
    }

    @Test
    public void convertObject_nonIntegerArgument_throwsIllegalArgumentException() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        try {
            converter.convert("not an integer");
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert"));
            assertThat(e.getMessage(), containsString("java.lang.String"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Public method: boolean isApplicable(Object o)
     * --------------------------------------------------------------------- */

    @Test
    public void isApplicable_withInteger_returnsTrue() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertTrue(converter.isApplicable(Integer.valueOf(5)));
    }

    @Test
    public void isApplicable_withNonInteger_returnsFalse() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(Long.valueOf(10L)));
    }

    @Test
    public void isApplicable_withNull_returnsFalse() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertFalse(converter.isApplicable(null));
    }
}
