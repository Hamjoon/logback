package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are actually needed, but kept for template compatibility
@ExtendWith(MockitoExtension.class)
class Duration_toString_Test {

    static Stream<Arguments> branchCoverageCases() {
        return Stream.of(// lower‑limit milliseconds
        Arguments.of(0L, "0 milliseconds"), Arguments.of(999L, "999 milliseconds"), // negative value (still < 1000)
        Arguments.of(-500L, "-500 milliseconds"), // exact one‑second boundary
        Arguments.of(1_000L, "1 seconds"), // just below one minute
        Arguments.of(59_999L, "59 seconds"), // exact one‑minute boundary
        Arguments.of(60_000L, "1 minutes"), // just below one hour
        Arguments.of(3_599_999L, "59 minutes"), // exact one‑hour boundary
        Arguments.of(3_600_000L, "1 hours"), // 24 hours (multiple‑hour case)
        Arguments.of(86_400_000L, "24 hours"));
    }

    static Stream<Arguments> additionalCoverageCases() {
        return Stream.of(// negative exactly -1 second
        Arguments.of(-1_000L, "-1000 milliseconds"), // smallest positive millisecond
        Arguments.of(1L, "1 milliseconds"), // non‑divisible by 1000, truncates to 1 second
        Arguments.of(1_500L, "1 seconds"), // just over one minute, truncates minutes
        Arguments.of(61_000L, "1 minutes"), // just over one hour, truncates hours
        Arguments.of(3_600_001L, "1 hours"), // one hour + one minute + one second → still 1 hour
        Arguments.of(3_661_000L, "1 hours"), // just below a full day → 23 hours
        Arguments.of(86_399_999L, "23 hours"), // 25 hours (exceeds a day) → 25 hours
        Arguments.of(90_000_000L, "25 hours"), // maximum long value (no overflow, integer division)
        Arguments.of(Long.MAX_VALUE, "2562047787459 hours"));
    }

    @Test
    @DisplayName("toString() should report milliseconds when value is less than one second")
    void whenMillisLessThanSecond_thenShowsMilliseconds() {
        Duration d = new Duration(0);
        assertEquals("0 milliseconds", d.toString());
        d = new Duration(999);
        assertEquals("999 milliseconds", d.toString());
    }

    @Test
    @DisplayName("toString() should report seconds when value is between 1 second and 1 minute")
    void whenMillisBetweenSecondAndMinute_thenShowsSeconds() {
        // exactly one second
        Duration d = new Duration(1_000);
        assertEquals("1 seconds", d.toString());
        // a few seconds (integer division)
        d = new Duration(2_345);
        assertEquals("2 seconds", d.toString());
        // just before a minute
        d = new Duration(59_999);
        assertEquals("59 seconds", d.toString());
    }

    @Test
    @DisplayName("toString() should report minutes when value is between 1 minute and 1 hour")
    void whenMillisBetweenMinuteAndHour_thenShowsMinutes() {
        // exactly one minute
        Duration d = new Duration(60_000);
        assertEquals("1 minutes", d.toString());
        // multiple minutes
        d = new Duration(3 * Duration.MINUTES_COEFFICIENT + 15_000);
        assertEquals("3 minutes", d.toString());
        // just before an hour
        d = new Duration(Duration.HOURS_COEFFICIENT - 1);
        assertEquals("59 minutes", d.toString());
    }

    @Test
    @DisplayName("toString() should report hours when value is one hour or more")
    void whenMillisAtLeastOneHour_thenShowsHours() {
        // exactly one hour
        Duration d = new Duration(Duration.HOURS_COEFFICIENT);
        assertEquals("1 hours", d.toString());
        // several hours
        d = new Duration(5 * Duration.HOURS_COEFFICIENT + 123_456);
        assertEquals("5 hours", d.toString());
        // many hours
        d = new Duration(24 * Duration.HOURS_COEFFICIENT);
        assertEquals("24 hours", d.toString());
    }

    @Test
    @DisplayName("toString() should handle large values consistently (days are expressed as hours)")
    void whenVeryLargeMillis_thenShowsHours() {
        // 2 days = 48 hours
        long twoDaysInMillis = 2 * Duration.DAYS_COEFFICIENT;
        Duration d = new Duration(twoDaysInMillis);
        assertEquals("48 hours", d.toString());
    }

    @ParameterizedTest(name = "[{index}] millis={0} → \"{1}\"")
    @MethodSource("branchCoverageCases")
    @DisplayName("Duration.toString branch coverage")
    void testToString_branchCoverage(long millis, String expected) {
        // Duration constructor is package‑private in the original source;
        // the test resides in the same package, so we can instantiate it directly.
        Duration d = new Duration(millis);
        assertEquals(expected, d.toString(), () -> "Unexpected toString() for millis = " + millis);
    }

    @ParameterizedTest(name = "[{index}] millis={0} → \"{1}\"")
    @MethodSource("additionalCoverageCases")
    @DisplayName("Duration.toString additional coverage")
    void testToString_additionalCoverage(long millis, String expected) {
        Duration d = new Duration(millis);
        assertEquals(expected, d.toString(), () -> "Unexpected toString() for millis = " + millis);
    }
}