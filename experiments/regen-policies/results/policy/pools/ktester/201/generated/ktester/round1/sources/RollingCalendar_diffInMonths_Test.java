package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@DisplayName("Tests for RollingCalendar.diffInMonths")
class RollingCalendar_diffInMonths_Test {

    private static TimeZone originalTimeZone;

    private static Locale originalLocale;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original settings so we can restore them later.
        originalTimeZone = TimeZone.getDefault();
        originalLocale = Locale.getDefault();
        // Use a deterministic time‑zone and locale for the whole test suite.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original environment.
        TimeZone.setDefault(originalTimeZone);
        Locale.setDefault(originalLocale);
    }

    /**
     * Helper that builds a millisecond epoch value for the given date‑time components
     * using the default (UTC) time‑zone set in the test suite.
     */
    private static long toMillis(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance();
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        return cal.getTimeInMillis();
    }

    /**
     * Provides the scenarios described in the JSON payload.
     *
     * <p>The fourth argument indicates whether the test is expected to throw
     * an {@link IllegalArgumentException}.  For normal cases the flag is {@code false}
     * and the third argument contains the expected month difference.</p>
     */
    private static Stream<Arguments> diffInMonthsProvider() {
        return Stream.of(// Typical case: start on 2020‑01‑15, end on 2020‑03‑10 – spans two full months.
        Arguments.of(1579046400000L, 1583798400000L, 2, false), // Same month (January 2020) – difference should be zero.
        Arguments.of(1577836800000L, 1580428800000L, 0, false), // Same year, different months: start 2020‑03‑01, end 2020‑08‑01 – five month boundaries crossed.
        Arguments.of(1583020800000L, 1596240000000L, 5, false), // Cross‑year case: start 2020‑10‑01, end 2021‑02‑01 – four months.
        Arguments.of(1604188800000L, 1612137600000L, 4, false), // Multiple years: start 2018‑01‑01, end 2021‑03‑01 – 38 months.
        Arguments.of(1514764800000L, 1614556800000L, 38, false), // Identical timestamps – should return zero months.
        Arguments.of(1609459200000L, 1609459200000L, 0, false), // Invalid input where startTime > endTime – expect IllegalArgumentException.
        Arguments.of(1609459200000L, 1577836800000L, -1, true));
    }

    @Test
    @DisplayName("diffInMonths returns 0 when start and end are in the same month")
    void sameMonthReturnsZero() {
        long start = toMillis(2022, Calendar.MARCH, 5, 10, 30, 0);
        long end = toMillis(2022, Calendar.MARCH, 28, 22, 45, 15);
        assertEquals(0, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    @DisplayName("diffInMonths correctly counts a single month difference")
    void oneMonthDifference() {
        long start = toMillis(2022, Calendar.JANUARY, 15, 0, 0, 0);
        long end = toMillis(2022, Calendar.FEBRUARY, 1, 0, 0, 0);
        assertEquals(1, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    @DisplayName("diffInMonths correctly counts multiple months within the same year")
    void multipleMonthsSameYear() {
        long start = toMillis(2022, Calendar.JANUARY, 1, 0, 0, 0);
        long end = toMillis(2022, Calendar.MAY, 31, 23, 59, 59);
        // Jan -> May = 4 months
        assertEquals(4, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    @DisplayName("diffInMonths correctly handles crossing a year boundary")
    void crossYearBoundary() {
        long start = toMillis(2019, Calendar.DECEMBER, 31, 23, 59, 59);
        long end = toMillis(2020, Calendar.FEBRUARY, 1, 0, 0, 0);
        // Dec 2019 -> Feb 2020 = 2 months
        assertEquals(2, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    @DisplayName("diffInMonths correctly counts months over several years")
    void severalYearsDifference() {
        long start = toMillis(2018, Calendar.JANUARY, 10, 12, 0, 0);
        long end = toMillis(2021, Calendar.MARCH, 5, 6, 30, 0);
        // (2021-2018)*12 + (2-0) = 3*12 + 2 = 38 months
        assertEquals(38, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    @DisplayName("diffInMonths throws IllegalArgumentException when start > end")
    void startAfterEndThrows() {
        long start = toMillis(2022, Calendar.APRIL, 1, 0, 0, 0);
        long end = toMillis(2022, Calendar.MARCH, 1, 0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> RollingCalendar.diffInMonths(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1}, expected={2}, exception={3}")
    @MethodSource("diffInMonthsProvider")
    @DisplayName("diffInMonths parameterized tests (JSON driven)")
    void diffInMonthsParameterized(long startTime, long endTime, int expected, boolean expectException) {
        if (expectException) {
            assertThrows(IllegalArgumentException.class, () -> RollingCalendar.diffInMonths(startTime, endTime), "Expected IllegalArgumentException for startTime > endTime");
        } else {
            assertEquals(expected, RollingCalendar.diffInMonths(startTime, endTime), () -> String.format("Incorrect month diff for start=%d, end=%d", startTime, endTime));
        }
    }
}
