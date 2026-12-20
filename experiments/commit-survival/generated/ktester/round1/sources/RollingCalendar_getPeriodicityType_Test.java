package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_getPeriodicityType_Test {

    /**
     * Preserve the original default locale and restore it after all tests.
     */
    private static Locale originalDefaultLocale;

    @BeforeAll
    static void setupBeforeAll() {
        // Save the original locale so we can restore it later.
        originalDefaultLocale = Locale.getDefault();
        // Some environments (e.g., Windows) need the default locale to be set
        // explicitly for date‑pattern parsing to behave consistently.
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original locale to avoid side‑effects on other test classes.
        Locale.setDefault(originalDefaultLocale);
    }

    private static Stream<PeriodicityType> provideCustomPeriodicityTypes() {
        return Stream.of(PeriodicityType.TOP_OF_MINUTE, PeriodicityType.TOP_OF_HOUR, PeriodicityType.TOP_OF_DAY, PeriodicityType.TOP_OF_WEEK, PeriodicityType.TOP_OF_MONTH);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> providePatternToExpectedPeriodicity() {
        return Stream.of(// minute level
        org.junit.jupiter.params.provider.Arguments.of("yyyy-MM-dd_HH-mm", PeriodicityType.TOP_OF_MINUTE), // hour level
        org.junit.jupiter.params.provider.Arguments.of("yyyy-MM-dd_HH", PeriodicityType.TOP_OF_HOUR), // day level
        org.junit.jupiter.params.provider.Arguments.of("yyyy-MM-dd", PeriodicityType.TOP_OF_DAY), // week level (lower‑case ww)
        org.junit.jupiter.params.provider.Arguments.of("yyyy-ww", PeriodicityType.TOP_OF_WEEK), // month level
        org.junit.jupiter.params.provider.Arguments.of("yyyy-MM", PeriodicityType.TOP_OF_MONTH), // unrecognised pattern (no delimiter)
        org.junit.jupiter.params.provider.Arguments.of("yyyyMMddHHmmssSSS", PeriodicityType.ERRONEOUS), // null pattern
        org.junit.jupiter.params.provider.Arguments.of(null, PeriodicityType.ERRONEOUS));
    }

    @Test
    void whenPatternContainsSeconds_thenPeriodicityIsTopOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType(), "Pattern with seconds should map to TOP_OF_SECOND");
    }

    @Test
    void whenPatternContainsMinutes_thenPeriodicityIsTopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType(), "Pattern with minutes should map to TOP_OF_MINUTE");
    }

    @Test
    void whenPatternContainsHours_thenPeriodicityIsTopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType(), "Pattern with hour (24‑hour) should map to TOP_OF_HOUR");
    }

    @Test
    void whenPatternContains12HourClock_thenPeriodicityIsTopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_hh");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType(), "Pattern with 12‑hour clock should also map to TOP_OF_HOUR");
    }

    @Test
    void whenPatternContainsOnlyDate_thenPeriodicityIsTopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType(), "Pattern with only year‑month‑day should map to TOP_OF_DAY");
    }

    @Test
    void whenPatternContainsYearAndMonth_thenPeriodicityIsTopOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType(), "Pattern with year‑month should map to TOP_OF_MONTH");
    }

    @Test
    void whenPatternContainsWeekNumberLowercase_thenPeriodicityIsTopOfWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with lower‑case week number should map to TOP_OF_WEEK");
    }

    @Test
    void whenPatternContainsWeekNumberUppercase_thenPeriodicityIsTopOfWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-WW");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with upper‑case week number should map to TOP_OF_WEEK");
    }

    @Test
    void whenPatternContainsSingleWeekLetter_thenPeriodicityIsTopOfWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-W");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with single week letter should map to TOP_OF_WEEK");
    }

    @Test
    void whenUsingConstructorWithTimeZoneAndLocale_thenPeriodicityIsDerivedCorrectly() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("UTC"), Locale.US);
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType(), "Constructor with TZ/Locale should still compute correct periodicity");
    }

    @Test
    void whenPatternIsUnrecognised_thenPeriodicityIsErroneous() {
        RollingCalendar rc = new RollingCalendar("some-random-pattern");
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "Unrecognised pattern should result in ERRONEOUS periodicity");
    }

    /**
     * Verify that a freshly instantiated RollingCalendar (using the no‑arg
     * constructor) reports the default {@link PeriodicityType#ERRONEOUS}.
     */
    @Test
    void defaultPeriodicityType_isErroneous() {
        // Use the constructor that accepts a null pattern – this mimics a
        // “no‑arg” scenario for the purpose of the test.
        RollingCalendar rc = new RollingCalendar((String) null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "New instance should have periodicity ERRONEOUS by default");
    }

    /**
     * Parameterised test that sets the private {@code periodicityType} field
     * via reflection and checks that {@link #getPeriodicityType()} returns the
     * injected value.
     */
    @ParameterizedTest(name = "periodicityType set to {0} via reflection")
    @MethodSource("provideCustomPeriodicityTypes")
    void customPeriodicityViaReflection(PeriodicityType injected) throws Exception {
        // start from an instance created with a null pattern (no automatic computation)
        RollingCalendar rc = new RollingCalendar((String) null);
        // Use reflection to replace the package‑private field.
        Field field = RollingCalendar.class.getDeclaredField("periodicityType");
        field.setAccessible(true);
        field.set(rc, injected);
        assertEquals(injected, rc.getPeriodicityType(), "Getter should return the value set reflectively");
    }

    /**
     * Parameterised test that verifies {@link RollingCalendar#computePeriodicityType()}
     * correctly interprets various date patterns.
     */
    @ParameterizedTest(name = "Pattern \"{0}\" -> expected {1}")
    @MethodSource("providePatternToExpectedPeriodicity")
    void computePeriodicityTypeBasedOnPattern(String pattern, PeriodicityType expected) throws Exception {
        // start with an instance that has no preset pattern
        RollingCalendar rc = new RollingCalendar((String) null);
        // Set the package‑private datePattern field via reflection.
        Field patternField = RollingCalendar.class.getDeclaredField("datePattern");
        patternField.setAccessible(true);
        patternField.set(rc, pattern);
        // Invoke the public method that analyses the pattern.
        rc.computePeriodicityType();
        assertEquals(expected, rc.getPeriodicityType(), () -> "Pattern \"" + pattern + "\" should result in " + expected);
    }

    /**
     * Test that successive calls to {@code computePeriodicityType()} overwrite
     * the previously computed value.
     */
    @Test
    void periodicityUpdatesAfterSuccessiveComputeCalls() throws Exception {
        RollingCalendar rc = new RollingCalendar((String) null);
        // First pattern -> day level
        Field patternField = RollingCalendar.class.getDeclaredField("datePattern");
        patternField.setAccessible(true);
        patternField.set(rc, "yyyy-MM-dd");
        rc.computePeriodicityType();
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType(), "First compute should set TOP_OF_DAY");
        // Second pattern -> month level
        patternField.set(rc, "yyyy-MM");
        rc.computePeriodicityType();
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType(), "Second compute should overwrite with TOP_OF_MONTH");
    }
}
