package ch.qos.logback.core.util;

import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextMonth_Test {

    /**
     * Adjusts a GMT‑based epoch millisecond value to the JVM's default time‑zone.
     *
     * @param gmtLong epoch milliseconds expressed in GMT
     * @return the same instant expressed in the default time‑zone
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        // Calendar.getInstance() uses the default time‑zone, which may have a
        // raw offset (ignoring DST). We subtract that offset to obtain the
        // equivalent local‑zone milliseconds.
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * @return a stream of arguments: now (UTC), expected (UTC), description
     */
    private static Stream<Arguments> computeStartOfNextMonthProvider() {
        return Stream.of(// Typical mid‑month date
        Arguments.of(1673778645123L, 1675209600000L, "Typical mid‑month date (2023‑01‑15 10:30:45.123 UTC)"), // Last millisecond of a month
        Arguments.of(1675209599999L, 1675209600000L, "Last millisecond of a month (2023‑01‑31 23:59:59.999 UTC)"), // Non‑leap‑year February
        Arguments.of(1614513600000L, 1614556800000L, "Non‑leap‑year February (2021‑02‑28 12:00:00 UTC)"), // Leap‑year February 29th
        Arguments.of(1582952400000L, 1583020800000L, "Leap‑year February 29th (2020‑02‑29 05:00:00 UTC)"), // Epoch start
        Arguments.of(0L, 2678400000L, "Epoch start (1970‑01‑01 00:00:00 UTC)"), // Negative timestamp – month rolls over to epoch
        Arguments.of(-1425600000L, 0L, "Negative timestamp (1969‑12‑15 12:00:00 UTC)"), // Far future date
        Arguments.of(4133980799000L, 4134067200000L, "Far future date (2100‑12‑31 23:59:59.000 UTC)"), // Date in December → next year
        Arguments.of(1671127200000L, 1672531200000L, "Date in December 2022 (2022‑12‑15 10:00:00 UTC)"), // Last millisecond of a 30‑day month
        Arguments.of(1688083199999L, 1688083200000L, "Last millisecond of a 30‑day month (2023‑06‑30 23:59:59.999 UTC)"), // Exact start of a month
        Arguments.of(1680307200000L, 1682899200000L, "Exact start of a month (2023‑04‑01 00:00:00 UTC)"), // One millisecond before the epoch
        Arguments.of(-1L, 0L, "One millisecond before the epoch (1969‑12‑31 23:59:59.999 UTC)"), // One millisecond before the year 2000
        Arguments.of(946684799999L, 946684800000L, "One millisecond before the year 2000 (1999‑12‑31 23:59:59.999 UTC)"), // Mid‑day on the last day of a 30‑day month
        Arguments.of(1682856000000L, 1682899200000L, "Mid‑day on the last day of a 30‑day month (2023‑04‑30 12:00:00 UTC)"), // Morning of the 31st day of a 31‑day month
        Arguments.of(1690790400000L, 1690848000000L, "Morning of the 31st day of a 31‑day month (2023‑07‑31 08:00:00 UTC)"));
    }

    /**
     * Verifies that {@code computeStartOfNextMonth} returns the exact start of the
     * following month (midnight, first day) for a given instant.
     */
    @Test
    void testComputeStartOfNextMonth() {
        // -----------------------------------------------------------------
        // GIVEN – a known instant (GMT) and the expected start of next month.
        // -----------------------------------------------------------------
        // Mon Nov 20 18:05:17.522 GMT 2006
        long nowGmt = 1_164_045_917_522L;
        // Adjust the instant to the default JVM time‑zone (the method under test
        // uses the default time‑zone via Calendar.getInstance()).
        long now = correctBasedOnTimeZone(nowGmt);
        // Expected: Fri Dec 01 00:00:00.000 GMT 2006
        long expectedGmt = 1_164_931_200_000L;
        long expected = correctBasedOnTimeZone(expectedGmt);
        // ---------------------------------------------------------------
        // WHEN – the method under test is invoked.
        // ---------------------------------------------------------------
        long computed = TimeUtil.computeStartOfNextMonth(now);
        // ---------------------------------------------------------------
        // THEN – the result matches the expected instant and delta.
        // ---------------------------------------------------------------
        // Verify the delta (difference) first – this mirrors the original test
        // style and guards against off‑by‑one errors.
        long expectedDelta = expected - now;
        long actualDelta = computed - now;
        assertEquals(expectedDelta, actualDelta, "Delta between now and computed start of next month is incorrect.");
        // Verify the absolute timestamp.
        assertEquals(expected, computed, "Computed start of next month does not match the expected timestamp.");
    }
}
