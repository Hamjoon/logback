package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_computePeriodicityType_Test {

    private static Locale originalDefaultLocale;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original default locale and enforce en‑US for deterministic results
        originalDefaultLocale = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("en-US"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original locale
        Locale.setDefault(originalDefaultLocale);
    }

    @Test
    void computePeriodicityType_topOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.computePeriodicityType(), "Pattern with seconds should resolve to TOP_OF_SECOND");
    }

    @Test
    void computePeriodicityType_topOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.computePeriodicityType(), "Pattern with minutes should resolve to TOP_OF_MINUTE");
    }

    @Test
    void computePeriodicityType_topOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.computePeriodicityType(), "Pattern with hour should resolve to TOP_OF_HOUR");
    }

    @Test
    void computePeriodicityType_topOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.computePeriodicityType(), "Pattern with day should resolve to TOP_OF_DAY");
    }

    @Test
    void computePeriodicityType_topOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.computePeriodicityType(), "Pattern with month should resolve to TOP_OF_MONTH");
    }

    @Test
    void computePeriodicityType_topOfWeek_usingLowercaseWw() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.computePeriodicityType(), "Pattern with week (ww) should resolve to TOP_OF_WEEK");
    }

    @Test
    void computePeriodicityType_topOfWeek_usingUppercaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-W");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.computePeriodicityType(), "Pattern with week (W) should resolve to TOP_OF_WEEK");
    }

    @Test
    void computePeriodicityType_erroneousWhenPatternIsNull() {
        // When datePattern is null the method should skip the detection loop and
        // directly return ERRONEOUS.
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.computePeriodicityType(), "Null pattern must yield ERRONEOUS periodicity");
    }

    @Test
    void computePeriodicityType_erroneousWhenPatternNeverChanges() {
        // A constant literal never varies across periods, therefore the method cannot
        // detect a change and must return ERRONEOUS.
        RollingCalendar rc = new RollingCalendar("'constant'");
        assertEquals(PeriodicityType.ERRONEOUS, rc.computePeriodicityType(), "A constant pattern must yield ERRONEOUS periodicity");
    }

    @Test
    void computePeriodicityType_isConsistentWithGetter() {
        // The constructor already calls computePeriodicityType() and stores the
        // result. This test ensures that invoking the method later yields the
        // same value.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss");
        PeriodicityType fromMethod = rc.computePeriodicityType();
        PeriodicityType fromGetter = rc.getPeriodicityType();
        assertEquals(fromGetter, fromMethod, "Direct call to computePeriodicityType() should match the value returned by getPeriodicityType()");
    }

    /**
     * An illegal pattern string causes {@link java.time.format.DateTimeFormatter#ofPattern(String)}
     * to throw {@link IllegalArgumentException}. The method does not catch this
     * exception, so it should propagate to the caller.
     */
    @Test
    void computePeriodicityType_illegalPatternThrowsException() {
        RollingCalendar rc = new RollingCalendar("yyyy-??-dd");
        assertThrows(IllegalArgumentException.class, rc::computePeriodicityType, "An illegal date pattern must cause IllegalArgumentException to be thrown");
    }
}
