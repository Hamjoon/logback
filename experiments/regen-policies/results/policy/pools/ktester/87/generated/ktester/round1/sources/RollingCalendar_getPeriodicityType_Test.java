package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_getPeriodicityType_Test {

    private static Locale originalLocale;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original default locale so we can restore it later.
        originalLocale = Locale.getDefault();
    }

    @BeforeEach
    void setupBeforeEach() {
        // The original Logback tests rely on the US locale to avoid
        // first‑day‑of‑week differences (e.g., GB).  We enforce it here.
        Locale.setDefault(Locale.forLanguageTag("en-US"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default locale to avoid side effects on other tests.
        Locale.setDefault(originalLocale);
    }

    /**
     * Helper that creates a {@link RollingCalendar} with the given pattern and
     * asserts that {@link RollingCalendar#getPeriodicityType()} returns the
     * expected value.
     *
     * @param pattern   the date pattern passed to the constructor
     * @param expected  the expected periodicity type
     */
    private void assertPeriodicity(String pattern, PeriodicityType expected) {
        try {
            RollingCalendar rc = new RollingCalendar(pattern, TimeZone.getDefault(), Locale.getDefault());
            assertEquals(expected, rc.getPeriodicityType(), () -> "Pattern \"" + pattern + "\" should resolve to " + expected);
        } catch (IllegalArgumentException e) {
            // An illegal pattern should be interpreted as ERRONEOUS
            assertEquals(PeriodicityType.ERRONEOUS, expected, () -> "Pattern \"" + pattern + "\" threw an exception but expected " + expected);
        }
    }

    /**
     * Verify that the periodicity type derived from the date pattern matches the
     * expected {@link PeriodicityType}. The patterns cover all supported
     * granularities (second, minute, hour, day, week, month, year) and a few
     * edge cases.
     */
    @Test
    void testGetPeriodicityType() {
        // second
        assertPeriodicity("yyyy-MM-dd_HH_mm_ss", PeriodicityType.TOP_OF_SECOND);
        // minute
        assertPeriodicity("yyyy-MM-dd_HH_mm", PeriodicityType.TOP_OF_MINUTE);
        // hour (24‑hour format, both upper‑case and lower‑case H)
        assertPeriodicity("yyyy-MM-dd_HH", PeriodicityType.TOP_OF_HOUR);
        assertPeriodicity("yyyy-MM-dd_hh", PeriodicityType.TOP_OF_HOUR);
        // day
        assertPeriodicity("yyyy-MM-dd", PeriodicityType.TOP_OF_DAY);
        // month
        assertPeriodicity("yyyy-MM", PeriodicityType.TOP_OF_MONTH);
        // week (lower‑case week‑of‑year symbol)
        assertPeriodicity("yyyy-ww", PeriodicityType.TOP_OF_WEEK);
        // NOTE: TOP_OF_YEAR is not defined in this Logback version, so we do not
        // test the "yyyy" pattern here.
    }

    /**
     * Parameterized test that checks the mapping from a date pattern to the
     * expected {@link PeriodicityType}. The patterns are taken from the original
     * Logback test suite and cover every supported granularity.
     *
     * @param pattern   the date pattern passed to the {@link RollingCalendar} constructor
     * @param expected the expected periodicity type
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\" → {1}")
    @CsvSource({ // second
    // minute
    // hour (24‑hour format, both upper‑case and lower‑case H)
    "'yyyy-MM-dd_HH_mm_ss', TOP_OF_SECOND", // day
    "'yyyy-MM-dd_HH_mm',    TOP_OF_MINUTE", // day
    "'yyyy-MM-dd_HH',       TOP_OF_HOUR", // month
    "'yyyy-MM-dd_hh',       TOP_OF_HOUR", // week (different week symbols)
    "'yyyy-MM-dd',          TOP_OF_DAY", // year
    "'yyyy-MM',             TOP_OF_MONTH", // year
    "'yyyy-ww',             TOP_OF_WEEK", // year
    "'yyyy-W',              TOP_OF_WEEK", "'yyyy-WW',             TOP_OF_WEEK", "'yyyy',                TOP_OF_YEAR" })
    void testPeriodicityFromPattern(String pattern, PeriodicityType expected) {
        assertPeriodicity(pattern, expected);
    }

    /**
     * Verify that an invalid or empty pattern results in {@link PeriodicityType#ERRONEOUS}.
     */
    @Test
    void testInvalidPatternResultsInErroneous() {
        // Completely nonsense pattern – will cause an IllegalArgumentException
        assertPeriodicity("invalidPattern", PeriodicityType.ERRONEOUS);
        // Empty pattern – also illegal
        assertPeriodicity("", PeriodicityType.ERRONEOUS);
        // Null pattern – the constructor is expected to treat it as erroneous
        RollingCalendar rc = new RollingCalendar(null, TimeZone.getDefault(), Locale.getDefault());
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "A null pattern should resolve to PeriodicityType.ERRONEOUS");
    }

    /**
     * Ensure that the locale does not influence the periodicity detection.
     * The test temporarily switches to a non‑US locale, creates the calendar,
     * and then restores the original locale.
     */
    @Test
    void testLocaleIndependence() {
        Locale previous = Locale.getDefault();
        try {
            // a locale with a different first‑day‑of‑week
            Locale.setDefault(Locale.FRENCH);
            assertPeriodicity("yyyy-MM-dd", PeriodicityType.TOP_OF_DAY);
        } finally {
            Locale.setDefault(previous);
        }
    }
}
