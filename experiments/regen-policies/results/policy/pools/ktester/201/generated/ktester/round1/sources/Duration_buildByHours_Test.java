package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Duration_buildByHours_Test {

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Zero
        Arguments.of("Zero hours should result in 0 milliseconds.", 0.0, 0L), // Whole numbers
        Arguments.of("One hour must be converted to 3,600,000 milliseconds.", 1.0, Duration.HOURS_COEFFICIENT * 1L), Arguments.of("Two hours must be converted to 7,200,000 milliseconds.", 2.0, Duration.HOURS_COEFFICIENT * 2L), // Fractional hour
        Arguments.of("1.5 hours should become 5,400,000 milliseconds (fractional part retained).", 1.5, (long) (Duration.HOURS_COEFFICIENT * 1.5)), // Negative whole number
        Arguments.of("Negative hours must produce a negative millisecond value.", -3.0, (long) (Duration.HOURS_COEFFICIENT * -3.0)), // Negative fractional hour
        Arguments.of("Negative fractional hours should be correctly truncated to -2,700,000 milliseconds.", -0.75, (long) (Duration.HOURS_COEFFICIENT * -0.75)));
    }

    private static Stream<Arguments> boundaryCasesProvider() {
        return Stream.of(// Very small hour value – less than 1 ms after conversion
        Arguments.of("A very small hour value that converts to less than 1 ms must truncate to 0 milliseconds.", 0.0000001, 0L), // Largest hour value that does not overflow long
        Arguments.of("Largest whole‑hour value that does not overflow long (≈ Long.MAX_VALUE / HOURS_COEFFICIENT).", 2562048342.459, Long.MAX_VALUE));
    }

    private static Stream<Arguments> specialFloatingValuesProvider() {
        return Stream.of(// NaN – casting to long yields 0
        Arguments.of("NaN is cast to long as 0, therefore the resulting duration must contain 0 milliseconds.", Double.NaN, 0L), // Positive infinity – capped to Long.MAX_VALUE
        Arguments.of("Positive infinity is capped to Long.MAX_VALUE when cast to long.", Double.POSITIVE_INFINITY, Long.MAX_VALUE), // Negative infinity – capped to Long.MIN_VALUE
        Arguments.of("Negative infinity is capped to Long.MIN_VALUE when cast to long.", Double.NEGATIVE_INFINITY, Long.MIN_VALUE));
    }

    @Test
    void buildByHours_withWholeNumber() {
        double hours = 5.0;
        Duration d = Duration.buildByHours(hours);
        long expected = (long) (Duration.HOURS_COEFFICIENT * hours);
        assertEquals(expected, d.getMilliseconds(), "Duration for whole number of hours should be correctly converted to milliseconds");
    }

    @Test
    void buildByHours_withFractionalValue() {
        // 2 hours + 45 minutes
        double hours = 2.75;
        Duration d = Duration.buildByHours(hours);
        long expected = (long) (Duration.HOURS_COEFFICIENT * hours);
        assertEquals(expected, d.getMilliseconds(), "Duration for fractional hours should be correctly converted to milliseconds");
    }

    @Test
    void buildByHours_withZero() {
        double hours = 0.0;
        Duration d = Duration.buildByHours(hours);
        assertEquals(0L, d.getMilliseconds(), "Zero hours must result in zero milliseconds");
    }

    @Test
    void buildByHours_withLargeValue() {
        double hours = 12345.6;
        Duration d = Duration.buildByHours(hours);
        long expected = (long) (Duration.HOURS_COEFFICIENT * hours);
        assertEquals(expected, d.getMilliseconds(), "Large hour values should be correctly converted to milliseconds");
    }

    @Test
    void buildByHours_withNegativeValue() {
        double hours = -3.5;
        Duration d = Duration.buildByHours(hours);
        long expected = (long) (Duration.HOURS_COEFFICIENT * hours);
        assertEquals(expected, d.getMilliseconds(), "Negative hour values should be correctly converted to milliseconds");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void buildByHours_NormalCases(String description, double input, long expected) {
        Duration d = Duration.buildByHours(input);
        assertEquals(expected, d.getMilliseconds(), () -> "Incorrect conversion for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryCasesProvider")
    void buildByHours_BoundaryCases(String description, double input, long expected) {
        Duration d = Duration.buildByHours(input);
        assertEquals(expected, d.getMilliseconds(), () -> "Boundary case failed for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialFloatingValuesProvider")
    void buildByHours_SpecialFloatingValues(String description, double input, long expected) {
        Duration d = Duration.buildByHours(input);
        assertEquals(expected, d.getMilliseconds(), () -> "Special floating value handling failed for input: " + input);
    }
}