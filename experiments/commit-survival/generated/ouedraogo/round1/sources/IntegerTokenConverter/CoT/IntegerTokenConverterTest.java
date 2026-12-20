package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    /* ---------------------------------------------------------------------- */
    /*  List of public methods (for reference)                               */
    /* ---------------------------------------------------------------------- */
    // 1. public String convert(int i)
    // 2. public String convert(Object o)
    // 3. public boolean isApplicable(Object o)

    /* ---------------------------------------------------------------------- */
    /*  Basic “happy‑path” tests                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void basicConvertInt_withoutFormattingInfo_returnsStringValue() {
        IntegerTokenConverter converter = new IntegerTokenConverter(); // no FormattingInfo set
        assertEquals("123", converter.convert(123));
    }

    @Test
    public void basicConvertObject_withInteger_returnsStringValue() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertEquals("7", converter.convert(Integer.valueOf(7)));
    }

    @Test
    public void basicIsApplicable_withInteger_returnsTrue() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertTrue(converter.isApplicable(Integer.valueOf(10)));
    }

    @Test
    public void basicIsApplicable_withNonInteger_returnsFalse() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertFalse(converter.isApplicable("not an integer"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case tests                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void convertInt_withPadding_minGreaterThanLength() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // min = 5, number = 42 → expected "00042"
        converter.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));
        assertEquals("00042", converter.convert(42));
    }

    @Test
    public void convertInt_withPadding_minEqualToLength() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(2, Integer.MAX_VALUE));
        // number "99" already length 2 → no extra zeros
        assertEquals("99", converter.convert(99));
    }

    @Test
    public void convertInt_withPadding_minSmallerThanLength() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(1, Integer.MAX_VALUE));
        // number "1234" length 4 > min 1 → unchanged
        assertEquals("1234", converter.convert(1234));
    }

    @Test
    public void convertInt_negativeNumber_withPadding() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));
        // "-7" length 2 → two zeros are prefixed → "00-7"
        assertEquals("00-7", converter.convert(-7));
    }

    @Test(expected = IllegalArgumentException.class)
    public void convertObject_nullArgument_throwsException() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.convert(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void convertObject_nonIntegerArgument_throwsException() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.convert("not an integer");
    }

    @Test
    public void convertObject_integerWithFormattingInfo_appliesPadding() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(3, Integer.MAX_VALUE));
        // Integer 5 → "005"
        assertEquals("005", converter.convert(Integer.valueOf(5)));
    }
}
