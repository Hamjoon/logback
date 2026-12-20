package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Duration_buildBySeconds_Test {

    private static Stream<Arguments> normalTypicalProvider() {
        return Stream.of(Arguments.of(0.0, 0L, "Zero seconds should result in 0 milliseconds."), Arguments.of(1.5, 1500L, "Positive fractional seconds are multiplied by 1000 and truncated to long."), Arguments.of(-2.3, -2300L, "Negative seconds produce negative milliseconds."), Arguments.of(0.9999, 999L, "Truncation occurs when the product is not an exact integer."), Arguments.of(123456789.123, 123_456_789_123L, "Large positive value still fits into a long after conversion."));
    }

    private static Stream<Arguments> specialFloatingPointProvider() {
        return Stream.of(// (long) Double.NaN == 0L
        Arguments.of(Double.NaN, 0L, "NaN is cast to long as 0, resulting in a duration of 0 ms."), // (long) Double.POSITIVE_INFINITY == Long.MAX_VALUE
        Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE, "Positive infinity is cast to Long.MAX_VALUE, yielding the maximum possible millisecond value."), // (long) Double.NEGATIVE_INFINITY == Long.MIN_VALUE
        Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE, "Negative infinity is cast to Long.MIN_VALUE, yielding the minimum possible millisecond value."));
    }

    private static Stream<Arguments> positiveOverflowProvider() {
        // The value just below Long.MAX_VALUE / 1000 = 9_223_372_036_854_775.807
        // safe margin
        double justBelow = 9_223_372_036_854_775.0;
        // will overflow when multiplied
        double justAbove = 9_223_372_036_854_776.0;
        return Stream.of(Arguments.of(justBelow, Long.MAX_VALUE, "Value just below Long.MAX_VALUE/1000 multiplied by 1000 still fits; result is Long.MAX_VALUE after truncation."), Arguments.of(justAbove, Long.MAX_VALUE, "Value slightly above Long.MAX_VALUE/1000 causes overflow; double‑to‑long cast caps at Long.MAX_VALUE."), // Using Double.MAX_VALUE / 1000 directly – overflow guaranteed
        Arguments.of(Double.MAX_VALUE / 1000.0, Long.MAX_VALUE, "Using Double.MAX_VALUE/1000 directly; multiplication exceeds Long.MAX_VALUE, cast yields Long.MAX_VALUE."));
    }

    private static Stream<Arguments> negativeOverflowProvider() {
        // more negative than Long.MIN_VALUE/1000
        double justBelow = -9_223_372_036_854_775.0;
        // less negative, stays in range
        double justAbove = -9_223_372_036_854_774.0;
        return Stream.of(Arguments.of(justBelow, Long.MIN_VALUE, "Value just below Long.MIN_VALUE/1000 (more negative) overflows; cast yields Long.MIN_VALUE."), Arguments.of(justAbove, Long.MIN_VALUE + 500, "Value slightly above Long.MIN_VALUE/1000 (less negative) stays within range; product = Long.MIN_VALUE + 500 after truncation."), // Using -Double.MAX_VALUE / 1000 – overflow guaranteed
        Arguments.of(-Double.MAX_VALUE / 1000.0, Long.MIN_VALUE, "Using -Double.MAX_VALUE/1000; multiplication underflows, cast caps at Long.MIN_VALUE."));
    }

    private static Stream<Arguments> verySmallMagnitudeProvider() {
        return Stream.of(Arguments.of(Double.MIN_VALUE, 0L, "Double.MIN_VALUE (smallest positive subnormal) multiplied by 1000 is still < 1, cast truncates to 0."), Arguments.of(-Double.MIN_VALUE, 0L, "Negative Double.MIN_VALUE yields -0 after multiplication; cast truncates to 0."), Arguments.of(Double.MIN_NORMAL, 0L, "Double.MIN_NORMAL multiplied by 1000 is still < 1, resulting in 0 ms."), Arguments.of(-Double.MIN_NORMAL, 0L, "Negative Double.MIN_NORMAL also truncates to 0 ms."), Arguments.of(-0.0, 0L, "Negative zero is treated as zero; result is 0 ms."));
    }

    private static Stream<Arguments> extremeDoubleProvider() {
        return Stream.of(Arguments.of(Double.MAX_VALUE, Long.MAX_VALUE, "Double.MAX_VALUE multiplied by 1000 overflows; cast yields Long.MAX_VALUE."), Arguments.of(-Double.MAX_VALUE, Long.MIN_VALUE, "Negative Double.MAX_VALUE overflows on the negative side; cast yields Long.MIN_VALUE."));
    }

    private static Stream<Arguments> truncationEdgeProvider() {
        return Stream.of(Arguments.of(2.999999999, 2_999L, "Value just below 3 seconds; multiplication yields 2999.999999, truncates to 2999 ms."), Arguments.of(-2.999999999, -2_999L, "Negative counterpart; truncates toward zero, giving -2999 ms."));
    }

    /**
     * Verify that an integer number of seconds is converted to the correct
     * millisecond value.
     */
    @Test
    void buildBySeconds_integerValue() {
        Duration d = Duration.buildBySeconds(5);
        assertEquals(5_000L, d.getMilliseconds(), "5 seconds should be 5,000 milliseconds");
    }

    /**
     * Verify that a fractional number of seconds is truncated (via the cast to
     * long) as defined in the implementation.
     */
    @Test
    void buildBySeconds_fractionalValue_truncates() {
        Duration d = Duration.buildBySeconds(3.7);
        // 3.7 * 1000 = 3700.0 -> cast to long yields 3700
        assertEquals(3_700L, d.getMilliseconds(), "3.7 seconds should be truncated to 3,700 milliseconds");
    }

    /**
     * Verify that a value smaller than one second is also truncated correctly.
     */
    @Test
    void buildBySeconds_subSecondValue() {
        Duration d = Duration.buildBySeconds(0.123);
        // 0.123 * 1000 = 123.0 -> cast to long yields 123
        assertEquals(123L, d.getMilliseconds(), "0.123 seconds should be 123 milliseconds");
    }

    /**
     * Verify that zero seconds yields a Duration with zero milliseconds.
     */
    @Test
    void buildBySeconds_zeroValue() {
        Duration d = Duration.buildBySeconds(0);
        assertEquals(0L, d.getMilliseconds(), "Zero seconds must result in zero milliseconds");
    }

    /**
     * Verify that a large number of seconds is handled without overflow for
     * typical use‑cases.
     */
    @Test
    void buildBySeconds_largeValue() {
        // 2 million seconds
        double seconds = 2_000_000;
        Duration d = Duration.buildBySeconds(seconds);
        long expected = (long) (seconds * Duration.SECONDS_COEFFICIENT);
        assertEquals(expected, d.getMilliseconds(), "Large second value should be correctly multiplied");
    }

    /**
     * Verify that a negative number of seconds is accepted and correctly
     * converted (the class does not forbid negatives).
     */
    @Test
    void buildBySeconds_negativeValue() {
        Duration d = Duration.buildBySeconds(-4.5);
        // -4.5 * 1000 = -4500.0 -> cast to long yields -4500
        assertEquals(-4_500L, d.getMilliseconds(), "Negative seconds should produce negative milliseconds");
    }

    /**
     * Normal and typical values – includes zero, positive/negative fractions,
     * and a large value that still fits into a {@code long}.
     */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("normalTypicalProvider")
    void buildBySeconds_normalTypical(double value, long expectedMillis, String description) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expectedMillis, d.getMilliseconds(), () -> "Failed: " + description);
    }

    /**
     * Special floating‑point values – NaN, positive infinity and negative infinity.
     */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("specialFloatingPointProvider")
    void buildBySeconds_specialFloatingPoint(double value, long expectedMillis, String description) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expectedMillis, d.getMilliseconds(), () -> "Failed: " + description);
    }

    /**
     * Boundary tests around {@code long} overflow on the positive side.
     */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("positiveOverflowProvider")
    void buildBySeconds_positiveOverflow(double value, long expectedMillis, String description) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expectedMillis, d.getMilliseconds(), () -> "Failed: " + description);
    }

    /**
     * Boundary tests around {@code long} overflow on the negative side.
     */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("negativeOverflowProvider")
    void buildBySeconds_negativeOverflow(double value, long expectedMillis, String description) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expectedMillis, d.getMilliseconds(), () -> "Failed: " + description);
    }

    /**
     * Very small magnitude values – sub‑normal and normal doubles that are
     * smaller than one millisecond after scaling.
     */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("verySmallMagnitudeProvider")
    void buildBySeconds_verySmallMagnitude(double value, long expectedMillis, String description) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expectedMillis, d.getMilliseconds(), () -> "Failed: " + description);
    }

    /**
     * Extreme double values that are within the range of {@code double} but
     * overflow the {@code long} after scaling.
     */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("extremeDoubleProvider")
    void buildBySeconds_extremeDouble(double value, long expectedMillis, String description) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expectedMillis, d.getMilliseconds(), () -> "Failed: " + description);
    }

    /**
     * Rounding / truncation edge cases where the product is just below an
     * integer boundary.
     */
    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("truncationEdgeProvider")
    void buildBySeconds_truncationEdge(double value, long expectedMillis, String description) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expectedMillis, d.getMilliseconds(), () -> "Failed: " + description);
    }
}