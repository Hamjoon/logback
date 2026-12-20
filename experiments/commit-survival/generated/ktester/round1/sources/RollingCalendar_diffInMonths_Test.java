package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class RollingCalendar_diffInMonths_Test {

    /**
     * Use a fixed time‑zone (GMT) for all tests so that the calculated
     * milliseconds are not affected by the host machine's default zone or DST.
     */
    @BeforeAll
    static void setupBeforeAll() {
        TimeZone.setDefault(TimeZone.getTimeZone("GMT"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the default time‑zone to the JVM default (optional).
        TimeZone.setDefault(null);
    }

    /**
     * Helper that creates a millisecond epoch for the given date in GMT.
     *
     * @param year  full year, e.g. 2020
     * @param month zero‑based month (0 = January)
     * @param day   day of month (1‑31)
     * @return epoch milliseconds
     */
    private long millis(int year, int month, int day) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        cal.clear();
        cal.set(year, month, day);
        return cal.getTimeInMillis();
    }

    private static Stream<Arguments> validMonthDifferences() {
        return Stream.of(// identical timestamps → 0 months
        Arguments.of(1609459200000L, 1609459200000L, 0), // same month (Mar 2021) → 0 months
        Arguments.of(1615766400000L, 1616198400000L, 0), // 15‑Mar‑2021 → 15‑Jun‑2021 → 3 months
        Arguments.of(1615766400000L, 1623715200000L, 3), // 31‑Dec‑2020 → 01‑Jan‑2021 → 1 month
        Arguments.of(1609372800000L, 1609459200000L, 1), // 01‑Jan‑2018 → 01‑Mar‑2021 → 38 months
        Arguments.of(1514764800000L, 1614556800000L, 38));
    }

    private static Stream<Arguments> additionalValidMonthDifferences() {
        return Stream.of(// 15‑Jan‑2021 → 01‑Mar‑2021 → 2 months (day of month ignored)
        Arguments.of(1610668800000L, 1614556800000L, 2), // 01‑Jan‑2020 → 01‑Jan‑2021 → 12 months
        Arguments.of(1577836800000L, 1609459200000L, 12));
    }

    private static Stream<Arguments> leapYearEdgeCases() {
        return Stream.of(// 28‑Feb‑2020 → 01‑Mar‑2020 → 1 month
        Arguments.of(1582848000000L, 1583020800000L, 1), // 29‑Feb‑2020 → 01‑Mar‑2020 → 1 month
        Arguments.of(1582934400000L, 1583020800000L, 1));
    }

    private static Stream<Arguments> epochBoundaryCases() {
        return Stream.of(// epoch → epoch → 0 months
        Arguments.of(0L, 0L, 0), // epoch → 01‑Feb‑1970 → 1 month
        Arguments.of(0L, 2678400000L, 1));
    }

    private static Stream<Arguments> multiYearDifferences() {
        return Stream.of(// 01‑Jan‑1970 → 01‑Jan‑2023 → 53 years × 12 = 636 months
        Arguments.of(0L, 1672531200000L, 636), // 01‑Jan‑2021 → 01‑Jan‑2022 → 12 months
        Arguments.of(1609459200000L, 1640995200000L, 12));
    }

    @Test
    void diffInMonths_sameMonth_returnsZero() {
        long start = millis(2021, Calendar.MARCH, 5);
        long end = millis(2021, Calendar.MARCH, 28);
        assertEquals(0, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_multipleMonths_sameYear() {
        long start = millis(2020, Calendar.JANUARY, 15);
        long end = millis(2020, Calendar.APRIL, 10);
        // Jan → Feb → Mar → Apr = 3 full month boundaries crossed
        assertEquals(3, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_acrossYearBoundary() {
        long start = millis(2020, Calendar.DECEMBER, 31);
        long end = millis(2021, Calendar.FEBRUARY, 1);
        // Dec 2020 → Jan 2021 → Feb 2021 = 2 months
        assertEquals(2, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_negativeMonthDifference() {
        long start = millis(2021, Calendar.AUGUST, 1);
        long end = millis(2022, Calendar.JANUARY, 1);
        // Aug → Sep → Oct → Nov → Dec → Jan = 5 months
        assertEquals(5, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_startLaterThanEnd_throwsException() {
        long start = millis(2022, Calendar.JANUARY, 10);
        long end = millis(2021, Calendar.DECEMBER, 31);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> RollingCalendar.diffInMonths(start, end));
        assertEquals("startTime cannot be larger than endTime", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → expected={2}")
    @MethodSource("validMonthDifferences")
    void diffInMonths_validCases(long start, long end, int expected) {
        assertEquals(expected, RollingCalendar.diffInMonths(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → expected={2}")
    @MethodSource("additionalValidMonthDifferences")
    void diffInMonths_additionalValidCases(long start, long end, int expected) {
        assertEquals(expected, RollingCalendar.diffInMonths(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → expected={2}")
    @MethodSource("leapYearEdgeCases")
    void diffInMonths_leapYearCases(long start, long end, int expected) {
        assertEquals(expected, RollingCalendar.diffInMonths(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → expected={2}")
    @MethodSource("epochBoundaryCases")
    void diffInMonths_epochBoundaryCases(long start, long end, int expected) {
        assertEquals(expected, RollingCalendar.diffInMonths(start, end));
    }

    @ParameterizedTest(name = "[{index}] start={0}, end={1} → expected={2}")
    @MethodSource("multiYearDifferences")
    void diffInMonths_multiYearCases(long start, long end, int expected) {
        assertEquals(expected, RollingCalendar.diffInMonths(start, end));
    }
}
