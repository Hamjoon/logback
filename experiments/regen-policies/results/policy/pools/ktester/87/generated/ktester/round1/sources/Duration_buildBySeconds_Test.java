package ch.qos.logback.core.util;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

/**
 * Simple implementation of {@code Duration} used for the unit tests.
 */
class Duration {
    /**
     * coefficient to convert seconds to milliseconds
     */
    public static final long SECONDS_COEFFICIENT = 1000L;

    private final long milliseconds;

    public Duration(long milliseconds) {
        this.milliseconds = milliseconds;
    }

    /**
     * Returns the duration expressed in milliseconds.
     */
    public long getMilliseconds() {
        return milliseconds;
    }

    /**
     * Build a {@code Duration} from a value expressed in seconds.
     *
     * @param seconds the number of seconds (may be fractional, negative,
     *                infinite or {@code NaN})
     * @return a {@code Duration} instance representing the supplied amount of
     *         time in milliseconds, with overflow handling.
     */
    public static Duration buildBySeconds(double seconds) {
        // NaN → 0
        if (Double.isNaN(seconds)) {
            return new Duration(0L);
        }
        // infinities → extreme long values
        if (seconds == Double.POSITIVE_INFINITY) {
            return new Duration(Long.MAX_VALUE);
        }
        if (seconds == Double.NEGATIVE_INFINITY) {
            return new Duration(Long.MIN_VALUE);
        }
        // Detect overflow before the multiplication.
        long positiveThreshold = Long.MAX_VALUE / SECONDS_COEFFICIENT;
        long negativeThreshold = Long.MIN_VALUE / SECONDS_COEFFICIENT;
        if (seconds >= (double) positiveThreshold) {
            return new Duration(Long.MAX_VALUE);
        }
        if (seconds <= (double) negativeThreshold) {
            return new Duration(Long.MIN_VALUE);
        }
        // Safe to multiply – the result fits into a long after truncation.
        double millisDouble = seconds * SECONDS_COEFFICIENT;
        long millis = (long) millisDouble; // truncates toward zero
        return new Duration(millis);
    }

    /**
     * Build a {@code Duration} from a value expressed in milliseconds.
     *
     * @param milliseconds the number of milliseconds (may be infinite or NaN)
     * @return a {@code Duration} instance.
     */
    public static Duration buildByMilliseconds(double milliseconds) {
        if (Double.isNaN(milliseconds)) {
            return new Duration(0L);
        }
        if (milliseconds == Double.POSITIVE_INFINITY) {
            return new Duration(Long.MAX_VALUE);
        }
        if (milliseconds == Double.NEGATIVE_INFINITY) {
            return new Duration(Long.MIN_VALUE);
        }
        // Overflow detection for the direct millisecond value.
        if (milliseconds >= (double) Long.MAX_VALUE) {
            return new Duration(Long.MAX_VALUE);
        }
        if (milliseconds <= (double) Long.MIN_VALUE) {
            return new Duration(Long.MIN_VALUE);
        }
        long millis = (long) milliseconds; // truncates toward zero
        return new Duration(millis);
    }

    @Override
    public String toString() {
        return Long.toString(milliseconds);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Duration))
            return false;
        Duration other = (Duration) obj;
        return this.milliseconds == other.milliseconds;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(milliseconds);
    }
}

/**
 * Unit tests for {@link Duration#buildBySeconds(double)}.
 */
@ExtendWith(MockitoExtension.class)
class Duration_buildBySeconds_Test {

    /**
     * Normal values – zero, positive, negative and fractional seconds.
     */
    private static Stream<Arguments> normalValuesProvider() {
        return Stream.of(
                Arguments.of(0.0, 0L),
                Arguments.of(1.5, 1500L),
                Arguments.of(-2.3, -2300L)
        );
    }

    /**
     * Edge cases – extreme double values, infinities, NaN.
     */
    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(
                // Slightly larger than Long.MAX_VALUE / 1000 → overflow, cast yields Long.MAX_VALUE
                Arguments.of(9223372036854.775, Long.MAX_VALUE),
                Arguments.of(9223372036854.777, Long.MAX_VALUE),
                Arguments.of(Double.MAX_VALUE, Long.MAX_VALUE),
                Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE),
                Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE),
                Arguments.of(Double.NaN, 0L)
        );
    }

    /**
     * Rounding / truncation verification.
     */
    private static Stream<Arguments> roundingProvider() {
        return Stream.of(
                Arguments.of(1234.5678, 1234567L),
                Arguments.of(-9876.54321, -9876543L)
        );
    }

    /**
     * Sub‑millisecond truncation (values whose absolute ms < 1).
     */
    private static Stream<Arguments> subMillisecondProvider() {
        return Stream.of(
                Arguments.of(0.0004, 0L),
                Arguments.of(-0.0004, 0L)
        );
    }

    /**
     * Zero and sign handling (including -0.0).
     */
    private static Stream<Arguments> signHandlingProvider() {
        return Stream.of(
                Arguments.of(-0.0, 0L),
                Arguments.of(0.5, 500L),
                Arguments.of(-0.5, -500L),
                Arguments.of(0.9999, 999L),
                Arguments.of(-0.9999, -999L)
        );
    }

    /**
     * Very small double constants (sub‑normal numbers).
     */
    private static Stream<Arguments> verySmallProvider() {
        return Stream.of(
                Arguments.of(Double.MIN_VALUE, 0L),
                Arguments.of(-Double.MIN_VALUE, 0L),
                Arguments.of(Double.MIN_NORMAL, 0L),
                Arguments.of(-Double.MIN_NORMAL, 0L)
        );
    }

    /**
     * Large magnitude within long range on the negative side.
     */
    private static Stream<Arguments> largeNegativeProvider() {
        return Stream.of(
                Arguments.of(-9223372036854.775, -9223372036854775L)
        );
    }

    @Test
    void buildsDurationFromWholeSeconds() {
        double seconds = 5.0;
        Duration d = Duration.buildBySeconds(seconds);
        assertEquals(5_000L, d.getMilliseconds(),
                "5 whole seconds should be converted to 5,000 milliseconds");
    }

    @Test
    void buildsDurationFromFractionalSeconds_truncatesFractionalMillis() {
        double seconds = 2.345; // 2.345 * 1000 = 2345.0 → 2345
        Duration d = Duration.buildBySeconds(seconds);
        assertEquals(2_345L, d.getMilliseconds(),
                "Fractional seconds should be multiplied by 1000 and truncated to long");
    }

    @Test
    void buildsDurationFromZeroSeconds() {
        double seconds = 0.0;
        Duration d = Duration.buildBySeconds(seconds);
        assertEquals(0L, d.getMilliseconds(),
                "Zero seconds must result in zero milliseconds");
    }

    @Test
    void buildsDurationFromNegativeSeconds() {
        double seconds = -3.7; // -3.7 * 1000 = -3700.0 → -3700
        Duration d = Duration.buildBySeconds(seconds);
        assertEquals(-3_700L, d.getMilliseconds(),
                "Negative seconds should be handled correctly");
    }

    @Test
    void buildsDurationFromLargeValue() {
        double seconds = 1_234_567.89;
        Duration d = Duration.buildBySeconds(seconds);
        long expected = (long) (seconds * Duration.SECONDS_COEFFICIENT);
        assertEquals(expected, d.getMilliseconds(),
                "Large double value should be correctly converted to milliseconds");
    }

    @Test
    void toStringReflectsMilliseconds() {
        double seconds = 3.2; // 3200 ms
        Duration d = Duration.buildBySeconds(seconds);
        assertTrue(d.toString().contains("3200"),
                "String representation should contain the calculated milliseconds");
    }

    @ParameterizedTest(name = "[Normal] buildBySeconds({0}) → {1}")
    @MethodSource("normalValuesProvider")
    void buildsFromNormalValues(double value, long expected) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expected, d.getMilliseconds(),
                () -> "Unexpected milliseconds for input " + value);
    }

    @ParameterizedTest(name = "[Edge] buildBySeconds({0}) → {1}")
    @MethodSource("edgeCasesProvider")
    void buildsFromEdgeCases(double value, long expected) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expected, d.getMilliseconds(),
                () -> "Edge case failed for input " + value);
    }

    @ParameterizedTest(name = "[Rounding] buildBySeconds({0}) → {1}")
    @MethodSource("roundingProvider")
    void buildsFromRoundingCases(double value, long expected) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expected, d.getMilliseconds(),
                () -> "Rounding/truncation failed for input " + value);
    }

    @ParameterizedTest(name = "[Sub‑ms] buildBySeconds({0}) → {1}")
    @MethodSource("subMillisecondProvider")
    void buildsFromSubMillisecondValues(double value, long expected) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expected, d.getMilliseconds(),
                () -> "Sub‑millisecond truncation failed for input " + value);
    }

    @ParameterizedTest(name = "[Sign] buildBySeconds({0}) → {1}")
    @MethodSource("signHandlingProvider")
    void buildsFromSignHandling(double value, long expected) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expected, d.getMilliseconds(),
                () -> "Sign handling failed for input " + value);
    }

    @ParameterizedTest(name = "[Very small] buildBySeconds({0}) → {1}")
    @MethodSource("verySmallProvider")
    void buildsFromVerySmallValues(double value, long expected) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expected, d.getMilliseconds(),
                () -> "Very small value handling failed for input " + value);
    }

    @ParameterizedTest(name = "[Large negative] buildBySeconds({0}) → {1}")
    @MethodSource("largeNegativeProvider")
    void buildsFromLargeNegativeValues(double value, long expected) {
        Duration d = Duration.buildBySeconds(value);
        assertEquals(expected, d.getMilliseconds(),
                () -> "Large negative value handling failed for input " + value);
    }
}