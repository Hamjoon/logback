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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextHour_Test {

    /**
     * Adjusts a GMT‑based epoch millisecond value to the JVM's default time‑zone.
     *
     * @param gmtLong epoch milliseconds interpreted as GMT
     * @return epoch milliseconds adjusted for the default {@link TimeZone}
     */
    private static long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    /**
     * Verifies that {@code computeStartOfNextHour} returns the exact start of the
     * next hour (minutes, seconds and milliseconds set to zero) taking the
     * default JVM time‑zone into account.
     */
    @Test
    void testComputeStartOfNextHour() {
        // Input timestamp: Mon Nov 20 18:05:17.522 GMT 2006
        long now = 1164045917522L;
        now = correctBasedOnTimeZone(now);
        // Expected timestamp: Mon Nov 20 19:00:00.000 GMT 2006
        long expected = 1164049200000L;
        expected = correctBasedOnTimeZone(expected);
        long computed = TimeUtil.computeStartOfNextHour(now);
        // The difference between the expected and the input should be
        // 42 seconds + 54 minutes + 478 milliseconds.
        long expectedDelta = 1000L * (42 + 60 * 54) + 478;
        assertEquals(expectedDelta, expected - now, "Delta between now and expected start of next hour is incorrect");
        assertEquals(expected, computed, "computeStartOfNextHour did not return the expected timestamp");
    }

    /**
     * Parameterized test covering a range of typical and edge‑case timestamps.
     * The values are expressed as GMT‑based epoch milliseconds; they are
     * converted to the JVM's default time‑zone before invoking the method.
     *
     * @param nowGmt      the input timestamp interpreted as GMT
     * @param expectedGmt the expected start‑of‑next‑hour timestamp interpreted as GMT
     */
    @ParameterizedTest(name = "[{index}] now={0}, expected={1}")
    @CsvSource({ // epoch (1970‑01‑01 00:00:00 GMT) → next hour = 1970‑01‑01 01:00:00 GMT
    "0, 3600000", // 01:59:59.999 → next hour = 02:00:00.000
    "7199999, 7200000", // exactly on the hour → next hour should be the following hour
    "7200000, 10800000", // negative timestamp just before epoch → next hour = epoch start
    "-1, 0" })
    void testComputeStartOfNextHourParameterized(long nowGmt, long expectedGmt) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual, () -> String.format("For input %d (GMT) expected %d (GMT) after zone correction", nowGmt, expectedGmt));
    }

    /**
     * Tests the behaviour during a daylight‑saving‑time “spring forward” transition.
     * In the US/Eastern zone on 2021‑03‑14 the clocks jump from 01:59:59 to 03:00:00.
     * Adding one hour to 01:30 should therefore result in 03:00, i.e. a 90‑minute
     * jump in UTC terms.
     *
     * The test temporarily switches the default {@link TimeZone} to
     * {@code America/New_York} and restores the original zone afterwards.
     */
    @Test
    void testComputeStartOfNextHourDuringDstSpringForward() {
        // Preserve the original default time‑zone.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
            // 2021‑03‑14 01:30:00 local time (EST, UTC‑5)
            Calendar cal = Calendar.getInstance();
            cal.set(2021, Calendar.MARCH, 14, 1, 30, 0);
            cal.set(Calendar.MILLISECOND, 0);
            // epoch ms in the new default zone
            long now = cal.getTimeInMillis();
            // Expected: 2021‑03‑14 03:00:00 local time (EDT, UTC‑4)
            cal.set(Calendar.HOUR_OF_DAY, 3);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long expected = cal.getTimeInMillis();
            long actual = TimeUtil.computeStartOfNextHour(now);
            assertEquals(expected, actual, "During DST spring‑forward the computed start of next hour should skip the missing hour");
        } finally {
            // Restore the original time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalZone);
        }
    }
}
