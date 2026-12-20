package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class Duration_buildByMilliseconds_Test {

    /**
     * Parameter source that enumerates all edge‑case inputs together with the
     * expected millisecond value after the cast performed inside
     * {@code Duration.buildByMilliseconds(double)}.
     */
    static Stream<Arguments> provideEdgeCaseValues() {
        return Stream.of(// Positive whole number – normal path
        Arguments.of(12345.0, 12345L, "Positive whole number"), // Positive fractional double – truncation toward zero
        Arguments.of(12345.987, 12345L, "Positive fractional double"), // Zero
        Arguments.of(0.0, 0L, "Zero value"), // Negative whole number – sign preserved
        Arguments.of(-9876.0, -9876L, "Negative whole number"), // Negative fractional double – truncation toward zero
        Arguments.of(-9876.543, -9876L, "Negative fractional double"), // Very large positive double – overflow clamps to Long.MAX_VALUE
        Arguments.of(9.223372036854776e+18, Long.MAX_VALUE, "Very large positive double (overflow)"), // Very large negative double – underflow clamps to Long.MIN_VALUE
        Arguments.of(-9.223372036854776e+18, Long.MIN_VALUE, "Very large negative double (underflow)"), // NaN – per JLS conversion yields 0L
        Arguments.of(Double.NaN, 0L, "NaN input"), // Positive infinity – conversion yields Long.MAX_VALUE
        Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE, "Positive infinity"), // Negative infinity – conversion yields Long.MIN_VALUE
        Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE, "Negative infinity"));
    }

    @Test
    @DisplayName("buildByMilliseconds should keep whole part of a positive double")
    void shouldTruncatePositiveFractionalValue() {
        Duration d = Duration.buildByMilliseconds(10.7);
        assertEquals(10L, d.getMilliseconds(), "The fractional part must be discarded (truncation toward zero)");
    }

    @Test
    @DisplayName("buildByMilliseconds should keep whole part of a negative double")
    void shouldTruncateNegativeFractionalValue() {
        Duration d = Duration.buildByMilliseconds(-5.9);
        assertEquals(-5L, d.getMilliseconds(), "Negative values are also truncated toward zero");
    }

    @Test
    @DisplayName("buildByMilliseconds should handle integer values correctly")
    void shouldHandleIntegerValue() {
        Duration d = Duration.buildByMilliseconds(123L);
        assertEquals(123L, d.getMilliseconds(), "Integer values must be stored unchanged");
    }

    @Test
    @DisplayName("buildByMilliseconds should handle zero")
    void shouldHandleZero() {
        Duration d = Duration.buildByMilliseconds(0);
        assertEquals(0L, d.getMilliseconds(), "Zero must be represented as zero milliseconds");
    }

    @Test
    @DisplayName("buildByMilliseconds should handle very large values within long range")
    void shouldHandleLargeValue() {
        // still safely castable
        double large = Long.MAX_VALUE - 10L;
        Duration d = Duration.buildByMilliseconds(large);
        assertEquals((long) large, d.getMilliseconds(), "Large values that fit into a long must be preserved after casting");
    }

    @Test
    @DisplayName("buildByMilliseconds should produce a distinct Duration instance")
    void shouldReturnNewInstance() {
        Duration d1 = Duration.buildByMilliseconds(42);
        Duration d2 = Duration.buildByMilliseconds(42);
        assertNotSame(d1, d2, "Each call should create a new Duration object");
        assertEquals(d1.getMilliseconds(), d2.getMilliseconds(), "Both instances must represent the same millisecond value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideEdgeCaseValues")
    @DisplayName("buildByMilliseconds – edge‑case and overflow coverage")
    void edgeCaseCoverage(double input, long expectedMillis, String description) {
        // Act
        Duration result = Duration.buildByMilliseconds(input);
        // Assert
        assertEquals(expectedMillis, result.getMilliseconds(), () -> String.format("Input %s (%s) should result in %d ms", input, description, expectedMillis));
    }
}
