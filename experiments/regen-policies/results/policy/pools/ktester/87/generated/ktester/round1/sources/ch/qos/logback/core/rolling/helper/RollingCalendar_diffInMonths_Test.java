package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

// kept from the template, though not strictly needed
@ExtendWith(MockitoExtension.class)
class RollingCalendar_diffInMonths_Test {

    // for completeness and future extensions.
    @BeforeAll
    static void setupBeforeAll() {
        // Example: enforce a fixed default time‑zone to avoid flaky results on
        // machines with exotic zones.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore default time‑zone if it was changed elsewhere.
        TimeZone.setDefault(null);
    }

    /**
     * Helper that builds a millisecond epoch from year, month (0‑based), day.
     */
    private long epochMillis(int year, int month, int day) {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(year, month, day, 0, 0, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Supplies the normal‑case arguments.  Each entry corresponds to a JSON group.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> normalCasesProvider() {
        return Stream.of(// Group: Normal Cases - Same Timestamp
        arguments("When startTime equals endTime the method should return 0 months.", 0L, 0L, 0), // Group: Normal Cases - Same Month Different Days
        arguments("Both timestamps are in January 2023 (different days). Expected 0 months.", // 2023‑01‑01 00:00:00 UTC
        1672531200000L, // 2023‑01‑31 23:59:59.000 UTC
        1675209599000L, 0), // Group: Normal Cases - One Month Apart
        arguments("Start 15‑Jan‑2023, end 14‑Feb‑2023 → 1 month.", // 2023‑01‑15 00:00:00 UTC
        1673808000000L, // 2023‑02‑14 23:59:59.000 UTC
        1676399999000L, 1), // Group: Normal Cases - Multiple Months Same Year
        arguments("From 1‑Mar‑2023 to 31‑Aug‑2023 spans 5 months.", // 2023‑03‑01 00:00:00 UTC
        1677628800000L, // 2023‑08‑31 23:59:59.000 UTC
        1698796799000L, 5), // Group: Normal Cases - Across Year Boundary
        arguments("From 1‑Nov‑2022 to 31‑Jan‑2023 → 3 months.", // 2022‑11‑01 00:00:00 UTC
        1667260800000L, // 2023‑01‑31 23:59:59.000 UTC
        1675209599000L, 3), // Group: Normal Cases - Large Span Multiple Years
        arguments("From 1‑Jan‑2000 to 31‑Dec‑2020 → 251 months.", // 2000‑01‑01 00:00:00 UTC
        946684800000L, // 2020‑12‑31 23:59:59.000 UTC
        1609372799000L, 251), // Group: Normal Cases - Negative Timestamps (Pre‑Epoch)
        arguments("Start = 31‑Dec‑1969, End = 1‑Jan‑1970 → 1 month.", // 1969‑12‑31 00:00:00 UTC
        -86400000L, // 1970‑01‑01 00:00:00 UTC
        0L, 1), // Group: Same Month Different Years
        arguments("Start 1‑Jan‑2020, end 1‑Jan‑2021 → 12 months.", // 2020‑01‑01 00:00:00 UTC
        1577836800000L, // 2021‑01‑01 00:00:00 UTC
        1609459200000L, 12), // Group: Leap Year February to March
        arguments("Start 29‑Feb‑2020, end 1‑Mar‑2020 → 1 month.", // 2020‑02‑29 00:00:00 UTC
        1582934400000L, // 2020‑03‑01 00:00:00 UTC
        1583020800000L, 1), // Group: End of Month to Start of Next Month Edge
        arguments("Last ms of Jan 2023 to first ms of Feb 2023 → 1 month.", // 2023‑01‑31 23:59:59.999 UTC
        1675209599999L, // 2023‑02‑01 00:00:00.000 UTC
        1675209600000L, 1), // Group: Zero Start to End of Same Month
        arguments("Start epoch to last ms of Jan 1970 → 0 months.", 0L, // 1970‑01‑31 23:59:59.999 UTC
        2678399999L, 0), // Group: Same Day Different Times
        arguments("Same day, 1‑second interval → 0 months.", 0L, 1000L, 0), // Group: Start Month Start to Same Month End Next Year
        arguments("1‑Mar‑2022 to 31‑Mar‑2023 → 12 months.", // 2022‑03‑01 00:00:00 UTC
        1646092800000L, // 2023‑03‑31 23:59:59.999 UTC
        1680307199999L, 12));
    }

    /**
     * Supplies the exception‑case arguments.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> exceptionCasesProvider() {
        return Stream.of(// Group: Exception Cases
        arguments("When startTime is larger than endTime the method must throw IllegalArgumentException.", // 2023‑01‑31 00:00:00 UTC
        1675209600000L, // 2022‑12‑31 23:59:59.000 UTC
        1672531199000L), // Group: Exception Cases - Extreme Values
        arguments("Long.MAX_VALUE > Long.MAX_VALUE‑1 triggers IllegalArgumentException.", Long.MAX_VALUE, Long.MAX_VALUE - 1));
    }

    @Test
    void diffInMonths_sameMonth_returnsZero() {
        long start = epochMillis(2023, Calendar.MARCH, 5);
        long end = epochMillis(2023, Calendar.MARCH, 25);
        assertEquals(0, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_adjacentMonths_returnsOne() {
        long start = epochMillis(2023, Calendar.FEBRUARY, 28);
        long end = epochMillis(2023, Calendar.MARCH, 1);
        assertEquals(1, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_multipleMonthsWithinSameYear() {
        long start = epochMillis(2023, Calendar.JANUARY, 15);
        long end = epochMillis(2023, Calendar.JUNE, 10);
        assertEquals(5, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_acrossYearBoundary() {
        long start = epochMillis(2022, Calendar.NOVEMBER, 30);
        long end = epochMillis(2023, Calendar.FEBRUARY, 1);
        // Nov -> Dec (1) + Dec -> Jan (1) + Jan -> Feb (1) = 3 months
        assertEquals(3, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_largeSpanMultipleYears() {
        long start = epochMillis(2019, Calendar.JULY, 1);
        long end = epochMillis(2022, Calendar.AUGUST, 15);
        // (2022-2019)*12 + (AUG - JUL) = 3*12 + 1 = 37 months
        assertEquals(37, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    void diffInMonths_startEqualsEnd_returnsZero() {
        long instant = epochMillis(2021, Calendar.DECEMBER, 31);
        assertEquals(0, RollingCalendar.diffInMonths(instant, instant));
    }

    @Test
    void diffInMonths_startAfterEnd_throwsException() {
        long start = epochMillis(2023, Calendar.APRIL, 10);
        long end = epochMillis(2023, Calendar.MARCH, 10);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> RollingCalendar.diffInMonths(start, end));
        assertEquals("startTime cannot be larger than endTime", ex.getMessage());
    }

    @Test
    void diffInMonths_negativeTimestampsHandledCorrectly() {
        // Using dates before 1970 (negative epoch)
        long start = epochMillis(1965, Calendar.JUNE, 15);
        long end = epochMillis(1966, Calendar.JUNE, 15);
        assertEquals(12, RollingCalendar.diffInMonths(start, end));
    }

    /**
     * Executes all normal‑case groups defined in the JSON specification.
     *
     * @param description human‑readable description of the test case
     * @param startTime   start epoch in milliseconds
     * @param endTime     end epoch in milliseconds
     * @param expected    the month difference expected from {@code diffInMonths}
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void diffInMonths_normalCases(String description, long startTime, long endTime, int expected) {
        int actual = RollingCalendar.diffInMonths(startTime, endTime);
        assertEquals(expected, actual, description);
    }

    /**
     * Executes all exception‑case groups defined in the JSON specification.
     *
     * @param description description of the failing scenario
     * @param startTime   start epoch in milliseconds (must be > endTime)
     * @param endTime     end epoch in milliseconds
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCasesProvider")
    void diffInMonths_exceptionCases(String description, long startTime, long endTime) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> RollingCalendar.diffInMonths(startTime, endTime), description);
        assertEquals("startTime cannot be larger than endTime", ex.getMessage(), "Exception message should match contract");
    }
}
