package ch.qos.logback.core.rolling.helper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_printPeriodicity_Test {

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure deterministic locale for any internal date‑pattern parsing (if used internally)
        Locale.setDefault(Locale.US);
    }

    // -----------------------------------------------------------------------
    private static void setPeriodicity(RollingCalendar rc, PeriodicityType pt) {
        try {
            Field ptField = RollingCalendar.class.getDeclaredField("periodicityType");
            ptField.setAccessible(true);
            ptField.set(rc, pt);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * For each date pattern we expect a specific message to be logged via
     * {@code ContextAwareBase.addInfo(..)}.
     */
    @ParameterizedTest
    @CsvSource({ // pattern                               , expected message
    "'yyyy-MM-dd_HH_mm_ss_SSS'               , 'Roll-over every millisecond.'", "'yyyy-MM-dd_HH_mm_ss'                    , 'Roll-over every second.'", "'yyyy-MM-dd_HH_mm'                       , 'Roll-over every minute.'", "'yyyy-MM-dd_HH'                          , 'Roll-over at the top of every hour.'", "'yyyy-MM-dd'                             , 'Roll-over at midnight.'", "'yyyy-MM'                                , 'Rollover at start of every month.'", "'yyyy-ww'                                , 'Rollover at the start of week.'", "'yyyy-W'                                 , 'Rollover at the start of week.'", "'invalid-pattern'                       , 'Unknown periodicity.'" })
    void testPrintPeriodicity(String pattern, String expectedMessage) {
        // Arrange: create a RollingCalendar with the supplied pattern
        RollingCalendar rc = new RollingCalendar(pattern, TimeZone.getTimeZone("GMT"), Locale.US);
        // Mock the ContextAwareBase that will receive the info message
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        // Act: invoke the method under test
        rc.printPeriodicity(mockCab);
        // Assert: verify that exactly the expected message was added
        verify(mockCab, times(1)).addInfo(expectedMessage);
        // No other interactions should happen
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * Parameterised test that verifies the message logged for each {@link PeriodicityType}.
     *
     * The test creates a fresh {@link RollingCalendar}, forces the internal
     * {@code periodicityType} field to the enum value supplied by the CSV row,
     * invokes {@code printPeriodicity(..)} and checks the exact message.
     */
    @ParameterizedTest
    @CsvSource({ // enum name                , expected message
    "TOP_OF_MILLISECOND      , 'Roll-over every millisecond.'", "TOP_OF_SECOND           , 'Roll-over every second.'", "TOP_OF_MINUTE           , 'Roll-over every minute.'", "TOP_OF_HOUR             , 'Roll-over at the top of every hour.'", "HALF_DAY                , 'Roll-over at midday and midnight.'", "TOP_OF_DAY              , 'Roll-over at midnight.'", "TOP_OF_WEEK             , 'Rollover at the start of week.'", "TOP_OF_MONTH            , 'Rollover at start of every month.'", "ERRONEOUS               , 'Unknown periodicity.'" })
    void testPrintPeriodicity_PeriodicityTypes(String enumName, String expectedMessage) throws Exception {
        // Arrange ------------------------------------------------------------
        // Use a harmless pattern; the actual pattern does not matter because we
        // will overwrite the periodicityType field directly.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Force the internal periodicityType field to the desired enum value
        Field ptField = RollingCalendar.class.getDeclaredField("periodicityType");
        ptField.setAccessible(true);
        PeriodicityType pt = PeriodicityType.valueOf(enumName);
        ptField.set(rc, pt);
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        // Act -----------------------------------------------------------------
        rc.printPeriodicity(mockCab);
        // Assert --------------------------------------------------------------
        verify(mockCab, times(1)).addInfo(expectedMessage);
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * When {@code ContextAwareBase} is {@code null} the method should throw a
     * {@link NullPointerException}. The implementation directly invokes
     * {@code cab.addInfo(..)} without a null‑check.
     */
    @Test
    void testPrintPeriodicity_NullCab() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // The periodicity does not matter – we set a valid one to avoid a
        // different NPE from the switch.
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        assertThrows(NullPointerException.class, () -> rc.printPeriodicity(null), "Expected NullPointerException when ContextAwareBase is null");
    }

    /**
     * When the internal {@code periodicityType} field is {@code null},
     * the {@code switch} statement will throw a {@link NullPointerException}.
     */
    @Test
    void testPrintPeriodicity_NullPeriodicityType() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Set the field to null via reflection
        Field ptField = RollingCalendar.class.getDeclaredField("periodicityType");
        ptField.setAccessible(true);
        ptField.set(rc, null);
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        assertThrows(NullPointerException.class, () -> rc.printPeriodicity(mockCab), "Expected NullPointerException when periodicityType is null");
    }

    /**
     * Verify that for a valid periodicity the method calls {@code addInfo}
     * exactly once with the correct message.
     */
    @Test
    void testPrintPeriodicity_CallCount() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // expected message: "Roll-over at midnight."
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        rc.printPeriodicity(mockCab);
        verify(mockCab, times(1)).addInfo("Roll-over at midnight.");
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * Ensure that unchecked exceptions thrown by {@code ContextAwareBase.addInfo}
     * are propagated unchanged.
     */
    @Test
    void testPrintPeriodicity_CabAddInfoThrowsIllegalStateException() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        setPeriodicity(rc, PeriodicityType.TOP_OF_HOUR);
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        doThrow(new IllegalStateException("boom")).when(mockCab).addInfo(anyString());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> rc.printPeriodicity(mockCab));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Same as above but with a {@link NullPointerException}.
     */
    @Test
    void testPrintPeriodicity_CabAddInfoThrowsNullPointerException() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        setPeriodicity(rc, PeriodicityType.TOP_OF_HOUR);
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        doThrow(new NullPointerException("null")).when(mockCab).addInfo(anyString());
        NullPointerException ex = assertThrows(NullPointerException.class, () -> rc.printPeriodicity(mockCab));
        assertEquals("null", ex.getMessage());
    }
}
