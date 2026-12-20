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
class TimeUtil_computeStartOfNextMonth_Test {

    /* --------------------------------------------------------------------- */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    /**
     * Supplies test data taken from the JSON description. All timestamps are
     * expressed in UTC; they are converted to the JVM default time‑zone using
     * {@link #correctBasedOnTimeZone(long)} before invoking the method under
     * test.
     */
    private static Stream<Arguments> monthProvider() {
        return Stream.of(// Typical date in the middle of a month (2023-03-15 12:34:56.789 UTC)
        Arguments.of(1678889696789L, 1680307200000L, "Typical date in the middle of a month – should return start of April 2023"), // Last millisecond of a 31‑day month (2023-01-31 23:59:59.999 UTC)
        Arguments.of(1675219599999L, 1675209600000L, "Last millisecond of a 31‑day month – next month start should be 2023‑02‑01"), // Date in a 30‑day month (2023-04-30 10:00:00 UTC)
        Arguments.of(1682848800000L, 1682899200000L, "Date in a 30‑day month – should roll over to 2023‑05‑01"), // Non‑leap‑year February end (2023-02-28 05:00:00 UTC)
        Arguments.of(1677560400000L, 1677628800000L, "Non‑leap‑year February end – next month start is 2023‑03‑01"), // Leap‑year February 29th last second (2020-02-29 23:59:59 UTC)
        Arguments.of(1583020799000L, 1583020800000L, "Leap‑year February 29th last second – should become 2020‑03‑01"), // Date in December that crosses a year boundary (2022-12-15 08:30:00 UTC)
        Arguments.of(1671093000000L, 1672531200000L, "Date in December crossing year boundary – next month start is 2023‑01‑01"), // Last millisecond of the year (2022-12-31 23:59:59.999 UTC)
        Arguments.of(1672531199999L, 1672531200000L, "Last millisecond of the year – should roll over to 2023‑01‑01"), // Epoch start (1970-01-01 00:00:00 UTC)
        Arguments.of(0L, 2678400000L, "Epoch start – next month start is 1970‑02‑01"), // Negative timestamp before the epoch (1969-12-15 12:00:00 UTC)
        Arguments.of(-1425600000L, 0L, "Negative timestamp before epoch – should compute start of next month as 1970‑01‑01"));
    }

    /**
     * Verifies that the method correctly computes the start of the next month
     * for a regular (non‑year‑boundary) date.
     *
     * The reference timestamps are taken from the original Logback test suite
     * (GMT 2006‑11‑20 18:05:17.522). They are converted to the JVM's default
     * time zone before the call.
     */
    @Test
    void testMonthRegular() {
        // Mon Nov 20 18:05:17 GMT 2006
        long now = 1164045917522L;
        now = correctBasedOnTimeZone(now);
        // Expected: Fri Dec 01 00:00:00 GMT 2006
        long expected = 1164931200000L;
        expected = correctBasedOnTimeZone(expected);
        long computed = TimeUtil.computeStartOfNextMonth(now);
        // The difference should equal the number of milliseconds remaining in
        // the current month.
        long expectedDelta = expected - now;
        long actualDelta = computed - now;
        assertEquals(expectedDelta, actualDelta, "Delta between now and the start of next month is incorrect");
        assertEquals(expected, computed, "Computed start of next month does not match expected value");
    }

    /**
     * Verifies the behaviour when the supplied instant is the last millisecond
     * of a month (e.g., 31 January 23:59:59.999). The method must roll over to
     * the first day of the following month.
     */
    @Test
    void testMonthYearBoundary() {
        // 31 Jan 2021 23:59:59.999 GMT
        long now = 1612137599999L;
        now = correctBasedOnTimeZone(now);
        // Expected: 01 Feb 2021 00:00:00.000 GMT
        long expected = 1612137600000L;
        expected = correctBasedOnTimeZone(expected);
        long computed = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, computed, "Method should roll over to the first day of the next month at year boundary");
    }

    /**
     * Parameterized test that iterates over the JSON‑derived cases.
     *
     * @param nowUtc      the input timestamp expressed in UTC
     * @param expectedUtc the expected result expressed in UTC
     * @param description a short textual description of the scenario
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("monthProvider")
    void testComputeStartOfNextMonthParameterized(long nowUtc, long expectedUtc, String description) {
        // Convert UTC timestamps to the JVM's default time‑zone.
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = correctBasedOnTimeZone(expectedUtc);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual, description);
    }
}
