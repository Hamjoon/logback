package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Duration_toString_Test {

    /**
     * Provides all test cases described in the JSON specification.
     * Each element is a {@link Arguments} tuple: {@code Duration instance, expected string}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> toStringCases() {
        return Stream.of(// Exact lower bound: 0 ms → milliseconds
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(0), "0 milliseconds"), // Just below 1 second threshold
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(999), "999 milliseconds"), // Exact 1 second threshold → seconds
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(1000), "1 seconds"), // Non‑exact second value, truncation
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(1500), "1 seconds"), // Just below 1 minute threshold
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(59000), "59 seconds"), // Exact 1 minute threshold → minutes
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(60000), "1 minutes"), // Just below 1 hour threshold
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(3_599_999), "59 minutes"), // Exact 1 hour threshold → hours
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(3_600_000), "1 hours"), // Large value well beyond hour threshold – still hours
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(86_400_000), "24 hours"), // Negative value – falls into the milliseconds branch
        org.junit.jupiter.params.provider.Arguments.of(Duration.buildByMilliseconds(-500), "-500 milliseconds"));
    }

    @Test
    void whenMillisLessThanOneSecond_thenShowsMilliseconds() {
        // 0 ms
        Duration d0 = new Duration(0);
        assertEquals("0 milliseconds", d0.toString());
        // 999 ms (just below a second)
        Duration d999 = new Duration(999);
        assertEquals("999 milliseconds", d999.toString());
    }

    @Test
    void whenMillisBetweenOneSecondAndOneMinute_thenShowsSeconds() {
        // Exactly 1 second
        Duration d1s = new Duration(1_000);
        assertEquals("1 seconds", d1s.toString());
        // 59 seconds (just below a minute)
        Duration d59s = new Duration(59_000);
        assertEquals("59 seconds", d59s.toString());
        // 30.5 seconds (fraction truncated by integer division)
        Duration d30_5s = new Duration(30_500);
        assertEquals("30 seconds", d30_5s.toString());
    }

    @Test
    void whenMillisBetweenOneMinuteAndOneHour_thenShowsMinutes() {
        // Exactly 1 minute
        Duration d1m = new Duration(60_000);
        assertEquals("1 minutes", d1m.toString());
        // 59 minutes (just below an hour)
        Duration d59m = new Duration(59 * 60_000);
        assertEquals("59 minutes", d59m.toString());
        // 15 minutes and 30 seconds – seconds are dropped by integer division
        Duration d15_5m = new Duration(15 * 60_000 + 30_000);
        assertEquals("15 minutes", d15_5m.toString());
    }

    @Test
    void whenMillisOneHourOrMore_thenShowsHours() {
        // Exactly 1 hour
        Duration d1h = new Duration(60 * 60_000);
        assertEquals("1 hours", d1h.toString());
        // 23 hours (just below a day)
        Duration d23h = new Duration(23 * 60 * 60_000);
        assertEquals("23 hours", d23h.toString());
        // 5 hours and 45 minutes – minutes are dropped by integer division
        Duration d5h45m = new Duration(5 * 60 * 60_000 + 45 * 60_000);
        assertEquals("5 hours", d5h45m.toString());
    }

    @Test
    void boundaryValuesProduceExpectedStrings() {
        // Exactly on the second/minute/hour boundaries
        Duration dBoundarySec = new Duration(Duration.SECONDS_COEFFICIENT);
        assertEquals("1 seconds", dBoundarySec.toString());
        Duration dBoundaryMin = new Duration(Duration.MINUTES_COEFFICIENT);
        assertEquals("1 minutes", dBoundaryMin.toString());
        Duration dBoundaryHour = new Duration(Duration.HOURS_COEFFICIENT);
        assertEquals("1 hours", dBoundaryHour.toString());
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("toStringCases")
    void toString_branchCoverage(Duration duration, String expected) {
        // The Duration instances are created via the public static builders,
        // ensuring we are testing the same code path as production usage.
        assertEquals(expected, duration.toString(), () -> "Unexpected toString() for duration built from " + duration.getMilliseconds() + " ms");
    }

    @Test
    void whenDurationIsNull_thenThrowNullPointerException() {
        Duration nullDuration = null;
        assertThrows(NullPointerException.class, () -> {
            // Directly invoking the instance method on a null reference should
            // raise NPE – this mirrors the behaviour expected by callers.
            nullDuration.toString();
        });
    }
}
