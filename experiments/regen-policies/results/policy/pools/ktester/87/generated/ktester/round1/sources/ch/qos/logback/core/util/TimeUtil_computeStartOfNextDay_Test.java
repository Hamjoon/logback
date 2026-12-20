package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextDay_Test {

    /**
     * Adjusts a GMT‑based epoch millisecond value to the default JVM time‑zone.
     *
     * @param gmtMillis epoch millis expressed in GMT
     * @return epoch millis expressed in the default time‑zone
     */
    private long correctBasedOnTimeZone(long gmtMillis) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtMillis - offset;
    }

    /**
     * Provides all test cases except the one that depends on a specific
     * America/New_York time‑zone (DST transition).  Each {@code Arguments}
     * instance contains:
     * <ul>
     *   <li>the input timestamp (UTC)</li>
     *   <li>the expected result (UTC)</li>
     *   <li>a short description for the assertion message</li>
     * </ul>
     */
    private static Stream<Arguments> provideComputeStartOfNextDayCases() {
        return Stream.of(// Typical middle‑of‑day timestamp
        Arguments.of(1678883696789L, 1678924800000L, "Typical timestamp in the middle of a day (2023‑03‑15 12:34:56.789 UTC)"), // Exactly at midnight
        Arguments.of(1678838400000L, 1678924800000L, "Timestamp exactly at midnight (2023‑03‑15 00:00:00.000 UTC)"), // One millisecond before midnight
        Arguments.of(1678924799999L, 1678924800000L, "One millisecond before midnight (2023‑03‑15 23:59:59.999 UTC)"), // Leap‑year: 2020‑02‑28 → 2020‑02‑29
        Arguments.of(1582881600000L, 1582934400000L, "Leap‑year case: 2020‑02‑28 10:00:00 UTC → 2020‑02‑29 00:00:00 UTC"), // Leap‑year: 2020‑02‑29 → 2020‑03‑01
        Arguments.of(1582988400000L, 1583020800000L, "Leap‑year case: 2020‑02‑29 15:00:00 UTC → 2020‑03‑01 00:00:00 UTC"), // End‑of‑year transition
        Arguments.of(1640988000000L, 1640995200000L, "End‑of‑year transition: 2021‑12‑31 22:00:00 UTC → 2022‑01‑01 00:00:00 UTC"), // Epoch start
        Arguments.of(0L, 86400000L, "Epoch start (1970‑01‑01 00:00:00 UTC) → 1970‑01‑02 00:00:00 UTC"), // Negative timestamp (day before epoch)
        Arguments.of(-86400000L, 0L, "Negative timestamp (1969‑12‑31 00:00:00 UTC) → 1970‑01‑01 00:00:00 UTC"));
    }

    /**
     * Verifies that {@code computeStartOfNextDay} returns the start of the
     * following day (midnight) for a given timestamp, taking the default
     * JVM time‑zone into account.
     */
    @Test
    void testComputeStartOfNextDay() {
        // Reference instant: Mon Nov 20 18:05:17 GMT 2006
        long nowGmt = 1164045917522L;
        long now = correctBasedOnTimeZone(nowGmt);
        // Expected instant: Tue Nov 21 00:00:00 GMT 2006
        long expectedGmt = 1164067200000L;
        long expected = correctBasedOnTimeZone(expectedGmt);
        long computed = TimeUtil.computeStartOfNextDay(now);
        // The difference should be exactly the number of milliseconds remaining
        // in the current day.
        long expectedDifference = expected - now;
        assertEquals(expectedDifference, 1000L * (3600 * 5 + 60 * 54 + 42) + 478, "Calculated millisecond delta does not match expected value");
        assertEquals(expected, computed, "Computed start of next day does not match expected timestamp");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideComputeStartOfNextDayCases")
    void testComputeStartOfNextDay_parameterised(long nowUtc, long expectedUtc, String description) {
        // Convert the UTC‑based values to the current default time‑zone.
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = correctBasedOnTimeZone(expectedUtc);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual, () -> "Failed for case: " + description);
    }

    /**
     * Verifies the behaviour during the DST transition in America/New_York.
     * The input timestamp corresponds to 2023‑03‑12 10:00 local time
     * (2023‑03‑12 14:00 UTC).  The expected result is the start of the next
     * day in the same zone: 2023‑03‑13 00:00 local time
     * (2023‑03‑13 04:00 UTC).
     */
    @Test
    void testComputeStartOfNextDay_daylightSavingTime() {
        // Preserve the original default time‑zone so we can restore it later.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            // Switch to the zone that exhibits the DST transition.
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
            // Input: 2023‑03‑12 10:00:00 local (14:00 UTC)
            // UTC epoch millis as supplied in the JSON case
            long nowUtc = 1678629600000L;
            // Expected: 2023‑03‑13 00:00:00 local (04:00 UTC)
            long expectedUtc = 1678680000000L;
            // Convert the UTC values to the (now) default zone (America/New_York)
            long now = correctBasedOnTimeZone(nowUtc);
            long expected = correctBasedOnTimeZone(expectedUtc);
            long actual = TimeUtil.computeStartOfNextDay(now);
            assertEquals(expected, actual, "DST transition case failed (America/New_York)");
        } finally {
            // Restore the original zone to avoid side‑effects on other tests.
            TimeZone.setDefault(originalZone);
        }
    }

    /**
     * Mirrors the original test that checks the millisecond delta between the
     * supplied instant and the start of the next day, using the JVM's default
     * time‑zone.
     */
    @Test
    void testComputeStartOfNextDay_originalExample() {
        // Reference instant: Mon Nov 20 18:05:17 GMT 2006
        long nowGmt = 1164045917522L;
        long now = correctBasedOnTimeZone(nowGmt);
        // Expected instant: Tue Nov 21 00:00:00 GMT 2006
        long expectedGmt = 1164067200000L;
        long expected = correctBasedOnTimeZone(expectedGmt);
        long computed = TimeUtil.computeStartOfNextDay(now);
        // The difference should be exactly the number of milliseconds remaining
        // in the current day.
        long expectedDifference = expected - now;
        assertEquals(expectedDifference, 1000L * (3600 * 5 + 60 * 54 + 42) + 478, "Calculated millisecond delta does not match expected value");
        assertEquals(expected, computed, "Computed start of next day does not match expected timestamp");
    }
}
