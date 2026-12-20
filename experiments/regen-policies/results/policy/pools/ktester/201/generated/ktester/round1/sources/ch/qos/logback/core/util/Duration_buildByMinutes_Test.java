package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Duration_buildByMinutes_Test {

    /**
     * Supplies the test data extracted from the JSON specification.
     * Each {@link Arguments} instance contains:
     *   – the double value to pass to {@link Duration#buildByMinutes(double)}
     *   – the expected millisecond result after the internal cast to {@code long}
     */
    static Stream<Arguments> provideBuildByMinutesCases() {
        return Stream.of(// Zero
        Arguments.of(0.0, 0L), // Whole minute
        Arguments.of(1.0, 60_000L), // Fractional minute (simple)
        Arguments.of(1.5, 90_000L), // Negative whole minute
        Arguments.of(-2.0, -120_000L), // Very large value that would overflow a long – should be capped at Long.MAX_VALUE
        Arguments.of(1_000_000_000_000_000.0, Long.MAX_VALUE), // Positive infinity → Long.MAX_VALUE
        Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE), // Negative infinity → Long.MIN_VALUE
        Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE), // NaN → 0 (casting a NaN to long yields 0)
        Arguments.of(Double.NaN, 0L), // Value just below 2 minutes – demonstrates truncation
        Arguments.of(1.999_999_999_999_999_9, 119_999L), // Small positive fraction
        Arguments.of(0.001, 60L), // Small negative fraction
        Arguments.of(-0.001, -60L), // Double.MIN_VALUE (≈4.9e‑324) → 0 after multiplication
        Arguments.of(Double.MIN_VALUE, 0L), // -Double.MIN_VALUE → 0 after multiplication
        Arguments.of(-Double.MIN_VALUE, 0L), // Just below one minute
        Arguments.of(0.999_999_999_999_999_9, 59_999L), // Just above -1 minute
        Arguments.of(-0.999_999_999_999_999_9, -59_999L), // Half a minute
        Arguments.of(0.5, 30_000L), // Negative half a minute
        Arguments.of(-0.5, -30_000L), // Value that should round‑trip to Long.MAX_VALUE
        Arguments.of(((double) Long.MAX_VALUE) / 60_000L, Long.MAX_VALUE), // Value that should round‑trip to Long.MIN_VALUE
        Arguments.of(((double) Long.MIN_VALUE) / 60_000L, Long.MIN_VALUE), // Double.MAX_VALUE – overflow, capped at Long.MAX_VALUE
        Arguments.of(Double.MAX_VALUE, Long.MAX_VALUE));
    }

    @Test
    void buildsDurationFromWholeMinutes() {
        // 5 minutes → 5 * 60 000 = 300 000 ms
        Duration d = Duration.buildByMinutes(5.0);
        assertEquals(5L * 60_000L, d.getMilliseconds(), "Whole minutes should be converted to exact milliseconds");
    }

    @Test
    void buildsDurationFromFractionalMinutes() {
        // 2.75 minutes = 2.75 * 60 000 = 165 000 ms (cast to long truncates any fraction)
        Duration d = Duration.buildByMinutes(2.75);
        assertEquals((long) (2.75 * 60_000L), d.getMilliseconds(), "Fractional minutes should be correctly multiplied and truncated");
    }

    @Test
    void buildsDurationFromZeroMinutes() {
        Duration d = Duration.buildByMinutes(0.0);
        assertEquals(0L, d.getMilliseconds(), "Zero minutes must result in zero milliseconds");
    }

    @Test
    void buildsDurationFromNegativeMinutes() {
        // -3 minutes → -180 000 ms
        Duration d = Duration.buildByMinutes(-3.0);
        assertEquals(-3L * 60_000L, d.getMilliseconds(), "Negative minutes should produce negative milliseconds");
    }

    @Test
    void buildsDurationFromVeryLargeValue() {
        // Use a value that is still within the range of a signed 64‑bit long.
        // 1 000 000 minutes
        double largeMinutes = 1_000_000.0;
        long expected = (long) (largeMinutes * 60_000L);
        Duration d = Duration.buildByMinutes(largeMinutes);
        assertEquals(expected, d.getMilliseconds(), "Large minute values should be correctly converted without overflow");
    }

    @Test
    void buildsDurationFromVerySmallFraction() {
        // 0.0001 minute = 6 ms (since 0.0001 * 60_000 = 6.0)
        Duration d = Duration.buildByMinutes(0.0001);
        assertEquals(6L, d.getMilliseconds(), "Very small fractional minutes should be rounded down via cast to long");
    }

    @ParameterizedTest(name = "buildByMinutes({0}) → {1} ms")
    @MethodSource("provideBuildByMinutesCases")
    void testBuildByMinutesParameterized(double value, long expectedMillis) {
        Duration d = Duration.buildByMinutes(value);
        assertEquals(expectedMillis, d.getMilliseconds(), () -> String.format("buildByMinutes(%s) should yield %d ms", value, expectedMillis));
    }
}
