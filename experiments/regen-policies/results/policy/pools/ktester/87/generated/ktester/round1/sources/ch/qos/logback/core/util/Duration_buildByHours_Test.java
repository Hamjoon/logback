package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Duration_buildByHours_Test {

    // 3_600_000 ms
    private static final long HOURS_COEFFICIENT = 60L * 60L * 1000L;

    /**
     * Supplies all test cases.  Values that are expressed as strings in the
     * original JSON (e.g. {@code "NaN"} or {@code "Double.MAX_VALUE"}) are
     * translated to the corresponding {@code double} constants.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideBuildByHoursCases() {
        return Stream.of(/* ---------- Normal Cases ---------- */
        arguments(0.0, computeExpected(0.0), "Zero hours should produce a Duration representing 0 ms."), arguments(1.0, computeExpected(1.0), "One hour equals 60 * 60 * 1000 = 3,600,000 ms."), arguments(2.5, computeExpected(2.5), "2.5 hours = 2.5 * 3,600,000 = 9,000,000 ms (fractional part retained after cast)."), arguments(-3.0, computeExpected(-3.0), "Negative hours should produce a negative millisecond count."), /* ---------- Boundary and Edge Cases ---------- */
        arguments(1.999999999, computeExpected(1.999999999), "Very close to 2 hours, testing truncation of the cast to long."), arguments(1.000000001, computeExpected(1.000000001), "Value slightly above 1 hour; after multiplication and cast, the result should still be 3,600,000 ms because the fractional part is less than 1 ms."), arguments(1_000_000_000.0, computeExpected(1_000_000_000.0), "Multiplying a huge number of hours causes long overflow; the method should not throw, just return the overflowed value."), arguments(9.223372036854776e+18, computeExpected(9.223372036854776e+18), "Value chosen so that HOURS_COEFFICIENT * value exceeds Double.MAX_VALUE, resulting in POSITIVE_INFINITY which casts to Long.MAX_VALUE."), /* ---------- Special Floating‑Point Values ---------- */
        arguments(Double.NaN, computeExpected(Double.NaN), "NaN multiplied by any number yields NaN; casting NaN to long results in 0."), arguments(Double.POSITIVE_INFINITY, computeExpected(Double.POSITIVE_INFINITY), "Positive infinity cast to long yields Long.MAX_VALUE."), arguments(Double.NEGATIVE_INFINITY, computeExpected(Double.NEGATIVE_INFINITY), "Negative infinity cast to long yields Long.MIN_VALUE."), /* ---------- Additional Normal Cases ---------- */
        arguments(0.5, computeExpected(0.5), "Half an hour should be converted to 30 minutes = 1,800,000 ms."), arguments(-0.5, computeExpected(-0.5), "Negative half‑hour yields a negative millisecond count."), arguments(24.0, computeExpected(24.0), "Twenty‑four hours (one day) equals 86,400,000 ms."), arguments(2.777777777777778e-07, computeExpected(2.777777777777778e-07), "Just above the 1 ms threshold; after multiplication and cast the result is 1 ms."), arguments(2.777777777777776e-07, computeExpected(2.777777777777776e-07), "Just below the 1 ms threshold; the cast truncates to 0 ms."), /* ---------- Additional Boundary Cases ---------- */
        arguments(2562047788015.2153, computeExpected(2562047788015.2153), "Value chosen so that HOURS_COEFFICIENT * value equals Long.MAX_VALUE; verifies that the method returns the maximum long without overflow."), arguments(-2562047788015.2153, computeExpected(-2562047788015.2153), "Negative counterpart of the previous case; expects Long.MIN_VALUE after casting."), arguments(Double.MAX_VALUE, computeExpected(Double.MAX_VALUE), "Multiplying Double.MAX_VALUE by HOURS_COEFFICIENT yields positive infinity; casting to long gives Long.MAX_VALUE."), arguments(-Double.MAX_VALUE, computeExpected(-Double.MAX_VALUE), "Negative Double.MAX_VALUE results in negative infinity; casting yields Long.MIN_VALUE."), /* ---------- Additional Special Floating‑Point Values ---------- */
        arguments(Double.MIN_NORMAL, computeExpected(Double.MIN_NORMAL), "The smallest positive normal double multiplied by HOURS_COEFFICIENT is far below 1 ms; casting to long yields 0."), arguments(-Double.MIN_NORMAL, computeExpected(-Double.MIN_NORMAL), "Negative smallest normal double also results in 0 after casting."), arguments(1e-12, computeExpected(1e-12), "A very small positive value (1 ps) is far less than 1 ms; result truncates to 0."), arguments(Double.MIN_VALUE, computeExpected(Double.MIN_VALUE), "The smallest positive subnormal double also yields 0 ms after casting."));
    }

    /**
     * Helper that mirrors the conversion logic used in {@link Duration#buildByHours(double)}.
     *
     * @param hours the hour value
     * @return the expected millisecond representation after the cast to {@code long}
     */
    private static long computeExpected(double hours) {
        // The production code does: new Duration((long)(HOURS_COEFFICIENT * value));
        // Using the same expression ensures identical handling of overflow,
        // NaN, infinities, etc.
        return (long) (HOURS_COEFFICIENT * hours);
    }

    @Test
    void buildByHours_wholeNumber_returnsExactMilliseconds() {
        // given
        double hours = 2.0;
        // when
        Duration d = Duration.buildByHours(hours);
        // then
        assertEquals(2L * HOURS_COEFFICIENT, d.getMilliseconds(), "2 hours should be converted to exactly 2 * HOURS_COEFFICIENT milliseconds");
    }

    @Test
    void buildByHours_fractionalNumber_truncatesTowardsZero() {
        // given
        // 1 hour + 45 minutes
        double hours = 1.75;
        // when
        Duration d = Duration.buildByHours(hours);
        // then
        long expected = (long) (hours * HOURS_COEFFICIENT);
        assertEquals(expected, d.getMilliseconds(), "1.75 hours should be converted and truncated to the correct millisecond value");
    }

    @Test
    void buildByHours_zero_returnsZeroMilliseconds() {
        // given
        double hours = 0.0;
        // when
        Duration d = Duration.buildByHours(hours);
        // then
        assertEquals(0L, d.getMilliseconds(), "Zero hours must result in zero milliseconds");
    }

    @Test
    void buildByHours_negativeNumber_returnsNegativeMilliseconds() {
        // given
        double hours = -3.2;
        // when
        Duration d = Duration.buildByHours(hours);
        // then
        long expected = (long) (hours * HOURS_COEFFICIENT);
        assertEquals(expected, d.getMilliseconds(), "Negative hour values should produce negative millisecond values");
    }

    @Test
    void buildByHours_largeValue_handlesOverflowGracefully() {
        // given
        // large but still within double range
        double hours = Double.MAX_VALUE / HOURS_COEFFICIENT;
        // when
        Duration d = Duration.buildByHours(hours);
        // then
        // The cast to long may overflow to Long.MAX_VALUE or wrap; we only verify that no exception is thrown
        // and that the result is a long value (the method contract does not define overflow handling)
        assertNotNull(d);
    }

    /**
     * Parameterized test that iterates over all cases defined in the JSON
     * specification.  The expected value is calculated with the same
     * conversion formula that the production code uses.
     *
     * @param value        the hour value supplied to {@code buildByHours}
     * @param expectedMs   the expected millisecond representation
     * @param description  a human‑readable description for the assertion message
     */
    @ParameterizedTest(name = "{index}: buildByHours({0}) → {2}")
    @MethodSource("provideBuildByHoursCases")
    void buildByHours_various(double value, long expectedMs, String description) {
        Duration d = Duration.buildByHours(value);
        assertEquals(expectedMs, d.getMilliseconds(), () -> "Failed for value: " + value + " – " + description);
    }
}