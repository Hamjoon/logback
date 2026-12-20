package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    /* ----------------------------------------------------------------------
     *  List of public methods in IntegerTokenConverter
     * ----------------------------------------------------------------------
     *  public String convert(int i)
     *  public String convert(Object o)
     *  public boolean isApplicable(Object o)
     * ---------------------------------------------------------------------- */

    /**
     * Basic test for {@link IntegerTokenConverter#convert(int)} when no
     * {@link FormatInfo} has been set (i.e. the default behaviour).
     */
    @Test
    public void testConvertInt_NoFormattingInfo() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // By default getFormattingInfo() returns null
        assertNull("FormattingInfo should be null by default", converter.getFormattingInfo());

        assertEquals("0", converter.convert(0));
        assertEquals("123", converter.convert(123));
        assertEquals("-7", converter.convert(-7));
        assertEquals(String.valueOf(Integer.MAX_VALUE), converter.convert(Integer.MAX_VALUE));
        assertEquals(String.valueOf(Integer.MIN_VALUE), converter.convert(Integer.MIN_VALUE));
    }

    /**
     * Test zero‑padding when a {@link FormatInfo} with a minimum width is set.
     */
    @Test
    public void testConvertInt_WithPadding() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // min = 5, max is irrelevant for this converter (use 0)
        FormatInfo fmt = new FormatInfo(5, 0);
        converter.setFormattingInfo(fmt);

        // length of "42" is 2 → three leading zeros expected
        assertEquals("00042", converter.convert(42));

        // length already >= min → no padding
        assertEquals("12345", converter.convert(12345));

        // negative number: length includes the '-' sign
        assertEquals("00-7", converter.convert(-7)); // "-7" length = 2, min=5 → 3 zeros before sign
    }

    /**
     * Edge case where the requested minimum width is smaller than the number
     * of digits (including sign). No padding must be added.
     */
    @Test
    public void testConvertInt_MinSmallerThanLength() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(2, 0));

        // "1234".length() == 4 > min (2) → result unchanged
        assertEquals("1234", converter.convert(1234));
        // "-99".length() == 3 > min (2) → result unchanged
        assertEquals("-99", converter.convert(-99));
    }

    /**
     * Verify that {@link IntegerTokenConverter#convert(Object)} correctly
     * delegates to the primitive version when the argument is an {@link Integer}.
     */
    @Test
    public void testConvertObject_IntegerArgument() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        Integer val = Integer.valueOf(256);
        assertEquals("256", converter.convert(val));
    }

    /**
     * {@code convert(Object)} must throw {@link IllegalArgumentException}
     * when the argument is {@code null}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConvertObject_NullArgument() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.convert(null);
    }

    /**
     * {@code convert(Object)} must throw {@link IllegalArgumentException}
     * for arguments that are not {@link Integer}.
     */
    @Test
    public void testConvertObject_InvalidType() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        try {
            converter.convert("not an integer");
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
            assertTrue(e.getMessage().contains("java.lang.String"));
        }
    }

    /**
     * {@code isApplicable(Object)} should return {@code true} only for
     * {@link Integer} instances.
     */
    @Test
    public void testIsApplicable() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        assertTrue(converter.isApplicable(Integer.valueOf(10)));
        assertFalse(converter.isApplicable(Long.valueOf(10L)));
        assertFalse(converter.isApplicable("10"));
        assertFalse(converter.isApplicable(null));
    }
}
