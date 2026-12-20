package ch.qos.logback.core.rolling.helper;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_Test {

    private static final String DAILY_PATTERN = "yyyy-MM-dd";

    private static final String HOURLY_PATTERN = "yyyy-MM-dd_HH";

    private RollingCalendar dailyCalendar;

    private RollingCalendar hourlyCalendar;

    private static final TimeZone CET = TimeZone.getTimeZone("CET");

    @BeforeEach
    void setupBeforeEach() {
        // Initialise calendars that will be reused in the tests.
        dailyCalendar = new RollingCalendar(DAILY_PATTERN, CET, Locale.US);
        hourlyCalendar = new RollingCalendar(HOURLY_PATTERN, CET, Locale.US);
        // therefore we simply use GMT here.
        dailyCalendar = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
    }

    /**
     * Helper that reproduces the algorithm used by the method under test
     * but expressed with the modern java.time API.  It returns the UTC
     * epoch milliseconds that the method is expected to produce.
     *
     * @param epochMilli the original instant (milliseconds since epoch)
     * @param zoneId     the time‑zone used by the RollingCalendar
     * @param truncateTo the {@link ChronoUnit} defining the period (DAY, HOUR, …)
     * @return the corrected start‑of‑period instant in UTC
     */
    private long expectedStartOfPeriodUtc(long epochMilli, ZoneId zoneId, ChronoUnit truncateTo) {
        // 1️⃣ Convert the supplied instant to the target zone.
        ZonedDateTime zoned = Instant.ofEpochMilli(epochMilli).atZone(zoneId);
        // 2️⃣ Truncate to the required period (day, hour, …) – this yields the
        //    start of the period **in that zone**.
        ZonedDateTime startOfPeriod = zoned.truncatedTo(truncateTo);
        // 3️⃣ Determine the total offset (standard + DST) that the zone applies
        //    at the start of the period.
        int offsetMillis = startOfPeriod.getOffset().getTotalSeconds() * 1000;
        // 4️⃣ The method under test adds this offset to the instant it obtained
        //    from getEndOfNextNthPeriod(...,0).  Adding the same offset to the
        //    start‑of‑period instant yields the expected UTC value.
        return startOfPeriod.toInstant().toEpochMilli() + offsetMillis;
    }

    /**
     * Transforms the JSON description into a stream of {@link Arguments}.
     * The fifth column (expected) may be a {@code Long} (normal case) or a
     * {@code String} containing the name of an exception that must be thrown.
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// GMT timezone (no offset)
        Arguments.of(1600000000000L, "GMT", 1600000000000L, "GMT timezone (no offset)"), // America/New_York – Standard Time (winter)
        Arguments.of(1579089600000L, "America/New_York", 1579070800000L, "America/New_York – Standard Time (winter)"), // America/New_York – Daylight Time (summer)
        Arguments.of(1593604800000L, "America/New_York", 1593590400000L, "America/New_York – Daylight Time (summer)"), // Asia/Kolkata – non‑hour offset
        Arguments.of(1600000000000L, "Asia/Kolkata", 1600019800000L, "Asia/Kolkata – non‑hour offset"), // DST spring‑forward edge (America/New_York)
        Arguments.of(1583649000000L, "America/New_York", 1583630200000L, "DST spring‑forward edge (America/New_York)"), // DST fall‑back edge (America/New_York)
        Arguments.of(1604208600000L, "America/New_York", 1604194200000L, "DST fall‑back edge (America/New_York)"), // UTC timezone (no offset, different ID)
        Arguments.of(1600000000000L, "UTC", 1600000000000L, "UTC timezone (no offset, different ID)"), // America/Los_Angeles – Standard Time (winter)
        Arguments.of(1579089600000L, "America/Los_Angeles", 1579060800000L, "America/Los_Angeles – Standard Time (winter)"), // America/Los_Angeles – Daylight Time (summer)
        Arguments.of(1593604800000L, "America/Los_Angeles", 1593579600000L, "America/Los_Angeles – Daylight Time (summer)"), // Australia/Adelaide – Standard Time (winter, +9:30)
        Arguments.of(1600000000000L, "Australia/Adelaide", 1600034200000L, "Australia/Adelaide – Standard Time (winter, +9:30)"), // Australia/Adelaide – Daylight Time (summer, +10:30)
        Arguments.of(1606828800000L, "Australia/Adelaide", 1606866600000L, "Australia/Adelaide – Daylight Time (summer, +10:30)"), // Africa/Johannesburg – No DST (UTC+2)
        Arguments.of(1600000000000L, "Africa/Johannesburg", 1600072000000L, "Africa/Johannesburg – No DST (UTC+2)"), // Epoch start (1970‑01‑01 00:00 UTC) GMT
        Arguments.of(0L, "GMT", 0L, "Epoch start (1970‑01‑01 00:00 UTC) GMT"), // Negative timestamp (pre‑1970) GMT
        Arguments.of(-86400000L, "GMT", -86400000L, "Negative timestamp (pre‑1970) GMT"), // Far‑future timestamp (year 3000) GMT
        Arguments.of(32503680000000L, "GMT", 32503680000000L, "Far‑future timestamp (year 3000) GMT"), // DST spring‑forward exact moment (America/New_York)
        Arguments.of(1583647200000L, "America/New_York", 1583632800000L, "DST spring‑forward exact moment (America/New_York)"), // DST fall‑back exact moment (America/New_York)
        Arguments.of(1604232000000L, "America/New_York", 1604214000000L, "DST fall‑back exact moment (America/New_York)"), // Null timezone (exception)
        Arguments.of(0L, null, "NullPointerException", "Null timezone (exception)"));
    }

    @Test
    void dailyPeriodStartUtc_WinterStandardTime() {
        // Thu Jan 26 19:46:58 CET 2017  (CET = UTC+1)
        long now = 1485456418969L;
        long actual = dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
        long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.DAYS);
        assertEquals(expected, actual, "The corrected start‑of‑day (UTC) does not match the expected value for winter CET.");
    }

    @Test
    void dailyPeriodStartUtc_BeforeDstTransition() {
        // Sun Mar 26 00:02:03 CET 2017 – still standard time (UTC+1)
        long now = 1490482923333L;
        long actual = dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
        long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.DAYS);
        assertEquals(expected, actual, "The corrected start‑of‑day (UTC) does not match the expected value just before DST starts.");
    }

    @Test
    void dailyPeriodStartUtc_AfterDstTransition() {
        // Mon Mar 27 00:02:03 CEST 2017 – daylight saving time (UTC+2)
        long now = 1490565723333L;
        long actual = dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
        long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.DAYS);
        assertEquals(expected, actual, "The corrected start‑of‑day (UTC) does not match the expected value after DST has started.");
    }

    @Test
    void hourlyPeriodStartUtc_DuringDst() {
        // Mon Mar 27 15:45:12 CEST 2017 – DST (UTC+2)
        long now = 1490607912000L;
        long actual = hourlyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
        long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.HOURS);
        assertEquals(expected, actual, "The corrected start‑of‑hour (UTC) does not match the expected value during DST.");
    }

    @Test
    void hourlyPeriodStartUtc_StandardTime() {
        // Thu Jan 26 19:46:58 CET 2017 – standard time (UTC+1)
        long now = 1485456418969L;
        long actual = hourlyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
        long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.HOURS);
        assertEquals(expected, actual, "The corrected start‑of‑hour (UTC) does not match the expected value during standard time.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideTestCases")
    void testGetStartOfCurrentPeriodWithGMTOffsetCorrection(long now, String tzId, Object expected, String description) {
        TimeZone tz = (tzId == null) ? null : TimeZone.getTimeZone(tzId);
        if (expected instanceof String) {
            // Expected an exception – currently only NullPointerException is defined.
            assertThrows(NullPointerException.class, () -> dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz), description);
        } else {
            long expectedValue = (Long) expected;
            long actual = dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
            assertEquals(expectedValue, actual, () -> String.format("%s – expected %d but got %d", description, expectedValue, actual));
        }
    }

    @Test
    @DisplayName("Method should honour the supplied TimeZone even if the calendar's own zone differs")
    void testTimezoneIndependence() {
        // Calendar created with GMT, but we pass CET (UTC+1) as argument.
        RollingCalendar calendar = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
        // arbitrary instant
        long now = 1600000000000L;
        // Compute expected value manually using java.time (same logic as the method).
        ZoneId zoneId = ZoneId.of("CET");
        // 1️⃣ Convert to the supplied zone, truncate to day, then add the zone offset.
        long expected = java.time.ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(now), zoneId).truncatedTo(java.time.temporal.ChronoUnit.DAYS).toInstant().toEpochMilli() + java.time.ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(now), zoneId).truncatedTo(java.time.temporal.ChronoUnit.DAYS).getOffset().getTotalSeconds() * 1000L;
        long actual = calendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("CET"));
        assertEquals(expected, actual, "The method must use the supplied TimeZone, not the calendar's own zone.");
    }
}
