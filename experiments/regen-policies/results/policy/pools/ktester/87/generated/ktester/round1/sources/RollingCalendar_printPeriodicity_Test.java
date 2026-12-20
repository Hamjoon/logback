package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.params.provider.EnumSource;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_printPeriodicity_Test {

    @Mock
    private ch.qos.logback.core.spi.ContextAwareBase mockCab;

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the default locale does not interfere with week‑based calculations.
        Locale.setDefault(Locale.US);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was used only for the expected call(s).
        verifyNoMoreInteractions(mockCab);
    }

    /* --------------------------------------------------------------
     *  Helper methods for reflection access.
     * -------------------------------------------------------------- */
    private static void setPeriodicityType(RollingCalendar rc, PeriodicityType type) throws Exception {
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, type);
    }

    private static PeriodicityType getPeriodicityType(RollingCalendar rc) throws Exception {
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        return (PeriodicityType) f.get(rc);
    }

    /**
     * Returns the exact message that {@link RollingCalendar#printPeriodicity}
     * should forward for a given {@link PeriodicityType}.
     */
    private static String expectedMessageFor(PeriodicityType type) {
        switch(type) {
            case TOP_OF_MILLISECOND:
                return "Roll-over every millisecond.";
            case TOP_OF_SECOND:
                return "Roll-over every second.";
            case TOP_OF_MINUTE:
                return "Roll-over every minute.";
            case TOP_OF_HOUR:
                return "Roll-over at the top of every hour.";
            case HALF_DAY:
                return "Roll-over at midday and midnight.";
            case TOP_OF_DAY:
                return "Roll-over at midnight.";
            case TOP_OF_WEEK:
                return "Rollover at the start of week.";
            case TOP_OF_MONTH:
                return "Rollover at start of every month.";
            default:
                // ERRONEOUS or any future value
                return "Unknown periodicity.";
        }
    }

    /**
     * Parameterised test that checks the message emitted for each recognised
     * {@link PeriodicityType}.
     *
     * The first column is a date pattern that forces a particular periodicity.
     * The second column is the exact message that {@code printPeriodicity}
     * should forward to {@code ContextAwareBase#addInfo}.
     */
    @ParameterizedTest
    @CsvSource({ // millisecond – pattern with milliseconds
    "'yyyy-MM-dd_HH_mm_ss_SSS',   'Roll-over every millisecond.'", // second
    "'yyyy-MM-dd_HH_mm_ss',       'Roll-over every second.'", // minute
    "'yyyy-MM-dd_HH_mm',          'Roll-over every minute.'", // hour (both 24‑hour and 12‑hour tokens)
    "'yyyy-MM-dd_HH',             'Roll-over at the top of every hour.'", "'yyyy-MM-dd_hh',             'Roll-over at the top of every hour.'", // half‑day (midday & midnight) – using AM/PM marker forces HALF_DAY
    "'yyyy-MM-dd_a',              'Roll-over at midday and midnight.'", // day
    "'yyyy-MM-dd',                'Roll-over at midnight.'", // week – ISO week number (lower‑case w) and week of month (upper‑case W)
    "'yyyy-ww',                   'Rollover at the start of week.'", "'yyyy-W',                    'Rollover at the start of week.'", // month
    "'yyyy-MM',                   'Rollover at start of every month.'" })
    void shouldLogCorrectMessageForPeriodicity(String pattern, String expectedMessage) {
        // The constructor computes the periodicity based on the supplied pattern.
        RollingCalendar rc = new RollingCalendar(pattern, TimeZone.getDefault(), Locale.getDefault());
        // Act
        rc.printPeriodicity(mockCab);
        // Assert – exactly one call with the expected message.
        verify(mockCab).addInfo(expectedMessage);
    }

    /* --------------------------------------------------------------
     *  Parameterised test that iterates over every PeriodicityType enum.
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @EnumSource(PeriodicityType.class)
    void shouldLogMessageForEveryPeriodicityType(PeriodicityType type) throws Exception {
        // Arrange: create a RollingCalendar with any constructor (pattern is irrelevant)
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        // Force the internal field to the enum value under test
        setPeriodicityType(rc, type);
        // Act
        rc.printPeriodicity(mockCab);
        // Assert – the message matches the enum
        String expected = expectedMessageFor(type);
        verify(mockCab).addInfo(expected);
    }

    /* --------------------------------------------------------------
     *  Null ContextAwareBase – expect NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenContextAwareBaseIsNull() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        // Use a valid periodicity to ensure the NPE is caused by the null argument
        setPeriodicityType(rc, PeriodicityType.TOP_OF_DAY);
        assertThrows(NullPointerException.class, () -> rc.printPeriodicity(null));
    }

    /* --------------------------------------------------------------
     *  Exception propagation from ContextAwareBase#addInfo.
     * -------------------------------------------------------------- */
    @Test
    void shouldPropagateRuntimeExceptionFromContextAwareBase() throws Exception {
        // Create a mock that throws when addInfo is called
        ContextAwareBase throwingCab = mock(ContextAwareBase.class);
        doThrow(new RuntimeException("boom")).when(throwingCab).addInfo(anyString());
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        setPeriodicityType(rc, PeriodicityType.TOP_OF_MINUTE);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> rc.printPeriodicity(throwingCab));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Verify exactly one invocation of addInfo.
     * -------------------------------------------------------------- */
    @Test
    void shouldInvokeAddInfoExactlyOnce() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        setPeriodicityType(rc, PeriodicityType.TOP_OF_DAY);
        rc.printPeriodicity(mockCab);
        // Verify single call with the correct message
        verify(mockCab, times(1)).addInfo("Roll-over at midnight.");
    }

    /* --------------------------------------------------------------
     *  Ensure printPeriodicity does not modify periodicityType.
     * -------------------------------------------------------------- */
    @Test
    void shouldNotChangePeriodicityTypeAfterPrinting() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        setPeriodicityType(rc, PeriodicityType.TOP_OF_WEEK);
        rc.printPeriodicity(mockCab);
        // The field must still be TOP_OF_WEEK
        assertEquals(PeriodicityType.TOP_OF_WEEK, getPeriodicityType(rc));
    }

    /* --------------------------------------------------------------
     *  Null periodicityType – switch should throw NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenPeriodicityTypeIsNull() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        // Force the internal field to null
        setPeriodicityType(rc, null);
        assertThrows(NullPointerException.class, () -> rc.printPeriodicity(mockCab));
    }
}
