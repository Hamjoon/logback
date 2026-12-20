package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Duration_buildByMinutes_Test {

    /**
     * Verify that a whole‑number of minutes is correctly converted to milliseconds.
     */
    @Test
    void buildByMinutes_wholeNumber() {
        // given
        double minutes = 5.0;
        // 5 * 60_000 = 300_000
        long expectedMillis = (long) (Duration.MINUTES_COEFFICIENT * minutes);
        // when
        Duration d = Duration.buildByMinutes(minutes);
        // then
        assertEquals(expectedMillis, d.getMilliseconds(), "Duration built from whole minutes should match expected milliseconds");
    }

    /**
     * Verify that a fractional number of minutes is correctly truncated to milliseconds.
     * The implementation casts the product to long, discarding any fractional millisecond.
     */
    @Test
    void buildByMinutes_fractional() {
        // given
        // 2 minutes 45 seconds
        double minutes = 2.75;
        // 2.75 * 60_000 = 165_000
        long expectedMillis = (long) (Duration.MINUTES_COEFFICIENT * minutes);
        // when
        Duration d = Duration.buildByMinutes(minutes);
        // then
        assertEquals(expectedMillis, d.getMilliseconds(), "Duration built from fractional minutes should be truncated to whole milliseconds");
    }

    /**
     * Verify that zero minutes yields a Duration with zero milliseconds.
     */
    @Test
    void buildByMinutes_zero() {
        // given
        double minutes = 0.0;
        long expectedMillis = 0L;
        // when
        Duration d = Duration.buildByMinutes(minutes);
        // then
        assertEquals(expectedMillis, d.getMilliseconds(), "Zero minutes should result in zero milliseconds");
    }

    /**
     * Verify that negative minutes are handled in the same way as positive ones
     * (i.e., the sign is preserved).
     */
    @Test
    void buildByMinutes_negative() {
        // given
        double minutes = -3.5;
        // -3.5 * 60_000 = -210_000
        long expectedMillis = (long) (Duration.MINUTES_COEFFICIENT * minutes);
        // when
        Duration d = Duration.buildByMinutes(minutes);
        // then
        assertEquals(expectedMillis, d.getMilliseconds(), "Negative minutes should produce a negative millisecond value");
    }

    /**
     * Verify that {@code buildByMinutes} correctly converts a variety of minute
     * values (whole, fractional, zero and negative) into the expected number of
     * milliseconds. The expected value is calculated using the same coefficient
     * as the implementation to keep the test independent of hard‑coded numbers.
     *
     * @param minutes        the input value in minutes
     * @param expectedMillis the expected duration in milliseconds
     */
    @ParameterizedTest(name = "[{index}] minutes={0} → expectedMillis={1}")
    @CsvSource({ // whole number of minutes
    "5.0, 300000", // fractional minutes (2.75 minutes = 2 minutes 45 seconds)
    "2.75, 165000", // zero minutes
    "0.0, 0", // negative minutes
    "-3.5, -210000" })
    void buildByMinutes_variousInputs(double minutes, long expectedMillis) {
        // when
        Duration duration = Duration.buildByMinutes(minutes);
        // then
        assertEquals(expectedMillis, duration.getMilliseconds(), () -> "Incorrect milliseconds for input minutes = " + minutes);
    }

    /**
     * The implementation multiplies the double value by {@code MINUTES_COEFFICIENT}
     * and then casts the result to {@code long}. When the product exceeds the range
     * of {@code long}, the cast yields {@code Long.MAX_VALUE} (or {@code Long.MIN_VALUE}
     * for a negative overflow). This test verifies that behaviour.
     */
    @Test
    void buildByMinutes_overflowPositive() {
        // given: a value that will overflow long when converted to milliseconds
        double minutes = ((double) Long.MAX_VALUE / Duration.MINUTES_COEFFICIENT) + 1.0;
        // when
        Duration duration = Duration.buildByMinutes(minutes);
        // then: the cast should saturate to Long.MAX_VALUE
        assertEquals(Long.MAX_VALUE, duration.getMilliseconds(), "Overflowing positive minutes should result in Long.MAX_VALUE");
    }

    /**
     * Symmetric test for negative overflow.
     */
    @Test
    void buildByMinutes_overflowNegative() {
        // given: a negative value whose absolute magnitude overflows long
        double minutes = -(((double) Long.MAX_VALUE / Duration.MINUTES_COEFFICIENT) + 1.0);
        // when
        Duration duration = Duration.buildByMinutes(minutes);
        // then: the cast should saturate to Long.MIN_VALUE
        assertEquals(Long.MIN_VALUE, duration.getMilliseconds(), "Overflowing negative minutes should result in Long.MIN_VALUE");
    }
}
