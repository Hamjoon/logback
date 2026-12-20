package ch.qos.logback.core.rolling.helper;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RollingCalendar_getStartOfCurrentPeriodWithGMTOffsetCorrection_Test {

    private static final long MILLIS_IN_ONE_DAY = ch.qos.logback.core.CoreConstants.MILLIS_IN_ONE_DAY;

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure a deterministic default locale for the whole test suite.
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the default locale (optional, but tidy).
        Locale.setDefault(Locale.getDefault());
    }

    /**
     * Helper that computes the expected start‑of‑day (midnight) for the supplied epoch {@code now}
     * in the given {@code tz}.  The returned value is the UTC epoch milliseconds that correspond to
     * midnight in {@code tz}.
     */
    private long expectedStartOfDayUtc(long now, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(now);
        // zero out hour/minute/second/millisecond → midnight in the target zone
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // Convert that midnight back to UTC epoch milliseconds.
        // The calendar still knows its zone, so we just read the epoch value.
        return cal.getTimeInMillis();
    }

    /**
     * Data for the "Timezone offset handling" group.
     */
    private static Stream<Arguments> timezoneOffsetHandlingProvider() {
        return Stream.of(// epoch 0 with GMT → no offset
        Arguments.of(0L, "GMT", 0L, "Epoch with GMT (no offset)"), // 2021‑01‑01T00:00Z with a fixed +02:00 zone
        Arguments.of(1609459200000L, "UTC+02:00", 1609459200000L + 2 * 60 * 60 * 1000, "Fixed +02:00 offset"), // 2021‑03‑14T00:00Z with Europe/Paris (standard time, +01:00)
        Arguments.of(1615708800000L, "Europe/Paris", 1615708800000L + 1 * 60 * 60 * 1000, "Europe/Paris standard time"));
    }

    /**
     * Data for the "DST transition edge cases" group.
     */
    private static Stream<Arguments> dstTransitionProvider() {
        return Stream.of(// 2021‑07‑01T00:00Z in Europe/Paris (DST, +02:00)
        Arguments.of(1625097600000L, "Europe/Paris", 1625097600000L + 2 * 60 * 60 * 1000, "Europe/Paris during DST (+02:00)"), // 2021‑07‑01T00:00Z in America/New_York (DST, -04:00)
        Arguments.of(1625097600000L, "America/New_York", 1625097600000L - 4 * 60 * 60 * 1000, "America/New_York during DST (-04:00)"));
    }

    @Test
    void startOfCurrentDay_GmtTimezone() {
        // Pattern that yields a daily periodicity.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
        // Choose an arbitrary instant during the day (2021‑06‑15 13:45:27.123 GMT).
        long now = 1623765927123L;
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("GMT"));
        // The start must be a multiple of one day (midnight UTC).
        assertEquals(0L, start % MILLIS_IN_ONE_DAY, "Start of day in GMT should be aligned to whole days");
        // It must be <= now and the next day must be > now.
        assertTrue(start <= now, "Floor must not be after the supplied instant");
        assertTrue(start + MILLIS_IN_ONE_DAY > now, "The next day boundary must be after the supplied instant");
    }

    @Test
    void startOfCurrentDay_CetTimezone() {
        // CET = UTC+1 (standard time, no DST for the chosen date).
        TimeZone cet = TimeZone.getTimeZone("CET");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", cet, Locale.US);
        // 2021‑12‑10 10:15:00 CET  → 2021‑12‑10 09:15:00 UTC
        // epoch millis for 2021‑12‑10 10:15:00 CET
        long now = 1639125300000L;
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, cet);
        long expected = expectedStartOfDayUtc(now, cet);
        assertEquals(expected, start, "Start of day for CET should correspond to midnight CET expressed as UTC epoch");
    }

    @Test
    void startOfCurrentDay_WithDstTransition_EuropeParis() {
        // Europe/Paris switches from UTC+1 to UTC+2 on 2021‑03‑28 02:00 local time.
        TimeZone paris = TimeZone.getTimeZone("Europe/Paris");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", paris, Locale.US);
        // Choose an instant after the DST jump: 2021‑03‑28 12:30:00 CEST (UTC+2)
        // epoch millis for 2021‑03‑28 12:30:00 CEST
        long now = 1616925000000L;
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, paris);
        long expected = expectedStartOfDayUtc(now, paris);
        assertEquals(expected, start, "Start of day after DST transition should respect the new offset (UTC+2)");
    }

    @Test
    void startOfCurrentDay_BeforeDstTransition_EuropeParis() {
        // Same zone, but an instant before the DST change.
        TimeZone paris = TimeZone.getTimeZone("Europe/Paris");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", paris, Locale.US);
        // 2021‑03‑27 12:30:00 CET (UTC+1)
        long now = 1616730600000L;
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, paris);
        long expected = expectedStartOfDayUtc(now, paris);
        assertEquals(expected, start, "Start of day before DST transition should use the standard offset (UTC+1)");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("timezoneOffsetHandlingProvider")
    void timezoneOffsetHandling(long now, String tzId, long expected, String description) {
        TimeZone tz = TimeZone.getTimeZone(tzId);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", tz, Locale.US);
        long actual = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        assertEquals(expected, actual, () -> "Failed for case: " + description + " (tz=" + tzId + ")");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("dstTransitionProvider")
    void dstTransitionEdgeCases(long now, String tzId, long expected, String description) {
        TimeZone tz = TimeZone.getTimeZone(tzId);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", tz, Locale.US);
        long actual = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        assertEquals(expected, actual, () -> "Failed for case: " + description + " (tz=" + tzId + ")");
    }

    @Test
    @DisplayName("Null TimeZone should cause NullPointerException")
    void nullTimezoneShouldThrowNPE() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("GMT"), Locale.US);
        long now = 123456789L;
        assertThrows(NullPointerException.class, () -> rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, null), "Calling with a null TimeZone must throw NullPointerException");
    }

    @Test
    @DisplayName("Null result from getEndOfNextNthPeriod should propagate NPE")
    void nullResultFromGetEndOfNextNthPeriod() {
        // Subclass that forces getEndOfNextNthPeriod to return null.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US) {

            @Override
            public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
                // simulate erroneous subclass behaviour
                return null;
            }
        };
        // arbitrary instant
        long now = 1609459200000L;
        assertThrows(NullPointerException.class, () -> rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("UTC")), "When getEndOfNextNthPeriod returns null, a NullPointerException is expected");
    }

    @Test
    @DisplayName("Reflection example – ensure method is accessible")
    void reflectionAccess() throws Exception {
        // Demonstrates how to obtain the method via reflection (useful for private methods).
        Method method = RollingCalendar.class.getDeclaredMethod("getStartOfCurrentPeriodWithGMTOffsetCorrection", long.class, TimeZone.class);
        assertTrue(method.canAccess(null) || method.isAccessible(), "Method should be accessible via reflection");
    }
}
