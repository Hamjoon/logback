package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Duration_toString_Test {

    /**
     * Supplies the “Duration.toString branch coverage” group.
     */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// Milliseconds branch
        Arguments.of(Duration.buildByMilliseconds(0), "0 milliseconds", "Millis is less than 1 second (0 ms) – should use the milliseconds branch."), Arguments.of(Duration.buildByMilliseconds(999), "999 milliseconds", "Millis just below the 1‑second threshold – still the milliseconds branch."), // Seconds branch
        Arguments.of(Duration.buildByMilliseconds(1000), "1 seconds", "Exactly 1 second (1000 ms) – should fall into the seconds branch."), Arguments.of(Duration.buildBySeconds(30), "30 seconds", "Typical seconds value (30 000 ms) – seconds branch."), Arguments.of(Duration.buildByMilliseconds(59999), "59 seconds", "One millisecond less than a full minute – still seconds branch (integer division)."), // Minutes branch
        Arguments.of(Duration.buildByMilliseconds(60000), "1 minutes", "Exactly 1 minute (60 000 ms) – should switch to the minutes branch."), Arguments.of(Duration.buildByMinutes(5), "5 minutes", "Typical minutes value (5 min) – minutes branch."), Arguments.of(Duration.buildByMilliseconds(3599999), "59 minutes", "One millisecond less than an hour – still minutes branch."), // Hours branch
        Arguments.of(Duration.buildByMilliseconds(3600000), "1 hours", "Exactly 1 hour (3 600 000 ms) – should fall into the hours branch."), Arguments.of(Duration.buildByHours(2), "2 hours", "Typical hours value (2 h) – hours branch."));
    }

    /**
     * Supplies the “Duration.toString additional coverage” group.
     */
    private static Stream<Arguments> additionalCoverageProvider() {
        return Stream.of(Arguments.of(Duration.buildByMilliseconds(1001), "1 seconds", "Just above the 1‑second threshold – should still be in the seconds branch (integer division truncates)."), Arguments.of(Duration.buildBySeconds(1.5), "1 seconds", "Fractional seconds are converted to milliseconds; toString truncates to whole seconds."), Arguments.of(Duration.buildByMilliseconds(10000), "10 seconds", "Typical multi‑second value well within the seconds branch."), Arguments.of(Duration.buildByMilliseconds(61000), "1 minutes", "Just over one minute (61 000 ms) – integer division yields 1 minute."), Arguments.of(Duration.buildByMinutes(0), "0 milliseconds", "Zero minutes should result in zero milliseconds and use the milliseconds branch."), Arguments.of(Duration.buildByHours(0), "0 milliseconds", "Zero hours maps to zero milliseconds, exercising the milliseconds branch."), Arguments.of(Duration.buildByHours(25), "25 hours", "Value larger than a day (25 h) – still handled by the hours branch."), Arguments.of(Duration.buildByDays(1), "24 hours", "One day is converted to 24 hours; toString should display \"24 hours\"."), Arguments.of(Duration.buildByDays(2.5), "60 hours", "2.5 days = 60 hours; verifies correct multiplication and hours formatting."), Arguments.of(Duration.buildByMilliseconds(-500), "-500 milliseconds", "Negative millisecond value – falls into the first branch and returns the raw value with unit."));
    }

    /**
     * Verify the string representation for values smaller than one second.
     */
    @Test
    void toStringWhenLessThanOneSecond() {
        // given
        // 500 milliseconds
        Duration d = new Duration(500L);
        // when
        String result = d.toString();
        // then
        assertEquals("500 milliseconds", result);
    }

    /**
     * Verify the string representation for values that are exactly one second
     * and for values between one second and one minute.
     */
    @Test
    void toStringWhenBetweenOneSecondAndOneMinute() {
        // exactly one second
        Duration oneSecond = new Duration(1_000L);
        assertEquals("1 seconds", oneSecond.toString());
        // 1.5 seconds -> integer division yields 1 second
        Duration oneAndHalfSecond = new Duration(1_500L);
        assertEquals("1 seconds", oneAndHalfSecond.toString());
        // 59 seconds
        Duration fiftyNineSeconds = new Duration(59_000L);
        assertEquals("59 seconds", fiftyNineSeconds.toString());
    }

    /**
     * Verify the string representation for values between one minute and one hour.
     */
    @Test
    void toStringWhenBetweenOneMinuteAndOneHour() {
        // exactly one minute
        Duration oneMinute = new Duration(60_000L);
        assertEquals("1 minutes", oneMinute.toString());
        // 2 minutes and 30 seconds (150,000 ms) -> 150,000 / 60,000 = 2 minutes
        Duration twoAndHalfMinutes = new Duration(150_000L);
        assertEquals("2 minutes", twoAndHalfMinutes.toString());
        // 59 minutes
        Duration fiftyNineMinutes = new Duration(59L * 60_000L);
        assertEquals("59 minutes", fiftyNineMinutes.toString());
    }

    /**
     * Verify the string representation for values of one hour or more.
     */
    @Test
    void toStringWhenOneHourOrMore() {
        // exactly one hour
        Duration oneHour = new Duration(3_600_000L);
        assertEquals("1 hours", oneHour.toString());
        // 2 hours and 45 minutes (9,900,000 ms) -> 9,900,000 / 3,600,000 = 2 hours
        Duration twoAndThreeQuarterHours = new Duration(9_900_000L);
        assertEquals("2 hours", twoAndThreeQuarterHours.toString());
        // 23 hours
        Duration twentyThreeHours = new Duration(23L * 3_600_000L);
        assertEquals("23 hours", twentyThreeHours.toString());
    }

    /**
     * Verify that values exactly on the boundary between seconds/minutes
     * and minutes/hours produce the expected unit.
     */
    @Test
    void toStringOnBoundaryValues() {
        // 999 ms -> still milliseconds
        Duration justBelowSecond = new Duration(999L);
        assertEquals("999 milliseconds", justBelowSecond.toString());
        // 1,000 ms -> seconds
        Duration exactlySecond = new Duration(1_000L);
        assertEquals("1 seconds", exactlySecond.toString());
        // 59,999 ms -> seconds
        Duration justBelowMinute = new Duration(59_999L);
        assertEquals("59 seconds", justBelowMinute.toString());
        // 60,000 ms -> minutes
        Duration exactlyMinute = new Duration(60_000L);
        assertEquals("1 minutes", exactlyMinute.toString());
        // 3,599,999 ms -> minutes
        Duration justBelowHour = new Duration(3_599_999L);
        assertEquals("59 minutes", justBelowHour.toString());
        // 3,600,000 ms -> hours
        Duration exactlyHour = new Duration(3_600_000L);
        assertEquals("1 hours", exactlyHour.toString());
    }

    /**
     * Branch‑coverage cases – each entry exercises one of the four
     * conditional branches in {@code Duration#toString()}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("branchCoverageProvider")
    void toString_branchCoverage(Duration duration, String expected, String description) {
        // when
        String actual = duration.toString();
        // then
        assertEquals(expected, actual, description);
    }

    /**
     * Additional coverage – fractional inputs, zero values, large values,
     * and negative durations.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalCoverageProvider")
    void toString_additionalCoverage(Duration duration, String expected, String description) {
        // when
        String actual = duration.toString();
        // then
        assertEquals(expected, actual, description);
    }
}