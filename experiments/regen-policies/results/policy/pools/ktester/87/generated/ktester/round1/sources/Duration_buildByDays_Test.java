package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Duration_buildByDays_Test {

    // 86_400_000
    private static final long DAY_COEFFICIENT = 24L * 60L * 60L * 1000L;

    private static Stream<Arguments> typicalPositiveValues() {
        return Stream.of(// 1.0 day
        Arguments.of(1.0, DAY_COEFFICIENT), // 2.5 days → 2.5 * 86_400_000 = 216_000_000
        Arguments.of(2.5, (long) (2.5 * DAY_COEFFICIENT)), // 0.75 day → 64_800_000
        Arguments.of(0.75, (long) (0.75 * DAY_COEFFICIENT)));
    }

    private static Stream<Arguments> zeroAndNegativeValues() {
        return Stream.of(Arguments.of(0.0, 0L), Arguments.of(-1.0, -DAY_COEFFICIENT), // -2.3 * 86_400_000 = -198_720_000
        Arguments.of(-2.3, (long) (-2.3 * DAY_COEFFICIENT)));
    }

    private static Stream<Arguments> largeValuesOverflow() {
        return Stream.of(// Very large positive value – casting yields Long.MAX_VALUE
        Arguments.of(10_000_000_000.0, Long.MAX_VALUE), // Very large negative value – casting yields Long.MIN_VALUE
        Arguments.of(-10_000_000_000.0, Long.MIN_VALUE));
    }

    private static Stream<Arguments> specialFloatingPointValues() {
        return Stream.of(// NaN → casting to long yields 0
        Arguments.of(Double.NaN, "NaN", 0L), // Positive infinity → Long.MAX_VALUE
        Arguments.of(Double.POSITIVE_INFINITY, "Infinity", Long.MAX_VALUE), // Negative infinity → Long.MIN_VALUE
        Arguments.of(Double.NEGATIVE_INFINITY, "-Infinity", Long.MIN_VALUE));
    }

    private static Stream<Arguments> boundaryTruncationCases() {
        return Stream.of(// Just below 1 day: 0.999999999 * 86_400_000 = 86_399_999.136 → truncates to 86_399_999
        Arguments.of(0.999999999, 86_399_999L), // Just above 1 day: 1.000000001 * 86_400_000 = 86_400_086.4 → truncates to 86_400_086
        Arguments.of(1.000000001, 86_400_086L));
    }

    private static Stream<Arguments> subnormalAndMinimalValues() {
        return Stream.of(// Very small positive fraction → 0 ms
        Arguments.of(1e-12, "1e-12", 0L), // Very small negative fraction → 0 ms (truncates toward zero)
        Arguments.of(-1e-12, "-1e-12", 0L), // Double.MIN_VALUE (≈4.9e‑324) → 0 ms
        Arguments.of(Double.MIN_VALUE, "Double.MIN_VALUE", 0L), // -Double.MIN_VALUE → 0 ms
        Arguments.of(-Double.MIN_VALUE, "-Double.MIN_VALUE", 0L));
    }

    private static Stream<Arguments> extremeDoubleValues() {
        // Double.MAX_VALUE * DAY_COEFFICIENT overflows to +Infinity → Long.MAX_VALUE
        return Stream.of(Arguments.of(Long.MAX_VALUE));
    }

    private static Stream<Arguments> nearOverflowThreshold() {
        // Long.MAX_VALUE / DAY_COEFFICIENT ≈ 106751991.0 (just below overflow)
        // fits in long
        long justBelow = 106751991L * DAY_COEFFICIENT;
        // Positive value just above the threshold → Long.MAX_VALUE
        // Negative value just below the negative threshold → Long.MIN_VALUE
        return Stream.of(// 106751991.0 days → product fits
        Arguments.of(106751991.0, justBelow), // -106751991.0 days → negative product fits
        Arguments.of(-106751991.0, -justBelow), // Slightly above positive overflow → Long.MAX_VALUE
        Arguments.of(106751991.2, Long.MAX_VALUE), // Slightly below negative overflow → Long.MIN_VALUE
        Arguments.of(-106751991.2, Long.MIN_VALUE));
    }

    @Test
    void buildByDays_wholeNumber_returnsExactMilliseconds() {
        // given
        double days = 3.0;
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals(3L * DAY_COEFFICIENT, duration.getMilliseconds(), "3 days should be converted to the correct number of milliseconds");
    }

    @Test
    void buildByDays_fractionalNumber_returnsExactMilliseconds() {
        // given
        // half a day
        double days = 2.5;
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals((long) (2.5 * DAY_COEFFICIENT), duration.getMilliseconds(), "2.5 days should be converted to the correct number of milliseconds");
    }

    @Test
    void buildByDays_nonTerminatingFraction_isTruncated() {
        // given
        // 1 + 1/3 day – the product is not an integer
        double days = 1.333;
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        // explicit truncation
        long expected = (long) (DAY_COEFFICIENT * days);
        assertEquals(expected, duration.getMilliseconds(), "The result should be truncated to the floor of the exact millisecond value");
    }

    @Test
    void buildByDays_zero_returnsZeroMilliseconds() {
        // given
        double days = 0.0;
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals(0L, duration.getMilliseconds(), "Zero days must yield zero milliseconds");
    }

    @Test
    void buildByDays_negativeValue_returnsNegativeMilliseconds() {
        // given
        double days = -1.0;
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals(-DAY_COEFFICIENT, duration.getMilliseconds(), "Negative days should produce a negative millisecond value");
    }

    @ParameterizedTest(name = "[{index}] days={0} → expectedMs={1}")
    @MethodSource("typicalPositiveValues")
    void buildByDays_typicalPositiveValues(double days, long expectedMs) {
        Duration duration = Duration.buildByDays(days);
        assertEquals(expectedMs, duration.getMilliseconds(), () -> "Failed for input days = " + days);
    }

    @ParameterizedTest(name = "[{index}] days={0} → expectedMs={1}")
    @MethodSource("zeroAndNegativeValues")
    void buildByDays_zeroAndNegativeValues(double days, long expectedMs) {
        Duration duration = Duration.buildByDays(days);
        assertEquals(expectedMs, duration.getMilliseconds(), () -> "Failed for input days = " + days);
    }

    @ParameterizedTest(name = "[{index}] days={0} → expectedMs={1}")
    @MethodSource("largeValuesOverflow")
    void buildByDays_largeValuesOverflow(double days, long expectedMs) {
        Duration duration = Duration.buildByDays(days);
        assertEquals(expectedMs, duration.getMilliseconds(), () -> "Failed for input days = " + days);
    }

    @ParameterizedTest(name = "[{index}] days={0} ({1}) → expectedMs={2}")
    @MethodSource("specialFloatingPointValues")
    void buildByDays_specialFloatingPointValues(double days, String label, long expectedMs) {
        Duration duration = Duration.buildByDays(days);
        assertEquals(expectedMs, duration.getMilliseconds(), () -> "Failed for input days = " + label);
    }

    @ParameterizedTest(name = "[{index}] days={0} → expectedMs={1}")
    @MethodSource("boundaryTruncationCases")
    void buildByDays_boundaryTruncation(double days, long expectedMs) {
        Duration duration = Duration.buildByDays(days);
        assertEquals(expectedMs, duration.getMilliseconds(), () -> "Failed for input days = " + days);
    }

    @ParameterizedTest(name = "[{index}] days={0} ({1}) → expectedMs={2}")
    @MethodSource("subnormalAndMinimalValues")
    void buildByDays_subnormalAndMinimal(double days, String label, long expectedMs) {
        Duration duration = Duration.buildByDays(days);
        assertEquals(expectedMs, duration.getMilliseconds(), () -> "Failed for input days = " + label);
    }

    @ParameterizedTest(name = "[{index}] days=Double.MAX_VALUE → expectedMs={0}")
    @MethodSource("extremeDoubleValues")
    void buildByDays_extremeDoubleValues(long expectedMs) {
        Duration duration = Duration.buildByDays(Double.MAX_VALUE);
        assertEquals(expectedMs, duration.getMilliseconds(), "Failed for input days = Double.MAX_VALUE");
    }

    @ParameterizedTest(name = "[{index}] days={0} → expectedMs={1}")
    @MethodSource("nearOverflowThreshold")
    void buildByDays_nearOverflowThreshold(double days, long expectedMs) {
        Duration duration = Duration.buildByDays(days);
        assertEquals(expectedMs, duration.getMilliseconds(), () -> "Failed for input days = " + days);
    }
}
