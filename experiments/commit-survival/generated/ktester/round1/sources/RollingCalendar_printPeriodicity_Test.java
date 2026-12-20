package ch.qos.logback.core.rolling.helper;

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
import ch.qos.logback.core.spi.ContextAwareBase;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_printPeriodicity_Test {

    @Mock
    ContextAwareBase // mocked ContextAwareBase used in the "given" phase
    mockCab;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a deterministic default locale – some RollingCalendar logic depends on it.
        Locale.setDefault(Locale.US);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was used exactly as expected in each test.
        // Individual tests verify interactions, so we simply reset the mock here.
        reset(mockCab);
    }

    /**
     * Utility method to set the {@code periodicityType} field via reflection.
     *
     * @param rc   the RollingCalendar instance
     * @param type the PeriodicityType to set
     */
    private static void setPeriodicityType(RollingCalendar rc, PeriodicityType type) throws Exception {
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, type);
    }

    /**
     * Parameterised test that checks the message produced for each recognised
     * periodicity type as well as the fallback for an unknown pattern.
     *
     * @param pattern the date pattern supplied to the {@link RollingCalendar}
     * @param expectedMessage the message that {@code printPeriodicity} must add
     *                        to the {@link ContextAwareBase}
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\" → \"{1}\"")
    @CsvSource({ // millisecond
    "'yyyy-MM-dd_HH_mm_ss_SSS',   'Roll-over every millisecond.'", // second
    "'yyyy-MM-dd_HH_mm_ss',       'Roll-over every second.'", // minute
    "'yyyy-MM-dd_HH_mm',          'Roll-over every minute.'", // hour
    "'yyyy-MM-dd_HH',             'Roll-over at the top of every hour.'", // day
    "'yyyy-MM-dd',                'Roll-over at midnight.'", // week (lower‑case ww)
    "'yyyy-ww',                   'Rollover at the start of week.'", // week (upper‑case WW)
    "'yyyy-WW',                   'Rollover at the start of week.'", // month
    "'yyyy-MM',                   'Rollover at start of every month.'", // unknown / erroneous pattern
    "'invalid-pattern',          'Unknown periodicity.'" })
    void shouldPrintCorrectPeriodicityMessage(String pattern, String expectedMessage) {
        // GIVEN – a RollingCalendar built with the supplied pattern
        RollingCalendar rc = new RollingCalendar(pattern, TimeZone.getDefault(), Locale.getDefault());
        // WHEN – the method under test is invoked
        rc.printPeriodicity(mockCab);
        // THEN – the expected message is added to the ContextAwareBase exactly once
        verify(mockCab, times(1)).addInfo(expectedMessage);
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * When {@code ContextAwareBase} argument is {@code null} the method should
     * throw a {@link NullPointerException} before attempting any logging.
     */
    @Test
    void shouldThrowNPEWhenCabIsNull() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        // force a known periodicity type so that the NPE, if any, comes from the null argument
        setPeriodicityType(rc, PeriodicityType.TOP_OF_DAY);
        // THEN – NPE is thrown
        org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> rc.printPeriodicity(null));
    }

    /**
     * When the internal {@code periodicityType} field is {@code null} the
     * {@code switch} statement should throw a {@link NullPointerException}.
     */
    @Test
    void shouldThrowNPEWhenPeriodicityTypeIsNull() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        // set the field to null via reflection
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, null);
        // THEN – NPE is thrown
        org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> rc.printPeriodicity(mockCab));
    }

    /**
     * Verify that for {@code TOP_OF_HOUR} the method invokes
     * {@link ContextAwareBase#addInfo(String)} exactly once with the correct message.
     */
    @Test
    void shouldCallAddInfoOnceForTopOfHour() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getDefault(), Locale.getDefault());
        setPeriodicityType(rc, PeriodicityType.TOP_OF_HOUR);
        rc.printPeriodicity(mockCab);
        verify(mockCab, times(1)).addInfo("Roll-over at the top of every hour.");
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * If {@code ContextAwareBase.addInfo(..)} throws {@link IllegalStateException},
     * the exception must propagate unchanged.
     */
    @Test
    void shouldPropagateIllegalStateExceptionFromCab() throws Exception {
        // mock that throws IllegalStateException on addInfo
        ContextAwareBase throwingCab = mock(ContextAwareBase.class);
        doThrow(new IllegalStateException("illegal state")).when(throwingCab).addInfo(anyString());
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getDefault(), Locale.getDefault());
        setPeriodicityType(rc, PeriodicityType.TOP_OF_HOUR);
        // THEN – the same IllegalStateException is propagated
        IllegalStateException ex = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> rc.printPeriodicity(throwingCab));
        org.junit.jupiter.api.Assertions.assertEquals("illegal state", ex.getMessage());
    }

    /**
     * If {@code ContextAwareBase.addInfo(..)} throws a generic {@link RuntimeException}
     * with a specific message, the method must propagate that exact exception.
     */
    @Test
    void shouldPropagateRuntimeExceptionFromCab() throws Exception {
        ContextAwareBase throwingCab = mock(ContextAwareBase.class);
        RuntimeException runtimeEx = new RuntimeException("Logging failed");
        doThrow(runtimeEx).when(throwingCab).addInfo(anyString());
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        setPeriodicityType(rc, PeriodicityType.TOP_OF_DAY);
        RuntimeException caught = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> rc.printPeriodicity(throwingCab));
        org.junit.jupiter.api.Assertions.assertSame(runtimeEx, caught);
    }

    /**
     * If {@code ContextAwareBase.addInfo(..)} throws {@link NullPointerException},
     * the method must let it bubble up.
     */
    @Test
    void shouldPropagateNullPointerExceptionFromCab() throws Exception {
        ContextAwareBase throwingCab = mock(ContextAwareBase.class);
        doThrow(new NullPointerException()).when(throwingCab).addInfo(anyString());
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getDefault(), Locale.getDefault());
        setPeriodicityType(rc, PeriodicityType.TOP_OF_HOUR);
        org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> rc.printPeriodicity(throwingCab));
    }
}
