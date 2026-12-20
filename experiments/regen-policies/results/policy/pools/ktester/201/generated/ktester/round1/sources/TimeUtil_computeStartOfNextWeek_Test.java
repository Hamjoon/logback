package ch.qos.logback.core.util;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextWeek_Test {

    /**
     * Adjusts a GMT‑based epoch millisecond value to the default JVM time‑zone.
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    /**
     * Adjusts an expected UTC timestamp so that it matches the value that
     * {@link TimeUtil#computeStartOfNextWeek(long)} will produce in the
     * current default time‑zone and locale.
     *
     * <p>Steps:
     * <ol>
     *   <li>Convert from UTC to the default time‑zone.</li>
     *   <li>If the default first day of week is not {@code SUNDAY},
     *       shift the result forward by the appropriate number of days.</li>
     * </ol>
     */
    private long adjustExpectedUtcToLocal(long expectedUtc) {
        long local = expectedUtc - TimeZone.getDefault().getRawOffset();
        // respects default locale
        Calendar cal = Calendar.getInstance();
        int dayOffset = cal.getFirstDayOfWeek() - Calendar.SUNDAY;
        if (dayOffset != 0) {
            local += dayOffset * 24L * 3600 * 1000;
        }
        return local;
    }

    static Stream<Arguments> provideComputeStartOfNextWeek_normalCase() {
        return Stream.of(Arguments.of(1678887930000L, 1679184000000L, "Given a Wednesday (2023‑03‑15 13:45:30 UTC), the method should return the start of the following week, i.e., Sunday 2023‑03‑19 00:00:00 UTC."));
    }

    static Stream<Arguments> provideComputeStartOfNextWeek_startOfWeek() {
        return Stream.of(Arguments.of(1679184000000L, 1679788800000L, "When the input timestamp is exactly at the beginning of a week (Sunday 2023‑03‑19 00:00:00 UTC), the next week start should be the following Sunday (2023‑03‑26 00:00:00 UTC)."));
    }

    static Stream<Arguments> provideComputeStartOfNextWeek_yearBoundary() {
        return Stream.of(Arguments.of(1704067199000L, 1704585600000L, "Input is the last second of the year (2023‑12‑31 23:59:59 UTC, a Sunday). The method must roll over to the next week, yielding Sunday 2024‑01‑07 00:00:00 UTC."));
    }

    static Stream<Arguments> provideComputeStartOfNextWeek_leapYear() {
        return Stream.of(Arguments.of(1709121600000L, 1709424000000L, "For a date in a leap year (2024‑02‑28 12:00:00 UTC), the next week starts on Sunday 2024‑03‑03 00:00:00 UTC."));
    }

    static Stream<Arguments> provideComputeStartOfNextWeek_epochStart() {
        return Stream.of(Arguments.of(0L, 259200000L, "Timestamp 0 corresponds to 1970‑01‑01 00:00:00 UTC (Thursday). The first day of the week is Sunday, so the next week starts on Sunday 1970‑01‑04 00:00:00 UTC."));
    }

    static Stream<Arguments> provideComputeStartOfNextWeek_negativeTimestamp() {
        return Stream.of(Arguments.of(-86400000L, 259200000L, "A negative timestamp (1969‑12‑31 00:00:00 UTC) should also resolve to the same next‑week start as the epoch case: Sunday 1970‑01‑04 00:00:00 UTC."));
    }

    @Test
    void testComputeStartOfNextWeek() {
        // Mon Nov 20 18:05:17 GMT 2006
        long now = 1164045917522L;
        now = correctBasedOnTimeZone(now);
        // Sun Nov 26 00:00:00 GMT 2006 – the start of the next week
        long expected = 1164499200000L;
        expected = correctBasedOnTimeZone(expected);
        // Adjust expected value when the locale's first day of week is not Sunday.
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        int dayOffset = cal.getFirstDayOfWeek() - Calendar.SUNDAY;
        if (dayOffset != 0) {
            expected += 24L * 3600 * 1000 * (cal.getFirstDayOfWeek() - Calendar.SUNDAY);
        }
        long computed = TimeUtil.computeStartOfNextWeek(now);
        // Verify the delta matches the manual calculation used in the original test.
        assertEquals(expected - now, 1000L * (3600L * (5 + 24L * (5 + dayOffset)) + 60L * 54 + 42) + 478);
        // Verify the method returns the exact expected timestamp.
        assertEquals(expected, computed);
    }

    // ---------- normal case ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextWeek_normalCase")
    void computeStartOfNextWeek_normalCase(long nowUtc, long expectedUtc, String description) {
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = adjustExpectedUtcToLocal(expectedUtc);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual, description);
    }

    // ---------- start of week ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextWeek_startOfWeek")
    void computeStartOfNextWeek_startOfWeek(long nowUtc, long expectedUtc, String description) {
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = adjustExpectedUtcToLocal(expectedUtc);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual, description);
    }

    // ---------- year boundary ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextWeek_yearBoundary")
    void computeStartOfNextWeek_yearBoundary(long nowUtc, long expectedUtc, String description) {
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = adjustExpectedUtcToLocal(expectedUtc);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual, description);
    }

    // ---------- leap year ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextWeek_leapYear")
    void computeStartOfNextWeek_leapYear(long nowUtc, long expectedUtc, String description) {
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = adjustExpectedUtcToLocal(expectedUtc);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual, description);
    }

    // ---------- epoch start ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextWeek_epochStart")
    void computeStartOfNextWeek_epochStart(long nowUtc, long expectedUtc, String description) {
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = adjustExpectedUtcToLocal(expectedUtc);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual, description);
    }

    // ---------- negative timestamp ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextWeek_negativeTimestamp")
    void computeStartOfNextWeek_negativeTimestamp(long nowUtc, long expectedUtc, String description) {
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = adjustExpectedUtcToLocal(expectedUtc);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual, description);
    }
}
