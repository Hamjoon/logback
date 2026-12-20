package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Duration_buildByMilliseconds_Test {

    private static Stream<Arguments> basicEdgeCases() {
        return Stream.of(// Zero
        arguments("Zero input should produce a Duration with 0 milliseconds.", 0.0, 0L), // Positive fractional – truncates toward zero
        arguments("Positive fractional value is truncated toward zero; expected 123 ms.", 123.456, 123L), // Negative fractional – truncates toward zero
        arguments("Negative fractional value is truncated toward zero; expected -50 ms.", -50.9, -50L), // Value larger than Long.MAX_VALUE – casting caps at Long.MAX_VALUE
        arguments("Value larger than Long.MAX_VALUE is capped at Long.MAX_VALUE.", 9.223372036854776e+18, Long.MAX_VALUE), // Very small positive double (<1) truncates to 0
        arguments("Very small positive double (smaller than 1) truncates to 0 ms.", 1e-300, 0L), // NaN
        arguments("NaN is converted to 0 when cast to long.", Double.NaN, 0L), // Positive infinity
        arguments("Positive infinity is capped at Long.MAX_VALUE.", Double.POSITIVE_INFINITY, Long.MAX_VALUE), // Negative infinity
        arguments("Negative infinity is capped at Long.MIN_VALUE.", Double.NEGATIVE_INFINITY, Long.MIN_VALUE));
    }

    private static Stream<Arguments> additionalBoundaryCases() {
        return Stream.of(// Exact positive integer
        arguments("Exact positive integer should be returned unchanged.", 1.0, 1L), // Exact negative integer
        arguments("Exact negative integer should be returned unchanged.", -1.0, -1L), // Negative zero (-0.0) – casting yields 0
        arguments("Negative zero (-0.0) is cast to long as 0.", -0.0, 0L), // Value equal to Long.MAX_VALUE – represented exactly
        arguments("Value equal to Long.MAX_VALUE should be represented exactly.", 9.223372036854776e+18, Long.MAX_VALUE), // Value equal to Long.MIN_VALUE – represented exactly
        arguments("Value equal to Long.MIN_VALUE should be represented exactly.", -9.223372036854776e+18, Long.MIN_VALUE), // Positive just below Long.MAX_VALUE with fractional part – truncates
        arguments("Positive value just below Long.MAX_VALUE with fractional part is truncated toward zero.", 9.223372036854776e+18 - 0.5, Long.MAX_VALUE - 1), // Negative just above Long.MIN_VALUE with fractional part – truncates
        arguments("Negative value just above Long.MIN_VALUE with fractional part is truncated toward zero.", -9.223372036854776e+18 + 0.5, Long.MIN_VALUE + 1), // Double.MAX_VALUE – caps at Long.MAX_VALUE
        arguments("Double.MAX_VALUE exceeds Long.MAX_VALUE; casting caps at Long.MAX_VALUE.", Double.MAX_VALUE, Long.MAX_VALUE), // -Double.MAX_VALUE – caps at Long.MIN_VALUE
        arguments("Negative Double.MAX_VALUE exceeds Long.MIN_VALUE; casting caps at Long.MIN_VALUE.", -Double.MAX_VALUE, Long.MIN_VALUE), // Positive just below 1 – truncates to 0
        arguments("Positive value just below 1 truncates to 0.", 0.9999999999999999, 0L), // Negative zero (duplicate, kept for completeness)
        arguments("Negative zero (-0.0) should be treated as 0 after casting.", -0.0, 0L));
    }

    @Test
    void buildsFromWholeNumber() {
        // given
        double input = 1234.0;
        // when
        Duration result = Duration.buildByMilliseconds(input);
        // then
        assertNotNull(result, "Resulting Duration should not be null");
        assertEquals(1234L, result.getMilliseconds(), "Whole number input must be stored unchanged");
    }

    @Test
    void buildsFromFractionalNumberTruncatesTowardsZero() {
        // given
        // fractional part should be discarded
        double input = 10.7;
        // when
        Duration result = Duration.buildByMilliseconds(input);
        // then
        assertEquals(10L, result.getMilliseconds(), "Fractional part must be truncated (casting to long)");
    }

    @Test
    void buildsFromNegativeFractionalNumberTruncatesTowardsZero() {
        // given
        // casting to long yields -5 (truncates toward zero)
        double input = -5.9;
        // when
        Duration result = Duration.buildByMilliseconds(input);
        // then
        assertEquals(-5L, result.getMilliseconds(), "Negative fractional input must be truncated toward zero");
    }

    @Test
    void buildsFromZero() {
        // given
        double input = 0.0;
        // when
        Duration result = Duration.buildByMilliseconds(input);
        // then
        assertEquals(0L, result.getMilliseconds(), "Zero input must result in zero milliseconds");
    }

    @Test
    void buildsFromLargeValue() {
        // given
        // close to Long.MAX_VALUE
        double input = 9_223_372_036_854_775_000.0;
        // when
        Duration result = Duration.buildByMilliseconds(input);
        // then
        long expected = (long) input;
        assertEquals(expected, result.getMilliseconds(), "Large values should be correctly cast to long");
    }

    @Test
    void buildsFromNaNAndInfinity() {
        // given
        double nanInput = Double.NaN;
        double posInfInput = Double.POSITIVE_INFINITY;
        double negInfInput = Double.NEGATIVE_INFINITY;
        // when
        Duration nanResult = Duration.buildByMilliseconds(nanInput);
        Duration posInfResult = Duration.buildByMilliseconds(posInfInput);
        Duration negInfResult = Duration.buildByMilliseconds(negInfInput);
        // then
        // Casting NaN to long yields 0, infinities yield Long.MAX_VALUE / Long.MIN_VALUE
        assertEquals(0L, nanResult.getMilliseconds(), "NaN should be converted to 0 milliseconds");
        assertEquals(Long.MAX_VALUE, posInfResult.getMilliseconds(), "Positive infinity should be converted to Long.MAX_VALUE");
        assertEquals(Long.MIN_VALUE, negInfResult.getMilliseconds(), "Negative infinity should be converted to Long.MIN_VALUE");
    }

    /**
     * Test cases covering basic and edge situations.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicEdgeCases")
    void basicAndEdgeCases(String description, double input, long expected) {
        Duration result = Duration.buildByMilliseconds(input);
        assertEquals(expected, result.getMilliseconds(), () -> "Failed for case: " + description);
    }

    /**
     * Test cases covering additional boundary and special situations.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalBoundaryCases")
    void additionalBoundaryAndSpecialCases(String description, double input, long expected) {
        Duration result = Duration.buildByMilliseconds(input);
        assertEquals(expected, result.getMilliseconds(), () -> "Failed for case: " + description);
    }
}
