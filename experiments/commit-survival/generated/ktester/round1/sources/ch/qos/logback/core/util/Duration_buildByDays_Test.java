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

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ol>
     *   <li>the double value to pass to {@code buildByDays}</li>
     *   <li>the expected long result (milliseconds)</li>
     *   <li>a human‑readable description for the assertion</li>
     * </ol>
     *
     * @return a stream of arguments for the parameterised test
     */
    private static Stream<Arguments> provideBuildByDaysCases() {
        return Stream.of(// 0. Zero days
        Arguments.of(0.0, 0L, "Zero days should result in a Duration with 0 milliseconds."), // 1. Whole positive days
        Arguments.of(2.0, 172_800_000L, "Two whole days (2 * 86,400,000) should produce 172,800,000 milliseconds."), // 2. Fractional positive day (half a day)
        Arguments.of(0.5, 43_200_000L, "Half a day (0.5) should be converted to 43,200,000 milliseconds."), // 3. Negative whole days
        Arguments.of(-3.0, -259_200_000L, "Negative whole days should yield a negative millisecond count."), // 4. Negative fractional day
        Arguments.of(-1.25, -108_000_000L, "Negative fractional days (-1.25) should be converted to -108,000,000 milliseconds."), // 5. Very small fractional day – truncation after multiplication
        Arguments.of(1e-6, 86L, "Very small fractional day should be truncated after multiplication (86.4 → 86 ms)."), // 6. Value just below 2 days – tests truncation of fractional millisecond part
        Arguments.of(1.9999999, 172_799_996L, "Value just below 2 days tests truncation of the fractional millisecond part."), // 7. Extremely large positive double – overflow to Long.MAX_VALUE
        Arguments.of(1e20, Long.MAX_VALUE, "A very large positive double results in an overflow to Double.POSITIVE_INFINITY, which casts to Long.MAX_VALUE."), // 8. Positive infinity – maps to Long.MAX_VALUE
        Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE, "Positive infinity input should be converted to Long.MAX_VALUE milliseconds."), // 9. Negative infinity – maps to Long.MIN_VALUE
        Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE, "Negative infinity input should be converted to Long.MIN_VALUE milliseconds."), // 10. NaN – casting NaN to long yields 0
        Arguments.of(Double.NaN, 0L, "NaN input should be treated as 0 milliseconds (casting NaN to long yields 0)."));
    }

    /**
     * Verify that a whole‑number of days is converted correctly to milliseconds.
     */
    @Test
    void buildByDays_wholeNumber() {
        // given
        double days = 3.0;
        // 3 days
        long expectedMillis = (long) (Duration.DAYS_COEFFICIENT * days);
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals(expectedMillis, duration.getMilliseconds(), "3 days should be converted to the correct number of milliseconds");
    }

    /**
     * Verify that a fractional number of days is truncated correctly after the
     * multiplication (the cast to long happens after the multiplication).
     */
    @Test
    void buildByDays_fractional() {
        // given
        // half a day
        double days = 1.5;
        // 1.5 days
        long expectedMillis = (long) (Duration.DAYS_COEFFICIENT * days);
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals(expectedMillis, duration.getMilliseconds(), "1.5 days should be converted to the correct number of milliseconds");
    }

    /**
     * Verify that zero days yields a Duration with 0 ms.
     */
    @Test
    void buildByDays_zero() {
        // given
        double days = 0.0;
        long expectedMillis = 0L;
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals(expectedMillis, duration.getMilliseconds(), "Zero days must result in a Duration of 0 milliseconds");
    }

    /**
     * Verify that negative values are handled in the same way as the constructor
     * (i.e., they produce a negative millisecond count).
     */
    @Test
    void buildByDays_negative() {
        // given
        double days = -2.0;
        long expectedMillis = (long) (Duration.DAYS_COEFFICIENT * days);
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals(expectedMillis, duration.getMilliseconds(), "Negative days should produce a negative millisecond count");
    }

    /**
     * Verify that a very large double does not overflow the internal long
     * representation (the test simply ensures the method does not throw).
     */
    @Test
    void buildByDays_largeValue() {
        // given
        // 1,000,000 days
        double days = 1e6;
        long expectedMillis = (long) (Duration.DAYS_COEFFICIENT * days);
        // when
        Duration duration = Duration.buildByDays(days);
        // then
        assertEquals(expectedMillis, duration.getMilliseconds(), "Large day values should be converted correctly without throwing");
    }

    /**
     * Parameterised test that verifies the conversion from days to milliseconds
     * for a comprehensive set of inputs, including edge‑cases.
     *
     * @param value       the number of days supplied to {@code buildByDays}
     * @param expected    the expected millisecond representation
     * @param description a short description used as the assertion message
     */
    @ParameterizedTest(name = "{index} ⇒ value={0}, expected={1}")
    @MethodSource("provideBuildByDaysCases")
    void buildByDays_various(double value, long expected, String description) {
        // when
        Duration duration = Duration.buildByDays(value);
        // then
        assertEquals(expected, duration.getMilliseconds(), description);
    }
}
