package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class IntegerTokenConverterTest {

    /**
     * Verify that when no {@link FormatInfo} is set the converter simply returns the
     * string representation of the integer.
     */
    @Test
    public void convertInt_withoutFormattingInfo_returnsPlainString() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // By default getFormattingInfo() returns null
        assertNull("FormattingInfo should be null by default", converter.getFormattingInfo());

        assertEquals("0", converter.convert(0));
        assertEquals("123", converter.convert(123));
        assertEquals("-45", converter.convert(-45));
    }

    /**
     * Verify that a minimum width greater than the length of the integer is honoured
     * by left‑padding with '0'.
     */
    @Test
    public void convertInt_withMinWidthGreaterThanLength_padsWithZeros() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // min = 5, max is irrelevant for this test
        converter.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE));

        // length of "7" is 1, so we expect 4 leading zeros
        assertEquals("00007", converter.convert(7));

        // length of "-12" is 3 (including sign), we expect 2 leading zeros before the sign
        // The implementation pads before the string, so sign is treated as part of the string.
        assertEquals("00-12", converter.convert(-12));

        // length of "12345" is already 5, no padding should be added
        assertEquals("12345", converter.convert(12345));
    }

    /**
     * Verify that a minimum width less than or equal to the integer's length results
     * in no padding.
     */
    @Test
    public void convertInt_withMinWidthLessThanOrEqualLength_noPadding() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(2, Integer.MAX_VALUE));

        // "99" length = 2, min = 2 -> no padding
        assertEquals("99", converter.convert(99));

        // "123" length = 3, min = 2 -> no padding
        assertEquals("123", converter.convert(123));
    }

    /**
     * Verify that {@link #convert(Object)} correctly delegates to {@link #convert(int)}
     * when the argument is an {@link Integer}.
     */
    @Test
    public void convertObject_withInteger_returnsStringRepresentation() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        converter.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE));

        Integer value = 42;
        // Expected padded result: "0042"
        assertEquals("0042", converter.convert(value));
    }

    /**
     * Verify that {@link #convert(Object)} throws an {@link IllegalArgumentException}
     * when a {@code null} argument is supplied.
     */
    @Test
    public void convertObject_withNull_throwsIllegalArgumentException() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        try {
            converter.convert((Object) null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }
    }

    /**
     * Verify that {@link #convert(Object)} throws an {@link IllegalArgumentException}
     * for objects that are not {@link Integer}s.
     */
    @Test
    public void convertObject_withNonInteger_throwsIllegalArgumentException() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        String notAnInteger = "123";

        try {
            converter.convert(notAnInteger);
            fail("Expected IllegalArgumentException for non‑Integer argument");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
            assertTrue(e.getMessage().contains(notAnInteger));
            assertTrue(e.getMessage().contains(notAnInteger.getClass().getName()));
        }
    }

    /**
     * Verify that {@link #isApplicable(Object)} returns {@code true} for {@link Integer}
     * instances.
     */
    @Test
    public void isApplicable_withInteger_returnsTrue() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertTrue(converter.isApplicable(Integer.valueOf(10)));
    }

    /**
     * Verify that {@link #isApplicable(Object)} returns {@code false} for any other type.
     */
    @Test
    public void isApplicable_withNonInteger_returnsFalse() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(Long.valueOf(10L)));
        assertFalse(converter.isApplicable(null)); // null is not an Integer
    }

    /**
     * Ensure that the maximum width defined in {@link FormatInfo} does not affect the
     * conversion result (the implementation only cares about the minimum width).
     */
    @Test
    public void convertInt_withMaxWidthSet_ignoresMax() {
        IntegerTokenConverter converter = new IntegerTokenConverter();
        // max = 2 (should be ignored), min = 4
        converter.setFormattingInfo(new FormatInfo(4, 2));

        // "9" -> padded to "0009"
        assertEquals("0009", converter.convert(9));
    }
}
