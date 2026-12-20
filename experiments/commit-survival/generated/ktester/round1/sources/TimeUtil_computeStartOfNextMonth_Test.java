package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextMonth_Test {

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

    /**
     * Supplies the test data defined in the JSON block.
     *
     * @return a stream of {@link Arguments} (description, now, expected)
     */
    private static Stream<Arguments> provideComputeStartOfNextMonthCases() {
        return Stream.of(// Typical date mid‑month (2023‑01‑15 10:30:45.123)
        Arguments.of("Typical date mid‑month (2023‑01‑15 10:30:45.123)", 1673778645123L, 1675209600000L), // Last millisecond of the month (2023‑01‑31 23:59:59.999)
        Arguments.of("Last millisecond of the month (2023‑01‑31 23:59:59.999)", 1675209599999L, 1675209600000L), // Non‑leap‑year February (2021‑02‑28 12:00:00.000)
        Arguments.of("Non‑leap‑year February (2021‑02‑28 12:00:00.000)", 1614513600000L, 1614556800000L), // Leap‑year February 29th (2020‑02‑29 00:00:00.000)
        Arguments.of("Leap‑year February 29th (2020‑02‑29 00:00:00.000)", 1582934400000L, 1583020800000L), // End of year (2022‑12‑31 23:59:59.999)
        Arguments.of("End of year (2022‑12‑31 23:59:59.999)", 1672531199999L, 1672531200000L), // Epoch start (1970‑01‑01 00:00:00.000)
        Arguments.of("Epoch start (1970‑01‑01 00:00:00.000)", 0L, 2678400000L), // One millisecond before epoch (1969‑12‑31 23:59:59.999)
        Arguments.of("One millisecond before epoch (1969‑12‑31 23:59:59.999)", -1L, 0L), // Very large future date (3000‑06‑15 00:00:00.000)
        Arguments.of("Very large future date (3000‑06‑15 00:00:00.000)", 32503680000000L, 32503680000000L), // Input is exactly the start of April 2023
        Arguments.of("Start of April 2023 (2023‑04‑01 00:00:00.000)", 1680307200000L, 1682899200000L), // Last millisecond of April 2023
        Arguments.of("Last millisecond of April 2023 (2023‑04‑30 23:59:59.999)", 1682899199999L, 1682899200000L), // Input is the start of May 2023
        Arguments.of("Start of May 2023 (2023‑05‑01 00:00:00.000)", 1682899200000L, 1685577600000L), // One year before the epoch (1969‑01‑01 00:00:00.000)
        Arguments.of("One year before the epoch (1969‑01‑01 00:00:00.000)", -31536000000L, -28857600000L), // Last millisecond of January 1969
        Arguments.of("Last millisecond of January 1969 (1969‑01‑31 23:59:59.999)", -28857600001L, -28857600000L), // Start of January 2024 (leap year)
        Arguments.of("Start of January 2024 (2024‑01‑01 00:00:00.000)", 1704067200000L, 1706745600000L), // Last millisecond of February 2024 (leap year)
        Arguments.of("Last millisecond of February 2024 (2024‑02‑29 23:59:59.999)", 1709251199999L, 1709251200000L), // Input is the start of June 2023
        Arguments.of("Start of June 2023 (2023‑06‑01 00:00:00.000)", 1685577600000L, 1688169600000L), // Last millisecond of June 2023
        Arguments.of("Last millisecond of June 2023 (2023‑06‑30 23:59:59.999)", 1688169599999L, 1688169600000L));
    }

    @Test
    void testComputeStartOfNextMonth() {
        // Mon Nov 20 18:05:17 GMT 2006
        long now = 1164045917522L;
        now = correctBasedOnTimeZone(now);
        // Fri Dec 01 00:00:00 GMT 2006
        long expected = 1164931200000L;
        expected = correctBasedOnTimeZone(expected);
        long computed = TimeUtil.computeStartOfNextMonth(now);
        // Verify the delta (difference) and the absolute timestamp.
        assertEquals(expected - now, 1000L * (3600L * (5 + 24 * 10) + 60L * 54 + 42) + 478, "Delta between now and expected start of next month is incorrect");
        assertEquals(expected, computed, "Computed start of next month does not match the expected value");
    }
}
