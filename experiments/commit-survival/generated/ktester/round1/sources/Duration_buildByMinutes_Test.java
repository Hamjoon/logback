package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Duration_buildByMinutes_Test {

    private static Stream<Arguments> positiveMinutesProvider() {
        return Stream.of(// Zero minutes
        Arguments.of(0.0, 0L, "Zero minutes should produce a Duration of 0 ms."), // Whole minute
        Arguments.of(1.0, 60_000L, "One whole minute yields 60 000 ms."), // Fractional minute with exact millisecond result
        Arguments.of(2.5, 150_000L, "2.5 minutes → 2.5 × 60 000 = 150 000 ms (no fractional part after multiplication)."), // Non‑integer minutes – truncation expected
        Arguments.of(1.234567, 74_074L, "Non‑integer minutes are truncated after conversion: 1.234567 × 60 000 = 74 074.02 → 74 074 ms."));
    }

    private static Stream<Arguments> negativeMinutesProvider() {
        return Stream.of(// Whole negative minute
        Arguments.of(-1.0, -60_000L, "A whole negative minute should produce a negative millisecond count."), // Negative fractional minute
        Arguments.of(-2.5, -150_000L, "Negative fractional minutes are multiplied and truncated toward zero."), // Very small negative value – truncates to zero
        Arguments.of(-1e-05, 0L, "A very small negative minute results in a value whose absolute magnitude is < 1 ms; casting to long truncates to 0."));
    }

    @Test
    void shouldReturnZeroWhenInputIsZero() {
        Duration d = Duration.buildByMinutes(0.0);
        assertEquals(0L, d.getMilliseconds(), "Zero minutes must be converted to zero milliseconds");
    }

    @Test
    void shouldConvertWholeNumberOfMinutes() {
        // 5 minutes
        Duration d = Duration.buildByMinutes(5.0);
        // 5 * 60 * 1000
        long expected = 5L * Duration.MINUTES_COEFFICIENT;
        assertEquals(expected, d.getMilliseconds(), "5 minutes should be converted to 5 * 60 * 1000 ms");
    }

    @Test
    void shouldConvertFractionalMinutes() {
        // 2 minutes 45 seconds
        Duration d = Duration.buildByMinutes(2.75);
        long expected = (long) (2.75 * Duration.MINUTES_COEFFICIENT);
        assertEquals(expected, d.getMilliseconds(), "2.75 minutes should be converted to the appropriate millisecond value");
    }

    @Test
    void shouldTruncateFractionalMilliseconds() {
        // 1.333... minutes = 1 minute 20 seconds = 80_000 ms, but the cast to long
        // truncates any fractional part of the millisecond calculation.
        Duration d = Duration.buildByMinutes(1.3333333);
        long expected = (long) (1.3333333 * Duration.MINUTES_COEFFICIENT);
        assertEquals(expected, d.getMilliseconds(), "The method must truncate fractional milliseconds, not round them");
    }

    @Test
    void shouldHandleVeryLargeValuesWithoutOverflow() {
        // 1 million minutes
        double largeMinutes = 1_000_000.0;
        Duration d = Duration.buildByMinutes(largeMinutes);
        long expected = (long) (largeMinutes * Duration.MINUTES_COEFFICIENT);
        assertEquals(expected, d.getMilliseconds(), "Large minute values should be correctly converted to milliseconds");
    }

    @Test
    void shouldHandleNegativeMinutes() {
        Duration d = Duration.buildByMinutes(-3.5);
        long expected = (long) (-3.5 * Duration.MINUTES_COEFFICIENT);
        assertEquals(expected, d.getMilliseconds(), "Negative minute values should be converted to negative milliseconds");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests – positive / zero minutes (group: unnamed)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] buildByMinutes({0}) → {1} ms")
    @MethodSource("positiveMinutesProvider")
    void shouldConvertPositiveAndZeroMinutes(double input, long expected, String description) {
        // Act
        Duration duration = Duration.buildByMinutes(input);
        long actual = duration.getMilliseconds();
        // Assert
        assertEquals(expected, actual, () -> "Failed conversion: " + description);
    }

    /* -------------------------------------------------------------
     *  Parameterised tests – negative minutes (group: negative values)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] buildByMinutes({0}) → {1} ms")
    @MethodSource("negativeMinutesProvider")
    void shouldConvertNegativeMinutes(double input, long expected, String description) {
        // Act
        Duration duration = Duration.buildByMinutes(input);
        long actual = duration.getMilliseconds();
        // Assert
        assertEquals(expected, actual, () -> "Failed conversion: " + description);
    }
}
