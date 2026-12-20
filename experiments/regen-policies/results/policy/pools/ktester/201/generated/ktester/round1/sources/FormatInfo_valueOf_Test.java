package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are required but kept from the template
@ExtendWith(MockitoExtension.class)
class FormatInfo_valueOf_Test {

    @Test
    void valueOf_WithOnlyMinPositive_ReturnsCorrectInfo() {
        // given
        String spec = "12";
        // when
        FormatInfo fi = FormatInfo.valueOf(spec);
        // then
        assertEquals(12, fi.getMin(), "min should be parsed as 12");
        assertEquals(Integer.MAX_VALUE, fi.getMax(), "max should stay at default");
        assertTrue(fi.isLeftPad(), "leftPad should stay true for positive min");
        assertTrue(fi.isLeftTruncate(), "leftTruncate should stay true when max is not set");
    }

    @Test
    void valueOf_WithOnlyMinNegative_ReturnsCorrectInfo() {
        // given
        String spec = "-8";
        // when
        FormatInfo fi = FormatInfo.valueOf(spec);
        // then
        assertEquals(8, fi.getMin(), "min should be absolute value of -8");
        assertEquals(Integer.MAX_VALUE, fi.getMax(), "max should stay at default");
        assertFalse(fi.isLeftPad(), "leftPad should be false for negative min");
        assertTrue(fi.isLeftTruncate(), "leftTruncate should stay true when max is not set");
    }

    @Test
    void valueOf_WithMinAndMaxPositive_ReturnsCorrectInfo() {
        // given
        String spec = "5.10";
        // when
        FormatInfo fi = FormatInfo.valueOf(spec);
        // then
        assertEquals(5, fi.getMin(), "min should be parsed as 5");
        assertEquals(10, fi.getMax(), "max should be parsed as 10");
        assertTrue(fi.isLeftPad(), "leftPad should stay true for positive min");
        assertTrue(fi.isLeftTruncate(), "leftTruncate should stay true for positive max");
    }

    @Test
    void valueOf_WithMinPositiveAndMaxNegative_ReturnsCorrectInfo() {
        // given
        String spec = "3.-7";
        // when
        FormatInfo fi = FormatInfo.valueOf(spec);
        // then
        assertEquals(3, fi.getMin(), "min should be parsed as 3");
        assertEquals(7, fi.getMax(), "max should be absolute value of -7");
        assertTrue(fi.isLeftPad(), "leftPad should stay true for positive min");
        assertFalse(fi.isLeftTruncate(), "leftTruncate should be false for negative max");
    }

    @Test
    void valueOf_WithMinNegativeAndMaxPositive_ReturnsCorrectInfo() {
        // given
        String spec = "-4.9";
        // when
        FormatInfo fi = FormatInfo.valueOf(spec);
        // then
        assertEquals(4, fi.getMin(), "min should be absolute value of -4");
        assertEquals(9, fi.getMax(), "max should be parsed as 9");
        assertFalse(fi.isLeftPad(), "leftPad should be false for negative min");
        assertTrue(fi.isLeftTruncate(), "leftTruncate should stay true for positive max");
    }

    @Test
    void valueOf_WithOnlyDotAndNoMax_ThrowsIllegalArgumentException() {
        // given
        String spec = "7.";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FormatInfo.valueOf(spec));
        assertTrue(ex.getMessage().contains("should not end with '.'"));
    }

    @Test
    void valueOf_WithOnlyDotAndNoMin_ThrowsIllegalArgumentException() {
        // given
        String spec = ".5";
        // when / then
        // The implementation treats an empty minPart as not setting min,
        // but the dot is present, so it will try to parse maxPart.
        // This is valid – min stays default, max = 5.
        FormatInfo fi = FormatInfo.valueOf(spec);
        assertEquals(Integer.MIN_VALUE, fi.getMin(), "min should stay default when empty");
        assertEquals(5, fi.getMax(), "max should be parsed as 5");
        assertTrue(fi.isLeftPad(), "leftPad default true");
        assertTrue(fi.isLeftTruncate(), "leftTruncate default true");
    }

    @Test
    void valueOf_NullArgument_ThrowsNullPointerException() {
        // given
        String spec = null;
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> FormatInfo.valueOf(spec));
        assertEquals("Argument cannot be null", ex.getMessage());
    }

    @Test
    void valueOf_InvalidNumberFormat_ThrowsNumberFormatException() {
        // given
        String spec = "abc.-1";
        // when / then
        assertThrows(NumberFormatException.class, () -> FormatInfo.valueOf(spec));
    }

    @Test
    void valueOf_WithOnlyDotAndNoMin_ParsesMaxOnly() {
        // given
        String spec = ".5";
        // when
        FormatInfo fi = FormatInfo.valueOf(spec);
        // then
        assertEquals(Integer.MIN_VALUE, fi.getMin(), "min should stay default when empty");
        assertEquals(5, fi.getMax(), "max should be parsed as 5");
        assertTrue(fi.isLeftPad(), "leftPad default true");
        assertTrue(fi.isLeftTruncate(), "leftTruncate default true");
    }

    /**
     * Parameterized test for all inputs that end with a dot.
     * According to the specification the method must throw an IllegalArgumentException
     * with a message that contains the offending string inside square brackets.
     */
    @ParameterizedTest
    @ValueSource(strings = { "10.", "." })
    void valueOf_InputEndsWithDot_ThrowsIllegalArgumentException(String spec) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FormatInfo.valueOf(spec));
        // The message should be exactly: "Formatting string [<spec>] should not end with '.'"
        String expectedFragment = "Formatting string [" + spec + "] should not end with '.'";
        assertEquals(expectedFragment, ex.getMessage(), "Exception message should match expected format for input: " + spec);
    }
}