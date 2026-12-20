package ch.qos.logback.core.util;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextDay_Test {

    /**
     * Adjusts a GMT‑based epoch millisecond value to the default JVM time‑zone.
     *
     * @param gmtLong epoch milliseconds expressed in GMT
     * @return epoch milliseconds expressed in the default time‑zone
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    // ---------- Standard Cases ----------
    private static Stream<Arguments> standardCases() {
        return Stream.of(Arguments.of(0L, 86_400_000L, "Epoch start (1970‑01‑01 00:00:00 UTC). The next day starts at 1970‑01‑02 00:00:00 UTC."), Arguments.of(1_678_806_566_123L, 1_678_842_720_000L, "Typical timestamp (2023‑03‑14 15:09:26.123 UTC). The method should return midnight of the following day (2023‑03‑15 00:00:00 UTC)."));
    }

    // ---------- Midnight Edge Cases ----------
    private static Stream<Arguments> midnightEdgeCases() {
        return Stream.of(Arguments.of(1_672_531_200_000L, 1_672_617_600_000L, "Input is exactly at midnight (2023‑01‑01 00:00:00 UTC). The next day should start 86 400 000 ms later (2023‑01‑02 00:00:00 UTC)."), Arguments.of(1_672_617_599_999L, 1_672_617_600_000L, "Input is one millisecond before midnight (2023‑01‑01 23:59:59.999 UTC). The method must round up to the start of the following day (2023‑01‑02 00:00:00 UTC)."));
    }

    // ---------- Leap Year Handling ----------
    private static Stream<Arguments> leapYearCases() {
        return Stream.of(Arguments.of(1_582_891_200_000L, 1_582_934_400_000L, "Timestamp on a leap‑year day (2020‑02‑28 12:00:00 UTC). The next day is 2020‑02‑29, so the method should return its midnight (2020‑02‑29 00:00:00 UTC)."), Arguments.of(1_614_513_600_000L, 1_614_556_800_000L, "Timestamp on a non‑leap‑year day (2021‑02‑28 12:00:00 UTC). The following day is March 1, so the method should return 2021‑03‑01 00:00:00 UTC."));
    }

    // ---------- Month and Year Transition ----------
    private static Stream<Arguments> monthYearTransitionCases() {
        return Stream.of(Arguments.of(1_675_159_200_000L, 1_675_209_600_000L, "Timestamp near the end of a month (2023‑01‑31 10:00:00 UTC). The next day is the first of February, so the result should be 2023‑02‑01 00:00:00 UTC."), Arguments.of(1_672_527_600_000L, 1_672_531_200_000L, "Timestamp near the end of a year (2022‑12‑31 23:00:00 UTC). The method must roll over to 2023‑01‑01 00:00:00 UTC."));
    }

    // ---------- Negative Timestamp ----------
    private static Stream<Arguments> negativeTimestampCases() {
        return Stream.of(Arguments.of(-86_400_000L, 0L, "Input is one day before the Unix epoch (1969‑12‑31 00:00:00 UTC). The start of the next day is the epoch itself (0 ms)."));
    }

    // ---------- Upper Bound Edge ----------
    private static Stream<Arguments> upperBoundEdgeCases() {
        return Stream.of(Arguments.of(9_223_372_036_768_375_807L, Long.MAX_VALUE, "Timestamp is exactly one day (86 400 000 ms) before Long.MAX_VALUE. Adding one day should yield Long.MAX_VALUE without overflow."));
    }

    /**
     * Verifies that {@link TimeUtil#computeStartOfNextDay(long)} returns the
     * exact start (00:00:00.000) of the day following the supplied timestamp,
     * taking the default JVM time‑zone into account.
     */
    @Test
    void testDay() {
        // Mon Nov 20 18:05:17 GMT 2006 (the reference value is in GMT)
        long nowGmt = 1164045917522L;
        long now = correctBasedOnTimeZone(nowGmt);
        // Tue Nov 21 00:00:00 GMT 2006
        long expectedGmt = 1164067200000L;
        long expected = correctBasedOnTimeZone(expectedGmt);
        long computed = TimeUtil.computeStartOfNextDay(now);
        // The difference between the expected start of next day and the original
        // timestamp should be exactly the number of milliseconds remaining in the
        // current day.
        long expectedDelta = 1000L * (3600 * 5 + 60 * 54 + 42) + 478;
        assertEquals(expectedDelta, expected - now, "The computed delta does not match the expected remaining milliseconds of the day.");
        assertEquals(expected, computed, "The computed start of the next day does not match the expected timestamp.");
    }

    @ParameterizedTest(name = "[Standard] {2}")
    @MethodSource("standardCases")
    void testStandardCases(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now), description);
    }

    @ParameterizedTest(name = "[Midnight Edge] {2}")
    @MethodSource("midnightEdgeCases")
    void testMidnightEdgeCases(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now), description);
    }

    @ParameterizedTest(name = "[Leap Year] {2}")
    @MethodSource("leapYearCases")
    void testLeapYearHandling(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now), description);
    }

    @ParameterizedTest(name = "[Month/Year] {2}")
    @MethodSource("monthYearTransitionCases")
    void testMonthAndYearTransition(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now), description);
    }

    @ParameterizedTest(name = "[Negative] {2}")
    @MethodSource("negativeTimestampCases")
    void testNegativeTimestamp(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now), description);
    }

    @ParameterizedTest(name = "[Upper Bound] {2}")
    @MethodSource("upperBoundEdgeCases")
    void testUpperBoundEdge(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now), description);
    }

    // ---------- Overflow Exception Cases ----------
    @Test
    void testOverflowException() {
        // GMT value, offset does not matter for overflow
        long now = Long.MAX_VALUE;
        // The method is expected to throw IllegalArgumentException because the
        // internal Calendar cannot represent a date beyond Long.MAX_VALUE.
        assertThrows(IllegalArgumentException.class, () -> TimeUtil.computeStartOfNextDay(now), "Computing the start of the next day for Long.MAX_VALUE should raise IllegalArgumentException.");
    }
}
