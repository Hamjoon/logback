package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FormatInfo_valueOf_Test {

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSuccessfulParseCases() {
        return Stream.of(// Empty string → defaults
        arguments("", Integer.MIN_VALUE, Integer.MAX_VALUE, true, true), // Positive min only
        arguments("10", 10, Integer.MAX_VALUE, true, true), arguments("0", 0, Integer.MAX_VALUE, true, true), // Positive min & max
        arguments("8.3", 8, 3, true, true), arguments("15.0", 15, 0, true, true), // Negative min only
        arguments("-7", 7, Integer.MAX_VALUE, false, true), arguments("-0", 0, Integer.MAX_VALUE, false, true), // Negative max only (positive min)
        arguments("12.-4", 12, 4, true, false), // Both parts negative
        arguments("-9.-2", 9, 2, false, false), // Empty min part (dot at start)
        arguments(".6", Integer.MIN_VALUE, 6, true, true), arguments(".-8", Integer.MIN_VALUE, 8, true, false), // Zero values for both parts
        arguments("0.0", 0, 0, true, true), // Large values – note that negating Integer.MIN_VALUE overflows,
        // resulting in the same value (still negative). The flag is still
        // switched to false.
        arguments("2147483647.-2147483648", 2147483647, // overflowed absolute value
        Integer.MIN_VALUE, true, false));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideExceptionParseCases() {
        return Stream.of(// IllegalArgumentException – string ends with dot
        arguments("5.", IllegalArgumentException.class, "should not end with '.'"), // IllegalArgumentException – single dot only
        arguments(".", IllegalArgumentException.class, "should not end with '.'"), // NumberFormatException – non‑numeric min
        arguments("abc", NumberFormatException.class, null), // NumberFormatException – non‑numeric max
        arguments("12.3x", NumberFormatException.class, null), // NumberFormatException – overflow positive min
        arguments("2147483648", NumberFormatException.class, null), // NumberFormatException – overflow negative min
        arguments("-2147483649", NumberFormatException.class, null), // NumberFormatException – overflow max part
        arguments("5.2147483648", NumberFormatException.class, null), // NumberFormatException – multiple dots (second dot makes max non‑numeric)
        arguments("5.6.7", NumberFormatException.class, null), // NumberFormatException – minus sign without digits (min part)
        arguments("-", NumberFormatException.class, null), // NumberFormatException – minus sign without digits (max part)
        arguments("5.-", NumberFormatException.class, null));
    }

    @Test
    void shouldThrowNPEWhenArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> FormatInfo.valueOf(null));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenStringEndsWithDot() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FormatInfo.valueOf("5."));
        assertTrue(ex.getMessage().contains("should not end with '.'"));
    }

    @Test
    void shouldParseEmptyStringToDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        // defaults are MIN_VALUE / MAX_VALUE with left pad/truncate true
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    void shouldParsePositiveMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("7");
        assertEquals(7, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    void shouldParseNegativeMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("-8");
        // negative min flips sign and disables left padding
        assertEquals(8, fi.getMin());
        assertFalse(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
    }

    @Test
    void shouldParsePositiveMinAndPositiveMax() {
        FormatInfo fi = FormatInfo.valueOf("3.12");
        assertEquals(3, fi.getMin());
        assertEquals(12, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    void shouldParsePositiveMinAndNegativeMax() {
        FormatInfo fi = FormatInfo.valueOf("4.-9");
        assertEquals(4, fi.getMin());
        // negative max flips sign and disables left truncation
        assertEquals(9, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    void shouldParseOnlyNegativeMax() {
        FormatInfo fi = FormatInfo.valueOf(".-15");
        // min part is empty → default
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(15, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    void shouldParseOnlyPositiveMax() {
        FormatInfo fi = FormatInfo.valueOf(".20");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(20, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → min={1}, max={2}, leftPad={3}, leftTruncate={4}")
    @MethodSource("provideSuccessfulParseCases")
    void shouldParseCorrectly(String input, int expectedMin, int expectedMax, boolean expectedLeftPad, boolean expectedLeftTruncate) {
        FormatInfo fi = FormatInfo.valueOf(input);
        assertEquals(expectedMin, fi.getMin(), "min value");
        assertEquals(expectedMax, fi.getMax(), "max value");
        assertEquals(expectedLeftPad, fi.isLeftPad(), "leftPad flag");
        assertEquals(expectedLeftTruncate, fi.isLeftTruncate(), "leftTruncate flag");
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → throws {1}")
    @MethodSource("provideExceptionParseCases")
    void shouldThrowExpectedException(String input, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
        Throwable ex = assertThrows(expectedException, () -> FormatInfo.valueOf(input));
        if (expectedMessageFragment != null && !expectedMessageFragment.isEmpty()) {
            assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message should contain '" + expectedMessageFragment + "'");
        }
    }
}
