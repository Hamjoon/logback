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
     * Helper that adjusts a GMT‑based epoch millisecond value to the
     * default JVM time‑zone. This mirrors the logic used in the original
     * {@code TimeUtilTest}.
     *
     * @param gmtLong epoch milliseconds expressed in GMT
     * @return epoch milliseconds expressed in the default time‑zone
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    /* -------------------------------------------------------------
     *  Normal dates and simple edge cases
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalDatesProvider() {
        return Stream.of(// Typical timestamp in the middle of a day
        Arguments.of(1678806566123L, 1678838400000L, "Typical timestamp in the middle of a day (2023‑03‑14 15:09:26.123 UTC).", null), // Timestamp just before midnight
        Arguments.of(1678838399999L, 1678838400000L, "Timestamp just before midnight (2023‑03‑14 23:59:59.999 UTC).", null), // Epoch start
        Arguments.of(0L, 86400000L, "The Unix epoch (1970‑01‑01 00:00:00 UTC).", null), // One day before epoch
        Arguments.of(-86400000L, 0L, "One day before the epoch (1969‑12‑31 00:00:00 UTC).", null), // Exactly at midnight (second day)
        Arguments.of(86400000L, 172800000L, "Input is exactly at the start of a day (1970‑01‑02 00:00:00.000 UTC).", null), // One millisecond before epoch
        Arguments.of(-1L, 0L, "Input is one millisecond before the Unix epoch.", null), // Negative timestamp just before 1969‑12‑31
        Arguments.of(-86400001L, -86400000L, "One millisecond before the start of 1969‑12‑31 UTC.", null));
    }

    /* -------------------------------------------------------------
     *  Daylight‑Saving‑Time transition cases
     * ------------------------------------------------------------- */
    private static Stream<Arguments> dstProvider() {
        return Stream.of(// Spring‑forward (America/New_York)
        Arguments.of(1678602600000L, 1678680000000L, "Moment just before the spring‑forward transition (2023‑03‑12 01:30 EST).", "America/New_York"), // Fall‑back (America/New_York)
        Arguments.of(1699162200000L, 1699246800000L, "Moment before the fall‑back transition (2023‑11‑05 01:30 EDT).", "America/New_York"));
    }

    /**
     * Verifies that {@code computeStartOfNextDay} returns the first
     * millisecond of the following day (midnight) for a typical timestamp.
     */
    @Test
    void testComputeStartOfNextDay() {
        // Mon Nov 20 18:05:17 GMT 2006 (the same instant used in the original test)
        long now = 1164045917522L;
        now = correctBasedOnTimeZone(now);
        // Expected: Tue Nov 21 00:00:00 GMT 2006
        long expected = 1164067200000L;
        expected = correctBasedOnTimeZone(expected);
        long computed = TimeUtil.computeStartOfNextDay(now);
        // The difference should be exactly the remaining milliseconds of the day.
        long expectedDifference = 1000L * (3600 * 5 + 60 * 54 + 42) + 478;
        assertEquals(expectedDifference, expected - now, "The computed delta to midnight does not match the expected value.");
        assertEquals(expected, computed, "The method should return the exact start of the next day.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalDatesProvider")
    void testComputeStartOfNextDay_normal(long now, long expected, String description, String zoneId) {
        // Preserve original default zone
        TimeZone original = TimeZone.getDefault();
        try {
            if (zoneId != null) {
                TimeZone.setDefault(TimeZone.getTimeZone(zoneId));
            }
            long actual = TimeUtil.computeStartOfNextDay(now);
            assertEquals(expected, actual, description);
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @ParameterizedTest(name = "[{index}] DST – {3}")
    @MethodSource("dstProvider")
    void testComputeStartOfNextDay_dst(long now, long expected, String description, String zoneId) {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone(zoneId));
            long actual = TimeUtil.computeStartOfNextDay(now);
            assertEquals(expected, actual, description);
        } finally {
            TimeZone.setDefault(original);
        }
    }

    /* -------------------------------------------------------------
     *  Leap‑year handling
     * ------------------------------------------------------------- */
    @Test
    void testComputeStartOfNextDay_leapYear_Feb28() {
        // 2020‑02‑28 12:00:00 UTC
        long now = 1582891200000L;
        // 2020‑02‑29 00:00:00 UTC
        long expected = 1582977600000L;
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual, "Leap‑year: the day after Feb 28 2020 should be Feb 29 2020.");
    }

    @Test
    void testComputeStartOfNextDay_leapYear_Feb29() {
        // 2020‑02‑29 12:00:00 UTC
        long now = 1583025600000L;
        // 2020‑03‑01 00:00:00 UTC
        long expected = 1583112000000L;
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual, "Leap‑year: the day after Feb 29 2020 should be Mar 1 2020.");
    }

    /* -------------------------------------------------------------
     *  Month boundary (non‑leap year)
     * ------------------------------------------------------------- */
    @Test
    void testComputeStartOfNextDay_monthBoundary() {
        // 2021‑01‑31 23:59:59.999 UTC
        long now = 1612137599999L;
        // 2021‑02‑01 00:00:00 UTC
        long expected = 1612137600000L;
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual, "Month boundary: should roll over from Jan 31 to Feb 1.");
    }

    /* -------------------------------------------------------------
     *  Time‑zone specific test (Asia/Kolkata)
     * ------------------------------------------------------------- */
    @Test
    void testComputeStartOfNextDay_AsiaKolkata() {
        // System default zone set to Asia/Kolkata (UTC+05:30)
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
            // Instant corresponds to 2022‑12‑31 06:00:00 UTC (2022‑12‑31 11:30:00 IST)
            long now = 1672470000000L;
            // Expected start of next calendar day in IST = 2023‑01‑01 00:00:00 IST
            // which is 2022‑12‑31 18:30:00 UTC
            long expected = 1672506600000L;
            long actual = TimeUtil.computeStartOfNextDay(now);
            assertEquals(expected, actual, "Asia/Kolkata: start of the next calendar day should be 2023‑01‑01 00:00:00 IST.");
        } finally {
            TimeZone.setDefault(original);
        }
    }

    /* -------------------------------------------------------------
     *  Extreme values – must stay greater than the input and not overflow
     * ------------------------------------------------------------- */
    @Test
    void testComputeStartOfNextDay_extremeValue() {
        // close to Long.MAX_VALUE
        long now = 9223372036854774707L;
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertTrue(actual > now, "For a value close to Long.MAX_VALUE the result must be greater than the input.");
        // No overflow exception should be thrown – the test would fail automatically
        // if an ArithmeticException or similar were raised.
    }

    /* -------------------------------------------------------------
     *  Overflow handling – the addition of one day wraps around
     * ------------------------------------------------------------- */
    @Test
    void testComputeStartOfNextDay_overflowWrapAround() {
        // One day before Long.MAX_VALUE (approx. 292 million years after epoch)
        long now = 9223372036768375807L;
        // Expected value after overflow (pre‑computed)
        long expected = -9223372036778345809L;
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual, "When adding a day overflows, the method should return the wrapped‑around value.");
    }
}
