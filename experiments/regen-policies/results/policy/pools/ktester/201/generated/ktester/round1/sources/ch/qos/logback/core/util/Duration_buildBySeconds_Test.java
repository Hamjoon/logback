package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Duration_buildBySeconds_Test {

    /**
     * Supplies the test data.  The values mirror the JSON document; special
     * string literals are translated to the appropriate {@code double}
     * constants.
     *
     * @return a stream of {@link Arguments}
     */
    private static Stream<Arguments> provideBuildBySecondsCases() {
        return Stream.of(// ---- basic and edge cases -------------------------------------------------
        Arguments.of(0.0, 0L, "Zero seconds should produce 0 ms"), Arguments.of(1.0, 1_000L, "One whole second → 1000 ms"), Arguments.of(2.5, 2_500L, "2.5 seconds → 2500 ms (fractional part truncated)"), Arguments.of(-3.0, -3_000L, "Negative seconds → -3000 ms"), Arguments.of(123_456.789, 123_456_789L, "Large double value, correct scaling"), Arguments.of(0.0009, 0L, "Value < 0.001 sec truncates to 0 ms"), Arguments.of(0.0011, 1L, "Value just above 0.001 sec yields 1 ms"), Arguments.of(1_000_000_000.0, 1_000_000_000_000L, "Very large value still within long range"), Arguments.of(9_223_372_036_854.775, Long.MAX_VALUE, "Overflow → capped at Long.MAX_VALUE"), Arguments.of(Double.NaN, 0L, "NaN casts to 0 when converted to long"), Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE, "Positive infinity → Long.MAX_VALUE"), Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE, "Negative infinity → Long.MIN_VALUE"), // ---- truncation and rounding edge cases -----------------------------------
        Arguments.of(0.001, 1L, "Exact 0.001 sec → 1 ms"), Arguments.of(-0.001, -1L, "Exact -0.001 sec → -1 ms"), Arguments.of(0.5, 500L, "Half a second → 500 ms"), Arguments.of(-0.5, -500L, "Negative half a second → -500 ms"), Arguments.of(0.999_999_999, 999L, "Just below 1 sec → 999 ms"), Arguments.of(-0.999_999_999, -999L, "Just above -1 sec → -999 ms"), // ---- extreme double values and special cases -------------------------------
        Arguments.of(Double.MAX_VALUE, Long.MAX_VALUE, "Double.MAX_VALUE → capped at Long.MAX_VALUE"), Arguments.of(-Double.MAX_VALUE, Long.MIN_VALUE, "-Double.MAX_VALUE → capped at Long.MIN_VALUE"), Arguments.of(Double.MIN_VALUE, 0L, "Double.MIN_VALUE (tiny positive) → 0 ms"), Arguments.of(-0.0, 0L, "Negative zero behaves like zero"));
    }

    @Test
    @DisplayName("Whole‑second values are converted to exact milliseconds")
    void testWholeSeconds() {
        // 5 seconds → 5 000 ms
        Duration d = Duration.buildBySeconds(5);
        assertEquals(5_000L, d.getMilliseconds(), "5 seconds should be converted to 5,000 milliseconds");
        // 0 seconds → 0 ms
        Duration zero = Duration.buildBySeconds(0);
        assertEquals(0L, zero.getMilliseconds(), "0 seconds should be converted to 0 milliseconds");
    }

    @Test
    @DisplayName("Fractional seconds are correctly truncated to whole milliseconds")
    void testFractionalSeconds() {
        // 0.5 seconds → 500 ms
        Duration half = Duration.buildBySeconds(0.5);
        assertEquals(500L, half.getMilliseconds(), "0.5 seconds should be converted to 500 milliseconds");
        // 1.234 seconds → 1 234 ms (fractional part after multiplication is dropped)
        Duration mixed = Duration.buildBySeconds(1.234);
        assertEquals(1_234L, mixed.getMilliseconds(), "1.234 seconds should be converted to 1,234 milliseconds");
    }

    @Test
    @DisplayName("Values that would produce a fractional millisecond are truncated")
    void testTruncationBehaviour() {
        // 1.999 seconds → 1 999 ms (the .999 part after multiplication is discarded)
        Duration almostTwo = Duration.buildBySeconds(1.999);
        assertEquals(1_999L, almostTwo.getMilliseconds(), "1.999 seconds should be truncated to 1,999 milliseconds");
        // 2.0001 seconds → 2 000 ms (the .1 ms is dropped)
        Duration justOverTwo = Duration.buildBySeconds(2.0001);
        assertEquals(2_000L, justOverTwo.getMilliseconds(), "2.0001 seconds should be truncated to 2,000 milliseconds");
    }

    @Test
    @DisplayName("Large values are handled without overflow for the tested range")
    void testLargeValues() {
        // 1_000_000 seconds → 1_000_000_000 ms
        Duration large = Duration.buildBySeconds(1_000_000);
        assertEquals(1_000_000_000L, large.getMilliseconds(), "1,000,000 seconds should be converted to 1,000,000,000 milliseconds");
    }

    @Test
    @DisplayName("Negative values are allowed and correctly converted")
    void testNegativeValues() {
        // -3 seconds → -3 000 ms
        Duration negative = Duration.buildBySeconds(-3);
        assertEquals(-3_000L, negative.getMilliseconds(), "Negative seconds should be converted to negative milliseconds");
    }

    /**
     * Executes a series of assertions derived from the JSON test matrix.
     *
     * @param input          the double value passed to {@code buildBySeconds}
     * @param expectedMillis the expected result of {@code getMilliseconds()}
     * @param description    a short textual description (used only for readability)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideBuildBySecondsCases")
    void testBuildBySeconds(double input, long expectedMillis, String description) {
        // Act – create the Duration instance
        Duration d = Duration.buildBySeconds(input);
        // Assert – the internal millisecond representation matches expectation
        assertEquals(expectedMillis, d.getMilliseconds(), () -> String.format("Input %s seconds should yield %d ms (%s)", input, expectedMillis, description));
    }
}
