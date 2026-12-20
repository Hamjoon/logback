package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FormatInfo_valueOf_Test {

    /**
     * Provides a stream of arguments representing invalid formatting strings
     * together with the expected exception type.
     *
     * <p>The JSON test matrix defines several failure scenarios:
     * <ul>
     *   <li>Null input – already covered by a dedicated test.</li>
     *   <li>String ending with a dot – already covered.</li>
     *   <li>Extra dot leading to a non‑numeric second part.</li>
     *   <li>Non‑numeric min or max parts.</li>
     *   <li>Values that overflow {@code int}.</li>
     * </ul>
     * This method supplies the remaining cases.</p>
     */
    private static Stream<Arguments> invalidFormatStrings() {
        return Stream.of(// extra dot – second part contains a dot, causing Integer.parseInt to fail
        Arguments.of("123.456.789", NumberFormatException.class), // non‑numeric minimum part
        Arguments.of("abc", NumberFormatException.class), // non‑numeric maximum part
        Arguments.of("12.abc", NumberFormatException.class), // min part exceeds Integer.MAX_VALUE
        Arguments.of("2147483648", NumberFormatException.class), // max part exceeds Integer.MAX_VALUE
        Arguments.of("10.2147483648", NumberFormatException.class));
    }

    @Test
    void shouldThrowNPEWhenArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> FormatInfo.valueOf(null));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenStringEndsWithDot() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FormatInfo.valueOf("10."));
        assertTrue(ex.getMessage().contains("should not end with '.'"));
    }

    @Test
    void shouldParsePositiveMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("12");
        assertEquals(12, fi.getMin(), "min should be parsed as 12");
        assertEquals(Integer.MAX_VALUE, fi.getMax(), "max should stay at default");
        assertTrue(fi.isLeftPad(), "positive min keeps leftPad true");
        assertTrue(fi.isLeftTruncate(), "default leftTruncate remains true");
    }

    @Test
    void shouldParseNegativeMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("-7");
        // negative min means leftPad = false and min = absolute value
        assertEquals(7, fi.getMin(), "min should be absolute value of -7");
        assertFalse(fi.isLeftPad(), "negative min disables left padding");
        assertTrue(fi.isLeftTruncate(), "leftTruncate stays true");
    }

    @Test
    void shouldParsePositiveMinAndPositiveMax() {
        FormatInfo fi = FormatInfo.valueOf("5.15");
        assertEquals(5, fi.getMin());
        assertEquals(15, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    void shouldParseNegativeMinAndNegativeMax() {
        FormatInfo fi = FormatInfo.valueOf("-3.-9");
        // Both parts negative: min = 3, leftPad = false; max = 9, leftTruncate = false
        assertEquals(3, fi.getMin());
        assertEquals(9, fi.getMax());
        assertFalse(fi.isLeftPad(), "negative min disables left padding");
        assertFalse(fi.isLeftTruncate(), "negative max disables left truncation");
    }

    @Test
    void shouldParseMinAndNegativeMax() {
        FormatInfo fi = FormatInfo.valueOf("8.-4");
        assertEquals(8, fi.getMin());
        assertEquals(4, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate(), "negative max disables left truncation");
    }

    @Test
    void shouldParseNegativeMinAndMax() {
        FormatInfo fi = FormatInfo.valueOf("-6.20");
        assertEquals(6, fi.getMin());
        assertEquals(20, fi.getMax());
        assertFalse(fi.isLeftPad(), "negative min disables left padding");
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    void shouldHandleEmptyMinPartWhenDotIsFirstChar() {
        // ".7" -> min part empty, max = 7 (positive)
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin(), "min should stay default when omitted");
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    void shouldHandleEmptyMaxPartWhenDotIsLastCharThrows() {
        // Already covered by test for ending with dot; kept for clarity
        assertThrows(IllegalArgumentException.class, () -> FormatInfo.valueOf("9."));
    }

    @Test
    void shouldHandleZeroValuesCorrectly() {
        FormatInfo fi = FormatInfo.valueOf("0.0");
        assertEquals(0, fi.getMin());
        assertEquals(0, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    void equalsAndHashCodeContract() {
        FormatInfo a = FormatInfo.valueOf("3.5");
        FormatInfo b = FormatInfo.valueOf("3.5");
        FormatInfo c = FormatInfo.valueOf("-3.-5");
        assertEquals(a, b, "Objects with same positive values should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have same hashCode");
        assertNotEquals(a, c, "Objects with different sign handling should not be equal");
    }

    @ParameterizedTest(name = "[{index}] valueOf(\"{0}\") throws {1}")
    @MethodSource("invalidFormatStrings")
    void shouldThrowExpectedExceptionForInvalidStrings(String input, Class<? extends Exception> expectedException) {
        // Verify that the parsing fails with the expected exception type.
        assertThrows(expectedException, () -> FormatInfo.valueOf(input));
    }
}