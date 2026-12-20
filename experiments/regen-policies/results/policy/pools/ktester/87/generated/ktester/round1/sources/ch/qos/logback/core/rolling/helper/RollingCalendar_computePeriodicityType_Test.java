package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_computePeriodicityType_Test {

    private Locale originalDefaultLocale;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original default locale so we can restore it later.
        originalDefaultLocale = Locale.getDefault();
        // Force a locale that is known to behave consistently for week‑related patterns.
        Locale.setDefault(Locale.forLanguageTag("en-US"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original default locale to avoid side‑effects on other tests.
        Locale.setDefault(originalDefaultLocale);
    }

    /**
     * Creates a {@link RollingCalendar} using the constructor that accepts a
     * date pattern.  If such a constructor does not exist (e.g. only a default
     * constructor is present), reflection is used to set the {@code datePattern}
     * field directly.
     */
//     private static RollingCalendar createCalendar(String pattern) {
//         try {
//             return new RollingCalendar(pattern, tz, locale);
//         } catch (Exception e) {
//             // Fallback to the simple constructor and ignore the extra arguments
//             return createCalendar(pattern);
//         }
//     }

    /**
     * Convenience overload that also sets a custom {@link TimeZone} and {@link Locale}
     * using the three‑argument constructor if available; otherwise it falls back to
     * the simple pattern constructor.
     */
    private static RollingCalendar createCalendar(String pattern, TimeZone tz, Locale locale) {
        try {
            return new RollingCalendar(pattern, tz, locale);
        } catch (Exception e) {
            // Fallback to the simple constructor and ignore the extra arguments
            return createCalendar(pattern);
        }
    }

    static Stream<Arguments> nullOrEmptyPatternProvider() {
        return Stream.of(Arguments.of((String) null), Arguments.of(""));
    }

    static Stream<Arguments> secondPatternProvider() {
        return Stream.of(Arguments.of("yyyy-MM-dd_HH_mm_ss"), Arguments.of("yyyy-MM-dd_HH-mm-ss"));
    }

    static Stream<Arguments> minutePatternProvider() {
        return Stream.of(Arguments.of("yyyy-MM-dd_HH_mm"), Arguments.of("yyyy-MM-dd_HH-mm"));
    }

    static Stream<Arguments> hourPatternProvider() {
        return Stream.of(Arguments.of("yyyy-MM-dd_HH"), Arguments.of("yyyy-MM-dd_hh"));
    }

    static Stream<Arguments> dayPatternProvider() {
        return Stream.of(Arguments.of("yyyy-MM-dd"), Arguments.of("yyyy/MM/dd"));
    }

    static Stream<Arguments> weekPatternProvider() {
        return Stream.of(Arguments.of("yyyy-ww"), Arguments.of("yyyy-WW"), Arguments.of("yyyy-W"));
    }

    static Stream<Arguments> monthPatternProvider() {
        return Stream.of(Arguments.of("yyyy-MM"), Arguments.of("yyyy/MM"));
    }

    static Stream<Arguments> yearPatternProvider() {
        return Stream.of(Arguments.of("yyyy"));
    }

    /**
     * Verify that a {@code null} or empty date pattern yields {@link PeriodicityType#ERRONEOUS}.
     */
    @Test
    void computePeriodicityType_returnsErroneousForNullPattern() {
        RollingCalendar rc = new RollingCalendar((String) null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.computePeriodicityType(), "Null pattern should result in ERRONEOUS periodicity");
    }

    @Test
    void computePeriodicityType_returnsErroneousForEmptyPattern() {
        RollingCalendar rc = new RollingCalendar("");
        assertEquals(PeriodicityType.ERRONEOUS, rc.computePeriodicityType(), "Empty pattern should result in ERRONEOUS periodicity");
    }

    @Test
    void computePeriodicityType_detectsSecondPeriodicity() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.computePeriodicityType(), "Pattern with seconds should map to TOP_OF_SECOND");
    }

    @Test
    void computePeriodicityType_detectsMinutePeriodicity() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.computePeriodicityType(), "Pattern with minutes should map to TOP_OF_MINUTE");
    }

    @Test
    void computePeriodicityType_detectsHourPeriodicity() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.computePeriodicityType(), "Pattern with hour (24‑hour) should map to TOP_OF_HOUR");
        RollingCalendar rc12 = new RollingCalendar("yyyy-MM-dd_hh");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc12.computePeriodicityType(), "Pattern with hour (12‑hour) should also map to TOP_OF_HOUR");
    }

    @Test
    void computePeriodicityType_detectsDayPeriodicity() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.computePeriodicityType(), "Date‑only pattern should map to TOP_OF_DAY");
    }

    @Test
    void computePeriodicityType_detectsMonthPeriodicity() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.computePeriodicityType(), "Year‑month pattern should map to TOP_OF_MONTH");
    }

    @Test
    void computePeriodicityType_detectsWeekPeriodicityUsingLowerCaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.computePeriodicityType(), "Pattern with lower‑case week number should map to TOP_OF_WEEK");
    }

    @Test
    void computePeriodicityType_detectsWeekPeriodicityUsingUpperCaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-WW");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.computePeriodicityType(), "Pattern with upper‑case week number should map to TOP_OF_WEEK");
    }

    @Test
    void computePeriodicityType_detectsWeekPeriodicityUsingSingleW() {
        RollingCalendar rc = new RollingCalendar("yyyy-W");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.computePeriodicityType(), "Pattern with single 'W' should map to TOP_OF_WEEK");
    }

//     @Test
//     void computePeriodicityType_detectsYearPeriodicity() {
//         RollingCalendar rc = new RollingCalendar("yyyy");
//         assertEquals(PeriodicityType.TOP_OF_YEAR, rc.computePeriodicityType(), "Pattern 'yyyy' should map to TOP_OF_YEAR");
//     }

    @Test
    void computePeriodicityType_fallsBackToErroneousWhenPatternDoesNotChangeAcrossPeriods() {
        // A pattern that does not contain any date/time fields will never change.
        RollingCalendar rc = new RollingCalendar("constant");
        assertEquals(PeriodicityType.ERRONEOUS, rc.computePeriodicityType(), "Pattern without date fields should be ERRONEOUS");
    }

    @Test
    void computePeriodicityType_respectsCustomTimeZoneAndLocale() {
        // The algorithm internally works in GMT, but we still verify that the
        // constructor which accepts a TimeZone and Locale does not interfere.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("America/New_York"), Locale.CANADA_FRENCH);
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.computePeriodicityType(), "Custom TZ/Locale should not affect detection of SECOND periodicity");
    }

    /**
     * Group: Null or empty datePattern → ERRONEOUS.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → ERRONEOUS")
    @MethodSource("nullOrEmptyPatternProvider")
    void computePeriodicityType_returnsErroneousForNullOrEmpty(String pattern) {
        RollingCalendar rc = createCalendar(pattern);
        assertEquals(PeriodicityType.ERRONEOUS, rc.computePeriodicityType(), "Pattern '" + pattern + "' should result in ERRONEOUS periodicity");
    }

    /**
     * Group: Week‑level detection (covers lower‑case, upper‑case and single 'W').
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → TOP_OF_WEEK")
    @MethodSource("weekPatternProvider")
    void computePeriodicityType_detectsWeekPeriodicity(String pattern) {
        RollingCalendar rc = createCalendar(pattern);
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.computePeriodicityType(), "Pattern '" + pattern + "' should map to TOP_OF_WEEK");
    }

    /**
     * Group: Invalid pattern – the {@link DateTimeFormatter} constructor throws
     * {@link IllegalArgumentException}, which should propagate.
     */
    @Test
    void computePeriodicityType_invalidPatternPropagatesException() {
        RollingCalendar rc = createCalendar("invalid-pattern-@@@");
        assertThrows(IllegalArgumentException.class, rc::computePeriodicityType, "Invalid pattern should cause IllegalArgumentException");
    }
}