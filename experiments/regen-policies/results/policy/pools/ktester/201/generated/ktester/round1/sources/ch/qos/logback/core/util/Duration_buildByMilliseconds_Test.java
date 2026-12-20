package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

// retained from the template; no mocks are used
@ExtendWith(MockitoExtension.class)
class Duration_buildByMilliseconds_Test {

    static Stream<Arguments> branchAndEdgeCases() {
        return Stream.of(// Exact integral value
        arguments("Exact integral value should be stored unchanged.", 12345.0, 12345L), // Fractional part truncated
        arguments("Fractional part is truncated toward zero when casting to long.", 12345.678, 12345L), // Negative fractional value truncated toward zero
        arguments("Negative fractional value is truncated toward zero.", -9876.543, -9876L), // Zero
        arguments("Zero should result in a Duration with 0 milliseconds.", 0.0, 0L), // NaN → 0
        arguments("NaN is converted to 0 when cast to long.", Double.NaN, 0L), // Positive infinity → Long.MAX_VALUE
        arguments("Positive infinity is capped at Long.MAX_VALUE.", Double.POSITIVE_INFINITY, Long.MAX_VALUE), // Negative infinity → Long.MIN_VALUE
        arguments("Negative infinity is capped at Long.MIN_VALUE.", Double.NEGATIVE_INFINITY, Long.MIN_VALUE), // Maximum long value (preserved)
        arguments("Maximum long value should be preserved.", 9.223372036854776e+18, Long.MAX_VALUE), // Value larger than Long.MAX_VALUE (capped)
        arguments("Value larger than Long.MAX_VALUE is truncated to Long.MAX_VALUE.", 9.223372036854776e+21, Long.MAX_VALUE), // Minimum long value (preserved)
        arguments("Minimum long value should be preserved.", -9.223372036854776e+18, Long.MIN_VALUE), // Value smaller than Long.MIN_VALUE (capped)
        arguments("Value smaller than Long.MIN_VALUE is truncated to Long.MIN_VALUE.", -9.223372036854776e+21, Long.MIN_VALUE));
    }

    static Stream<Arguments> additionalEdgeCases() {
        return Stream.of(// Positive double less than 1 truncates to 0
        arguments("A positive double less than 1 is truncated to 0.", 0.9999999999999999, 0L), // Negative double greater than -1 truncates toward zero -> 0
        arguments("A negative double greater than -1 is truncated toward zero, yielding 0.", -0.9999999999999999, 0L), // Negative zero treated as zero
        arguments("Negative zero should be treated the same as zero.", -0.0, 0L), // Double.MAX_VALUE exceeds Long.MAX_VALUE → capped
        arguments("Double.MAX_VALUE exceeds Long.MAX_VALUE and must be capped at Long.MAX_VALUE.", Double.MAX_VALUE, Long.MAX_VALUE), // Double.MIN_VALUE (smallest positive non‑zero) truncates to 0
        arguments("Double.MIN_VALUE (the smallest positive non‑zero double) truncates to 0.", Double.MIN_VALUE, 0L), // Negative Double.MIN_VALUE truncates to 0
        arguments("Negative Double.MIN_VALUE also truncates to 0.", -Double.MIN_VALUE, 0L), // Value just below Long.MAX_VALUE (should be stored unchanged)
        arguments("Value just below Long.MAX_VALUE should be stored unchanged.", 9.223372036854776e+18 - 1, 9223372036854775806L), // Value just above Long.MIN_VALUE (should be stored unchanged)
        arguments("Value just above Long.MIN_VALUE should be stored unchanged.", -9.223372036854776e+18 + 1, -9223372036854775807L));
    }

    @Test
    void buildsFromWholeNumber() {
        // given
        double input = 12345.0;
        // when
        Duration d = Duration.buildByMilliseconds(input);
        // then
        assertEquals(12345L, d.getMilliseconds(), "The duration should store the exact whole number of milliseconds");
    }

    @Test
    void truncatesFractionalPart() {
        // given
        // fractional part should be discarded
        double input = 9876.543;
        // when
        Duration d = Duration.buildByMilliseconds(input);
        // then
        assertEquals(9876L, d.getMilliseconds(), "The fractional part must be truncated when casting to long");
    }

    @Test
    void handlesZero() {
        // given
        double input = 0.0;
        // when
        Duration d = Duration.buildByMilliseconds(input);
        // then
        assertEquals(0L, d.getMilliseconds(), "Zero input must result in a duration of zero milliseconds");
    }

    @Test
    void handlesNegativeValues() {
        // given
        // negative numbers are allowed; fraction is truncated
        double input = -42.9;
        // when
        Duration d = Duration.buildByMilliseconds(input);
        // then
        assertEquals(-42L, d.getMilliseconds(), "Negative input should be truncated toward zero (i.e., cast to long)");
    }

    @Test
    void buildsFromVeryLargeValue() {
        // given
        // value larger than Long.MAX_VALUE will overflow when cast
        double input = Long.MAX_VALUE + 0.99;
        // when
        Duration d = Duration.buildByMilliseconds(input);
        // then
        // The cast to long follows Java's narrowing conversion rules: it wraps around.
        // We assert the exact result of the cast to make the test deterministic.
        long expected = (long) input;
        assertEquals(expected, d.getMilliseconds(), "Casting a double larger than Long.MAX_VALUE should follow Java's narrowing conversion semantics");
    }

    /**
     * Verifies that {@link Duration#buildByMilliseconds(double)} correctly
     * converts a wide range of double values to the internal millisecond
     * representation.
     *
     * The expectations follow Java's narrowing conversion rules:
     * <ul>
     *   <li>fractional part is truncated toward zero</li>
     *   <li>NaN → 0</li>
     *   <li>±Infinity → {@code Long.MAX_VALUE}/{@code Long.MIN_VALUE}</li>
     *   <li>values outside the {@code long} range are capped</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("branchAndEdgeCases")
    void buildByMilliseconds_branchAndEdgeCases(String description, double input, long expected) {
        // when
        Duration d = Duration.buildByMilliseconds(input);
        // then
        assertEquals(expected, d.getMilliseconds(), () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalEdgeCases")
    void buildByMilliseconds_additionalEdgeCases(String description, double input, long expected) {
        // when
        Duration d = Duration.buildByMilliseconds(input);
        // then
        assertEquals(expected, d.getMilliseconds(), () -> "Failed for case: " + description);
    }
}