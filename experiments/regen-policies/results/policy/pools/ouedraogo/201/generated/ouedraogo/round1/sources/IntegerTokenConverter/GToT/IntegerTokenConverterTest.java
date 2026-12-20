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
        // By default, FormattingConverter's formattingInfo is null.
        // No need to set anything here.
    }

    /*** Tests for public String convert(int i) ***/

    @Test
    public void testConvertInt_NoFormattingInfo_ReturnsPlainString() {
        // formattingInfo is null by default
        String result = converter.convert(123);
        assertEquals("123", result);
    }

    @Test
    public void testConvertInt_WithMinPadding_PadsWithZeros() {
        // Set a FormattingInfo with min > number length
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(5);          // we want at least 5 characters
        fmt.setMax(Integer.MAX_VALUE); // max is irrelevant for this test
        converter.setFormattingInfo(fmt);

        String result = converter.convert(42); // "42" length 2 -> expect "00042"
        assertEquals("00042", result);
    }

    @Test
    public void testConvertInt_WithMinEqualToLength_NoPadding() {
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(3); // length of "123" is 3
        fmt.setMax(Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        String result = converter.convert(123);
        assertEquals("123", result);
    }

    @Test
    public void testConvertInt_WithMinLessThanLength_NoPadding() {
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(2); // length of "1234" is 4 > min
        fmt.setMax(Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        String result = converter.convert(1234);
        assertEquals("1234", result);
    }

    @Test
    public void testConvertInt_NegativeNumber_WithPadding() {
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(5); // "-5" length = 2, expect "00-5"
        fmt.setMax(Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        String result = converter.convert(-5);
        assertEquals("00-5", result);
    }

    /*** Tests for public String convert(Object o) ***/

    @Test
    public void testConvertObject_WithInteger_ReturnsSameAsConvertInt() {
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(4);
        fmt.setMax(Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        String result = converter.convert(Integer.valueOf(7));
        // expected "0007"
        assertEquals("0007", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObject_NullArgument_ThrowsException() {
        converter.convert((Object) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObject_NonIntegerArgument_ThrowsException() {
        converter.convert("not an integer");
    }

    /*** Tests for public boolean isApplicable(Object o) ***/

    @Test
    public void testIsApplicable_WithInteger_ReturnsTrue() {
        assertTrue(converter.isApplicable(Integer.valueOf(10)));
    }

    @Test
    public void testIsApplicable_WithNonInteger_ReturnsFalse() {
        assertFalse(converter.isApplicable(Long.valueOf(10L)));
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(null));
    }

    /*** Additional edge‑case tests ***/

    @Test
    public void testConvertInt_WithZeroMin_NoPaddingEvenIfNumberIsZero() {
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(0);
        fmt.setMax(Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        String result = converter.convert(0);
        assertEquals("0", result);
    }

    @Test
    public void testConvertInt_LargeNumber_NoOverflowInPaddingLogic() {
        // Use a min larger than the number length but still reasonable
        FormatInfo fmt = new FormatInfo();
        fmt.setMin(12);
        fmt.setMax(Integer.MAX_VALUE);
        converter.setFormattingInfo(fmt);

        int large = 1234567; // length 7
        String result = converter.convert(large);
        // Expect 5 leading zeros + number = total 12 chars
        assertEquals("000001234567", result);
    }
}
