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
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextWeek_Test {

    /**
     * Original JVM defaults – restored after the whole test run.
     */
    private static Locale originalLocale;

    private static TimeZone originalTimeZone;

    @BeforeAll
    static void captureOriginalDefaults() {
        originalLocale = Locale.getDefault();
        originalTimeZone = TimeZone.getDefault();
    }

    @BeforeEach
    void setUtcTimeZone() {
        // Force UTC so that the timestamps in the test data (which are UTC) match
        // the Calendar calculations performed inside the method under test.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterEach
    void resetLocale() {
        // Ensure each test starts with a clean locale state.
        Locale.setDefault(originalLocale);
    }

    @AfterAll
    static void restoreOriginalDefaults() {
        Locale.setDefault(originalLocale);
        TimeZone.setDefault(originalTimeZone);
    }

    /**
     * Adjusts a GMT‑based timestamp to the default JVM time‑zone.
     *
     * @param gmtLong a millisecond value expressed in GMT
     * @return the same instant expressed in the default time‑zone
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    /**
     * Helper that reproduces the same logic that {@code computeStartOfNextWeek}
     * uses to obtain the start of the current week for a given {@code now}.
     */
    private static long startOfWeek(long now, Locale locale) {
        java.util.Calendar cal = java.util.Calendar.getInstance(locale);
        cal.setTimeInMillis(now);
        cal.set(java.util.Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Supplies all test cases defined in the JSON specification.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// Standard behavior with US locale (first day Sunday)
        Arguments.of(Locale.US, // 2023-03-15 10:30 UTC (Wednesday)
        1678962600000L, // 2023-03-19 00:00 UTC (Sunday)
        1679270400000L, "Standard behavior with US locale (first day Sunday)"), // First day of week Monday (Locale.FRANCE)
        Arguments.of(Locale.FRANCE, // same input timestamp
        1678962600000L, // 2023-03-20 00:00 UTC (Monday)
        1679366400000L, "First day of week Monday (Locale.FRANCE)"), // Timestamp exactly at start of week (Monday) – returns next Monday
        Arguments.of(Locale.FRANCE, // 2023-04-03 00:00 UTC (Monday)
        1680480000000L, // 2023-04-10 00:00 UTC (next Monday)
        1681084800000L, "Timestamp exactly at start of week (Monday) – returns next Monday"), // Timestamp just before start of next week (Sunday 23:59:59) – US locale
        Arguments.of(Locale.US, // 2023-03-19 23:59:59 UTC (Sunday)
        1679270399000L, // 2023-03-26 00:00 UTC (next Sunday)
        1679788800000L, "Timestamp just before start of next week (Sunday 23:59:59) – US locale"), // Year‑boundary crossing – Monday first day (Locale.FRANCE)
        Arguments.of(Locale.FRANCE, // 2021-12-30 12:00 UTC (Thursday)
        1640865600000L, // 2022-01-03 00:00 UTC (Monday)
        1641168000000L, "Year‑boundary crossing – Monday first day (Locale.FRANCE)"), // Leap‑year week spanning February 29 – Monday first day
        Arguments.of(Locale.FRANCE, // 2020-02-28 15:00 UTC (Friday)
        1582902000000L, // 2020-03-02 00:00 UTC (Monday)
        1583107200000L, "Leap‑year week spanning February 29 – Monday first day"), // Negative timestamp (pre‑1970) – US locale
        Arguments.of(Locale.US, // 1969-12-31 00:00 UTC (Wednesday)
        -86400000L, // 1970-01-04 00:00 UTC (Sunday)
        259200000L, "Negative timestamp (pre‑1970) – US locale"), // Far‑future timestamp (year 2100) – Monday first day
        Arguments.of(Locale.FRANCE, // 2100-01-01 12:00 UTC (Friday)
        4102488000000L, // 2100-01-04 00:00 UTC (Monday)
        4102704000000L, "Far‑future timestamp (year 2100) – Monday first day"));
    }

    /**
     * Mirrors the logic used in the original {@code TimeUtilTest.testWeek()}
     * but isolates it in its own test class.
     */
    @Test
    void testComputeStartOfNextWeek() {
        // -----------------------------------------------------------------
        // given
        // -----------------------------------------------------------------
        // Mon Nov 20 18:05:17 GMT 2006 (the same instant used throughout the
        // original test suite)
        long now = 1164045917522L;
        now = correctBasedOnTimeZone(now);
        // Sun Nov 26 00:00:00 GMT 2006 – start of the next week in GMT
        long expected = 1164499200000L;
        expected = correctBasedOnTimeZone(expected);
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        // Adjust for locales where the first day of week is not Sunday.
        int dayOffset = cal.getFirstDayOfWeek() - Calendar.SUNDAY;
        if (dayOffset != 0) {
            expected += 24L * 3600 * 1000 * dayOffset;
        }
        // -----------------------------------------------------------------
        // when
        // -----------------------------------------------------------------
        long computed = TimeUtil.computeStartOfNextWeek(now);
        // -----------------------------------------------------------------
        // then
        // -----------------------------------------------------------------
        assertEquals(expected - now, 1000L * (3600L * (5 + 24L * (5 + dayOffset)) + 60L * 54 + 42) + 478, "Difference between expected and now does not match the pre‑computed value");
        assertEquals(expected, computed, "Computed start of next week does not match expected value");
    }
}
