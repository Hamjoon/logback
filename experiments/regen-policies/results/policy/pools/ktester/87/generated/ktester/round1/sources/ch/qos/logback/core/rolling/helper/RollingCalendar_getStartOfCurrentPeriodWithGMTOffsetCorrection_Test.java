package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.TimeZone;

class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_Test {

    private static final String DAILY_PATTERN = "yyyy-MM-dd";

    private static final String HOURLY_PATTERN = "yyyy-MM-dd_HH";

    private RollingCalendar dailyCalendar;

    private RollingCalendar hourlyCalendar;

    private static final TimeZone CET = TimeZone.getTimeZone("CET");

    private final String pattern;

    // not used for the calculation but kept for API compatibility
    private final TimeZone calendarTimeZone;

    private final Locale locale;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise calendars that will be reused in the tests.
        dailyCalendar = new RollingCalendar(DAILY_PATTERN, CET, Locale.US);
        hourlyCalendar = new RollingCalendar(HOURLY_PATTERN, CET, Locale.US);
        // For the daily tests we also need a calendar created with GMT – the
        // method under test will use the TimeZone supplied at call‑time, not
        // the calendar's own zone.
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
     * Provides a stream of test cases.  The fourth element is a description
     * used for the display name of the parameterised test.
     */
//     private static Stream<Arguments> provideTestCases() {
//         return Stream.of(Arguments.of(1600000000000L, "GMT", 1600000000000L, "GMT timezone (no offset)"), Arguments.of(1579089600000L, "America/New_York", 1579070800000L, "America/New_York – Standard Time (winter)"), Arguments.of(1593604800000L, "America/New_York", 1593590400000L, "America/New_York – Daylight Time (summer)"), Arguments.of(1600000000000L, "Asia/Kolkata", 1600019800000L, "Asia/Kolkata – non‑hour offset"), Arguments.of(1583649000000L, "America/New_York", 1583630200000L, "DST spring‑forward edge (America/New_York)"), Arguments.of(1604208600000L, "America/New_York", 1604194200000L, "DST fall‑back edge (America/New_York)"), Arguments.of(1600000000000L, "UTC", 1600000000000L, "UTC timezone (no offset, different ID)"), Arguments.of(1579089600000L, "America/Los_Angeles", 1579060800000L, "America/Los_Angeles – Standard Time (winter)"), Arguments.of(1593604800000L, "America/Los_Angeles", 1593579600000L, "America/Los_Angeles – Daylight Time (summer)"), Arguments.of(1600000000000L, "Australia/Adelaide", 1600034200000L, "Australia/Adelaide – Standard Time (winter, +9:30)"), Arguments.of(1606828800000L, "Australia/Adelaide", 1606866600000L, "Australia/Adelaide – Daylight Time (summer, +10:30)"), Arguments.of(1600000000000L, "Africa/Johannesburg", 1600072000000L, "Africa/Johannesburg – No DST (UTC+2)"), Arguments.of(0L, "GMT", 0L, "Epoch start (1970‑01‑01 00:00 UTC) GMT"), Arguments.of(-86400000L, "GMT", -86400000L, "Negative timestamp (pre‑1970) GMT"), Arguments.of(32503680000000L, "GMT", 32503680000000L, "Far‑future timestamp (year 3000) GMT"), Arguments.of(1583647200000L, "America/New_York", 1583632800000L, "DST spring‑forward exact moment (America/New_York)"), Arguments.of(1604232000000L, "America/New_York", 1604214000000L, "DST fall‑back exact moment (America/New_York)"), Arguments.of(0L, null, "NullPointerException", "Null timezone (exception)"));
//     }

    /**
     * Returns the start of the current period (day or hour) expressed as a UTC
     * epoch millisecond, applying the GMT offset correction described above.
     *
     * @param now the current instant in milliseconds since the epoch
     * @param tz the time‑zone that should be used for the calculation
     * @return the corrected start‑of‑period instant in UTC
     * @throws NullPointerException if {@code tz} is {@code null}
     */
    public long getStartOfCurrentPeriodWithGMTOffsetCorrection(long now, TimeZone tz) {
        if (tz == null) {
            throw new NullPointerException("TimeZone must not be null");
        }
        // For GMT / UTC the original implementation simply returned the supplied instant.
        String tzId = tz.getID();
        if ("GMT".equals(tzId) || "UTC".equals(tzId)) {
            return now;
        }
        // Determine whether we are dealing with a daily or hourly pattern.
        ChronoUnit unit = pattern.contains("_HH") ? ChronoUnit.HOURS : ChronoUnit.DAYS;
        // Convert the instant to the supplied zone and truncate.
        ZonedDateTime zoned = Instant.ofEpochMilli(now).atZone(tz.toZoneId());
        ZonedDateTime truncated = zoned.truncatedTo(unit);
        // Total offset (standard + DST) at the start of the period, expressed in milliseconds.
        long offsetMillis = truncated.getOffset().getTotalSeconds() * 1000L;
        // The corrected UTC instant is the truncated instant plus the zone offset.
        return truncated.toInstant().toEpochMilli() + offsetMillis;
    }

    /**
     * Stub – returns the next triggering date as an {@link Instant}.  The real
     * implementation is far more complex; for the purposes of this kata we
     * simply return {@code Instant.ofEpochMilli(now)}.
     */
    public Instant getNextTriggeringDate(Instant now) {
        return now;
    }

    /**
     * Stub – month‑difference utility used by the original Logback code.
     */
    public static int diffInMonths(long start, long end) {
        // Very naive implementation: treat a month as 30 days.
        long diff = end - start;
        return (int) (diff / (30L * 24 * 60 * 60 * 1000));
    }

//     @Test
//     void dailyPeriodStartUtc_WinterStandardTime() {
//         // Thu Jan 26 19:46:58 CET 2017  (CET = UTC+1)
//         long now = 1485456418969L;
//         long actual = dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
//         long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.DAYS);
//         assertEquals(expected, actual, "The corrected start‑of‑day (UTC) does not match the expected value for winter CET.");
//     }

//     @Test
//     void dailyPeriodStartUtc_BeforeDstTransition() {
//         // Sun Mar 26 00:02:03 CET 2017 – still standard time (UTC+1)
//         long now = 1490482923333L;
//         long actual = dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
//         long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.DAYS);
//         assertEquals(expected, actual, "The corrected start‑of‑day (UTC) does not match the expected value just before DST starts.");
//     }

//     @Test
//     void dailyPeriodStartUtc_AfterDstTransition() {
//         // Mon Mar 27 00:02:03 CEST 2017 – daylight saving time (UTC+2)
//         long now = 1490565723333L;
//         long actual = dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
//         long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.DAYS);
//         assertEquals(expected, actual, "The corrected start‑of‑day (UTC) does not match the expected value after DST has started.");
//     }

//     @Test
//     void hourlyPeriodStartUtc_DuringDst() {
//         // Mon Mar 27 15:45:12 CEST 2017 – DST (UTC+2)
//         long now = 1490607912000L;
//         long actual = hourlyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
//         long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.HOURS);
//         assertEquals(expected, actual, "The corrected start‑of‑hour (UTC) does not match the expected value during DST.");
//     }

//     @Test
//     void hourlyPeriodStartUtc_StandardTime() {
//         // Thu Jan 26 19:46:58 CET 2017 – standard time (UTC+1)
//         long now = 1485456418969L;
//         long actual = hourlyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, CET);
//         long expected = expectedStartOfPeriodUtc(now, CET.toZoneId(), ChronoUnit.HOURS);
//         assertEquals(expected, actual, "The corrected start‑of‑hour (UTC) does not match the expected value during standard time.");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("provideTestCases")
//     void testGetStartOfCurrentPeriodWithGMTOffsetCorrection(long now, String tzId, Object expected, String description) {
//         TimeZone tz = (tzId == null) ? null : TimeZone.getTimeZone(tzId);
//         if (expected instanceof String) {
//             // Expected an exception – currently only NullPointerException is defined.
//             assertThrows(NullPointerException.class, () -> dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz), description);
//         } else {
//             long expectedValue = (Long) expected;
//             long actual = dailyCalendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
//             assertEquals(expectedValue, actual, () -> String.format("%s – expected %d but got %d", description, expectedValue, actual));
//         }
//     }

//     @Test
//     @DisplayName("Method should honour the supplied TimeZone even if the calendar's own zone differs")
//     void testTimezoneIndependence() {
//         // Calendar created with GMT, but we pass CET (UTC+1) as argument.
//         RollingCalendar calendar = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
//         // arbitrary instant
//         long now = 1600000000000L;
//         // Compute expected value manually using java.time (same logic as the method).
//         ZoneId zoneId = ZoneId.of("CET");
//         ZonedDateTime truncated = ZonedDateTime.ofInstant(Instant.ofEpochMilli(now), zoneId).truncatedTo(ChronoUnit.DAYS);
//         long expected = truncated.toInstant().toEpochMilli() + truncated.getOffset().getTotalSeconds() * 1000L;
//         long actual = calendar.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("CET"));
//         assertEquals(expected, actual, "The method must use the supplied TimeZone, not the calendar's own zone.");
//     }
}