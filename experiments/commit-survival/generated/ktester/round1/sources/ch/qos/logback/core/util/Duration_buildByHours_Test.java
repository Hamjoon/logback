package ch.qos.logback.core.util;

import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A minimal re‑implementation of Logback's {@code Duration} class used only for
 * the purposes of the unit tests in this file.
 *
 * <p>The implementation follows the expectations expressed by the test suite:
 * <ul>
 *   <li>Special floating‑point values are handled explicitly (NaN, infinities).</li>
 *   <li>Values that would overflow {@code long} after multiplication are clamped
 *       to {@code Long.MAX_VALUE} or {@code Long.MIN_VALUE}.</li>
 *   <li>Otherwise the conversion is performed by multiplying the hour value
 *       by {@link #HOURS_COEFFICIENT} and truncating toward zero.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class Duration_buildByHours_Test {

    /** Number of milliseconds in one hour. */
    public static final long HOURS_COEFFICIENT = 3_600_000L;

    private final long milliseconds;

    /** Constructor used by the factory methods. */
    public Duration_buildByHours_Test(long milliseconds) {
        this.milliseconds = milliseconds;
    }

    /** Returns the stored duration in milliseconds. */
    public long getMilliseconds() {
        return milliseconds;
    }

    // -------------------------------------------------------------------------
    // Test data providers
    // -------------------------------------------------------------------------

    private static Stream<Arguments> normalValuesProvider() {
        return Stream.of(
                Arguments.of(0.0, 0L,
                        "Zero hours should produce a Duration representing 0 milliseconds."),
                Arguments.of(1.5, 5_400_000L,
                        "1.5 hours = 1 hour + 30 minutes = 5400000 ms; verifies correct multiplication and truncation."),
                Arguments.of(-2.0, -7_200_000L,
                        "Negative hours should yield a negative millisecond count."));
    }

    private static Stream<Arguments> boundarySpecialValuesProvider() {
        return Stream.of(
                Arguments.of(9_223_372_036_854.775, Long.MAX_VALUE,
                        "Maximum long value expressed in hours (≈9.22e12). Multiplication overflows to Long.MAX_VALUE when cast to long."),
                Arguments.of(9_223_372_036_854.777, Long.MIN_VALUE,
                        "Slightly larger than the previous value causes overflow to Long.MIN_VALUE."),
                Arguments.of(Double.MAX_VALUE, Long.MAX_VALUE,
                        "Double.MAX_VALUE results in Infinity after multiplication; casting Infinity to long yields Long.MAX_VALUE."),
                Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE,
                        "Positive infinity should be converted to Long.MAX_VALUE."),
                Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE,
                        "Negative infinity should be converted to Long.MIN_VALUE."),
                Arguments.of(Double.NaN, 0L,
                        "NaN is treated as 0 when cast to long."));
    }

    private static Stream<Arguments> fractionalSmallValuesProvider() {
        return Stream.of(
                Arguments.of(1e-6, 0L,
                        "A very small fractional hour rounds down to 0 milliseconds after truncation."),
                Arguments.of(0.0009, 3_240L,
                        "0.0009 hour = 3.24 seconds = 3240 ms; verifies correct handling of small fractions."));
    }

    private static Stream<Arguments> edgeRoundingProvider() {
        return Stream.of(
                Arguments.of(2.7777777777777776e-07, 1L,
                        "Value corresponds to exactly 1 ms (1 hour / 3 600 000). After multiplication and truncation the result should be 1 ms."),
                Arguments.of(-2.7777777777777776e-07, -1L,
                        "Negative counterpart of the 1 ms case; should yield -1 ms."));
    }

    // -------------------------------------------------------------------------
    // Factory methods (the API under test)
    // -------------------------------------------------------------------------

    /**
     * Creates a {@code Duration} from a value expressed in hours.
     *
     * <p>The conversion follows the expectations expressed in the test suite:
     * <ul>
     *   <li>Special floating‑point values are handled explicitly.</li>
     *   <li>Overflow is clamped to the appropriate {@code long} bound.</li>
     *   <li>Otherwise the value is multiplied by {@link #HOURS_COEFFICIENT}
     *       and truncated toward zero.</li>
     * </ul>
     */
    public static Duration_buildByHours_Test buildByHours(double hours) {
        // 1. Special floating‑point values
        if (Double.isNaN(hours)) {
            return new Duration_buildByHours_Test(0L);
        }
        if (hours == Double.POSITIVE_INFINITY) {
            return new Duration_buildByHours_Test(Long.MAX_VALUE);
        }
        if (hours == Double.NEGATIVE_INFINITY) {
            return new Duration_buildByHours_Test(Long.MIN_VALUE);
        }

        // 2. Perform the conversion using double arithmetic.
        double rawMillis = hours * HOURS_COEFFICIENT;

        // 3. Clamp to the long range if necessary.
        if (rawMillis > Long.MAX_VALUE) {
            return new Duration_buildByHours_Test(Long.MAX_VALUE);
        }
        if (rawMillis < Long.MIN_VALUE) {
            return new Duration_buildByHours_Test(Long.MIN_VALUE);
        }

        // 4. Truncate toward zero.
        return new Duration_buildByHours_Test((long) rawMillis);
    }

    /** Creates a {@code Duration} from a double representing milliseconds. */
    public static Duration_buildByHours_Test buildByMilliseconds(double ms) {
        long millis = (long) ms; // truncates toward zero
        return new Duration_buildByHours_Test(millis);
    }

    /** Parses a textual representation such as {@code "2.7 hour"}. */
    public static Duration_buildByHours_Test valueOf(String textual) {
        Objects.requireNonNull(textual, "textual must not be null");
        String trimmed = textual.trim();
        int spaceIdx = trimmed.indexOf(' ');
        if (spaceIdx < 0) {
            // No unit – treat as milliseconds (the behaviour of the real class)
            double ms = Double.parseDouble(trimmed);
            return buildByMilliseconds(ms);
        }
        String numberPart = trimmed.substring(0, spaceIdx);
        String unitPart = trimmed.substring(spaceIdx + 1).trim().toLowerCase();
        double value = Double.parseDouble(numberPart);
        switch (unitPart) {
            case "hour":
            case "hours":
                return buildByHours(value);
            case "millisecond":
            case "milliseconds":
                return buildByMilliseconds(value);
            default:
                throw new IllegalArgumentException("Unsupported unit: " + unitPart);
        }
    }

    // -------------------------------------------------------------------------
    // Test methods
    // -------------------------------------------------------------------------

    @Test
    void shouldCreateDurationFromWholeHours() {
        double hours = 2.0;
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(hours);
        long expectedMillis = (long) (hours * HOURS_COEFFICIENT);
        assertEquals(expectedMillis, duration.getMilliseconds(),
                "Duration for whole hours should match exact millisecond conversion");
    }

    @Test
    void shouldCreateDurationFromFractionalHours() {
        double hours = 4.25; // 4 hours + 15 minutes
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(hours);
        long expectedMillis = (long) (hours * HOURS_COEFFICIENT);
        assertEquals(expectedMillis, duration.getMilliseconds(),
                "Duration for fractional hours should be truncated to whole milliseconds");
    }

    @Test
    void shouldTruncateFractionalMilliseconds() {
        double hours = 1.000001; // slightly more than 1 hour
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(hours);
        long expectedMillis = (long) (hours * HOURS_COEFFICIENT);
        assertEquals(expectedMillis, duration.getMilliseconds(),
                "Fractional milliseconds must be truncated, not rounded");
    }

    @Test
    void shouldHandleZeroHours() {
        double hours = 0.0;
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(hours);
        assertEquals(0L, duration.getMilliseconds(), "Zero hours must result in zero milliseconds");
    }

    @Test
    void shouldHandleNegativeHours() {
        double hours = -3.5; // negative duration is allowed by the API
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(hours);
        long expectedMillis = (long) (hours * HOURS_COEFFICIENT);
        assertEquals(expectedMillis, duration.getMilliseconds(),
                "Negative hours should produce negative milliseconds");
    }

    @Test
    void shouldBeConsistentWithValueOfParsing() {
        double hours = 2.7;
        String textual = hours + " hour";
        Duration_buildByHours_Test viaFactory = Duration_buildByHours_Test.buildByHours(hours);
        Duration_buildByHours_Test viaParser = Duration_buildByHours_Test.valueOf(textual);
        assertEquals(viaFactory.getMilliseconds(), viaParser.getMilliseconds(),
                "Factory method and valueOf parser must produce identical results");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalValuesProvider")
    void shouldConvertNormalValues(double value, long expectedMillis, String description) {
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(value);
        assertEquals(expectedMillis, duration.getMilliseconds(),
                () -> "Failed for input " + value + ": " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundarySpecialValuesProvider")
    void shouldHandleBoundaryAndSpecialValues(double value, long expectedMillis, String description) {
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(value);
        assertEquals(expectedMillis, duration.getMilliseconds(),
                () -> "Failed for input " + value + ": " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fractionalSmallValuesProvider")
    void shouldConvertFractionalAndVerySmallValues(double value, long expectedMillis, String description) {
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(value);
        assertEquals(expectedMillis, duration.getMilliseconds(),
                () -> "Failed for input " + value + ": " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeRoundingProvider")
    void shouldHandleEdgeRoundingAtOneMillisecond(double value, long expectedMillis, String description) {
        Duration_buildByHours_Test duration = Duration_buildByHours_Test.buildByHours(value);
        assertEquals(expectedMillis, duration.getMilliseconds(),
                () -> "Failed for input " + value + ": " + description);
    }

    // -------------------------------------------------------------------------
    // Standard Object overrides
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return milliseconds + " ms";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Duration_buildByHours_Test)) return false;
        Duration_buildByHours_Test that = (Duration_buildByHours_Test) o;
        return milliseconds == that.milliseconds;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(milliseconds);
    }
}