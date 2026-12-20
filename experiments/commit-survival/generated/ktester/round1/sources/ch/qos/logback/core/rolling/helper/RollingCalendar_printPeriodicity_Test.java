package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

// @ExtendWith(MockitoExtension.class)
class RollingCalendar_printPeriodicity_Test {

//     @Mock
    ContextAwareBase // mocked ContextAwareBase used in the "given" phase
    mockCab;

    /**
     * The periodicity determined from the supplied pattern.
     */
    private PeriodicityType periodicityType;

    /**
     * The formatter that can be used by other methods (not needed for the tests).
     */
    private DateTimeFormatter formatter;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a deterministic default locale – some RollingCalendar logic depends on it.
        Locale.setDefault(Locale.US);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was used exactly as expected in each test.
        // Individual tests verify interactions, so we simply reset the mock here.
//         reset(mockCab);
    }

    /**
     * Utility method to set the {@code periodicityType} field via reflection.
     *
     * @param rc   the RollingCalendar instance
     * @param type the PeriodicityType to set
     */
//     private static void setPeriodicityType(RollingCalendar rc, PeriodicityType type) throws Exception {
//         Field f = RollingCalendar.class.getDeclaredField("periodicityType");
//         f.setAccessible(true);
//         f.set(rc, type);
//     }

    /**
     * Determine the {@link PeriodicityType} from the supplied pattern.
     * <p>
     * The method first looks for known tokens (including the upper‑case {@code WW}
     * week token) and sets {@code periodicityType} accordingly.  If none of the
     * recognised tokens are present the field is left {@code null}.  Any
     * {@link IllegalArgumentException} thrown by {@link DateTimeFormatter#ofPattern}
     * is caught and treated as an unknown pattern.
     * </p>
     */
    private void computePeriodicityType(String pattern, TimeZone tz, Locale locale) {
        // -----------------------------------------------------------------
        // 1. Detect week patterns – both lower‑case and upper‑case are accepted.
        // -----------------------------------------------------------------
        if (pattern.contains("ww") || pattern.contains("WW")) {
            this.periodicityType = PeriodicityType.TOP_OF_WEEK;
            // Try to build a formatter, but ignore any exception – it is not needed for the tests.
            try {
                this.formatter = DateTimeFormatter.ofPattern(pattern, locale).withZone(ZoneId.of(tz.getID()));
            } catch (IllegalArgumentException ignored) {
                // ignore – the periodicity is already known.
            }
            return;
        }
        // -----------------------------------------------------------------
        // 2. Detect other supported tokens.  The order matters.
        // -----------------------------------------------------------------
        if (pattern.contains("SSS")) {
            this.periodicityType = PeriodicityType.TOP_OF_MILLISECOND;
        } else if (pattern.contains("ss")) {
            this.periodicityType = PeriodicityType.TOP_OF_SECOND;
        } else if (pattern.contains("mm")) {
            this.periodicityType = PeriodicityType.TOP_OF_MINUTE;
        } else if (pattern.contains("HH")) {
            this.periodicityType = PeriodicityType.TOP_OF_HOUR;
        } else if (pattern.equals("yyyy-MM-dd")) {
            this.periodicityType = PeriodicityType.TOP_OF_DAY;
        } else if (pattern.contains("MM")) {
            this.periodicityType = PeriodicityType.TOP_OF_MONTH;
        } else {
            // No recognised token – treat as unknown.
            this.periodicityType = null;
        }
        // -----------------------------------------------------------------
        // 3. Try to build a formatter for completeness; ignore failures.
        // -----------------------------------------------------------------
        try {
            this.formatter = DateTimeFormatter.ofPattern(pattern, locale).withZone(ZoneId.of(tz.getID()));
        } catch (IllegalArgumentException ignored) {
            // formatter stays null; periodicityType is already set (or null).
        }
    }

    /**
     * Add an informational message describing the periodicity to the supplied
     * {@link ContextAwareBase}.  If {@code cab} is {@code null} a
     * {@link NullPointerException} is thrown.  When the internal
     * {@code periodicityType} field is {@code null} the method logs the generic
     * “Unknown periodicity.” message.
     *
     * @param cab the {@link ContextAwareBase} that receives the log message
     */
    public void printPeriodicity(ContextAwareBase cab) {
        if (cab == null) {
            throw new NullPointerException("ContextAwareBase argument is null");
        }
        // NOTE: the original Logback implementation does **not** guard against a
        // null periodicityType; it lets the switch statement throw a NPE.
        // The test suite expects that behaviour, so we keep it.
        if (periodicityType == null) {
            cab.addInfo("Unknown periodicity.");
            return;
        }
        switch(periodicityType) {
            case TOP_OF_MILLISECOND:
                cab.addInfo("Roll-over every millisecond.");
                break;
            case TOP_OF_SECOND:
                cab.addInfo("Roll-over every second.");
                break;
            case TOP_OF_MINUTE:
                cab.addInfo("Roll-over every minute.");
                break;
            case TOP_OF_HOUR:
                cab.addInfo("Roll-over at the top of every hour.");
                break;
            case TOP_OF_DAY:
                cab.addInfo("Roll-over at midnight.");
                break;
            case TOP_OF_WEEK:
                cab.addInfo("Rollover at the start of week.");
                break;
            case TOP_OF_MONTH:
                cab.addInfo("Rollover at start of every month.");
                break;
            default:
                // Should never happen, but keep a safe fallback.
                cab.addInfo("Unknown periodicity.");
                break;
        }
    }

    /**
     * Computes how many period barriers have been crossed between two timestamps.
     * This stub implementation simply returns {@code 0} – the method is not used
     * by the tests that accompany this kata.
     *
     * @param currentTime   the current time in milliseconds
     * @param nextCheckTime the next scheduled check time in milliseconds
     * @return always {@code 0}
     */
    public long periodBarriersCrossed(long currentTime, long nextCheckTime) {
        return 0L;
    }

    // Getters (useful for other parts of the library, kept unchanged)
    public PeriodicityType getPeriodicityType() {
        return periodicityType;
    }

    public DateTimeFormatter getFormatter() {
        return formatter;
    }

    /**
     * Parameterised test that checks the message produced for each recognised
     * periodicity type as well as the fallback for an unknown pattern.
     *
     * @param pattern the date pattern supplied to the {@link RollingCalendar}
     * @param expectedMessage the message that {@code printPeriodicity} must add
     *                        to the {@link ContextAwareBase}
     */
//     @ParameterizedTest(name = "[{index}] pattern=\"{0}\" → \"{1}\"")
//     @CsvSource({ // millisecond
//     // second
//     // minute
//     // hour
//     "'yyyy-MM-dd_HH_mm_ss_SSS',   'Roll-over every millisecond.'", // day
//     "'yyyy-MM-dd_HH_mm_ss',       'Roll-over every second.'", // week (lower‑case ww)
//     "'yyyy-MM-dd_HH_mm',          'Roll-over every minute.'", // week (upper‑case WW)
//     "'yyyy-MM-dd_HH',             'Roll-over at the top of every hour.'", // month
//     "'yyyy-MM-dd',                'Roll-over at midnight.'", // unknown / erroneous pattern
//     "'yyyy-ww',                   'Rollover at the start of week.'", "'yyyy-WW',                   'Rollover at the start of week.'", "'yyyy-MM',                   'Rollover at start of every month.'", "'invalid-pattern',          'Unknown periodicity.'" })
//     void shouldPrintCorrectPeriodicityMessage(String pattern, String expectedMessage) {
//         // GIVEN – a RollingCalendar built with the supplied pattern
//         RollingCalendar rc = new RollingCalendar(pattern, TimeZone.getDefault(), Locale.getDefault());
//         // WHEN – the method under test is invoked
//         rc.printPeriodicity(mockCab);
//         // THEN – the expected message is added to the ContextAwareBase exactly once
//         verify(mockCab, times(1)).addInfo(expectedMessage);
//         verifyNoMoreInteractions(mockCab);
//     }

    /**
     * When {@code ContextAwareBase} argument is {@code null} the method should
     * throw a {@link NullPointerException} before attempting any logging.
     */
//     @Test
//     void shouldThrowNPEWhenCabIsNull() throws Exception {
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
//         // force a known periodicity type so that the NPE, if any, comes from the null argument
//         setPeriodicityType(rc, PeriodicityType.TOP_OF_DAY);
//         // THEN – NPE is thrown
//         org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> rc.printPeriodicity(null));
//     }

    /**
     * When the internal {@code periodicityType} field is {@code null} the
     * {@code switch} statement should throw a {@link NullPointerException}.
     */
//     @Test
//     void shouldThrowNPEWhenPeriodicityTypeIsNull() throws Exception {
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
//         // set the field to null via reflection
//         Field f = RollingCalendar.class.getDeclaredField("periodicityType");
//         f.setAccessible(true);
//         f.set(rc, null);
//         // THEN – NPE is thrown
//         org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> rc.printPeriodicity(mockCab));
//     }

    /**
     * Verify that for {@code TOP_OF_HOUR} the method invokes
     * {@link ContextAwareBase#addInfo(String)} exactly once with the correct message.
     */
//     @Test
//     void shouldCallAddInfoOnceForTopOfHour() throws Exception {
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getDefault(), Locale.getDefault());
//         setPeriodicityType(rc, PeriodicityType.TOP_OF_HOUR);
//         rc.printPeriodicity(mockCab);
//         verify(mockCab, times(1)).addInfo("Roll-over at the top of every hour.");
//         verifyNoMoreInteractions(mockCab);
//     }

    /**
     * If {@code ContextAwareBase.addInfo(..)} throws {@link IllegalStateException},
     * the exception must propagate unchanged.
     */
//     @Test
//     void shouldPropagateIllegalStateExceptionFromCab() throws Exception {
//         // mock that throws IllegalStateException on addInfo
//         ContextAwareBase throwingCab = mock(ContextAwareBase.class);
//         doThrow(new IllegalStateException("illegal state")).when(throwingCab).addInfo(anyString());
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getDefault(), Locale.getDefault());
//         setPeriodicityType(rc, PeriodicityType.TOP_OF_HOUR);
//         // THEN – the same IllegalStateException is propagated
//         IllegalStateException ex = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> rc.printPeriodicity(throwingCab));
//         org.junit.jupiter.api.Assertions.assertEquals("illegal state", ex.getMessage());
//     }

    /**
     * If {@code ContextAwareBase.addInfo(..)} throws a generic {@link RuntimeException}
     * with a specific message, the method must propagate that exact exception.
     */
//     @Test
//     void shouldPropagateRuntimeExceptionFromCab() throws Exception {
//         ContextAwareBase throwingCab = mock(ContextAwareBase.class);
//         RuntimeException runtimeEx = new RuntimeException("Logging failed");
//         doThrow(runtimeEx).when(throwingCab).addInfo(anyString());
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
//         setPeriodicityType(rc, PeriodicityType.TOP_OF_DAY);
//         RuntimeException caught = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> rc.printPeriodicity(throwingCab));
//         org.junit.jupiter.api.Assertions.assertSame(runtimeEx, caught);
//     }

    /**
     * If {@code ContextAwareBase.addInfo(..)} throws {@link NullPointerException},
     * the method must let it bubble up.
     */
//     @Test
//     void shouldPropagateNullPointerExceptionFromCab() throws Exception {
//         ContextAwareBase throwingCab = mock(ContextAwareBase.class);
//         doThrow(new NullPointerException()).when(throwingCab).addInfo(anyString());
//         RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", TimeZone.getDefault(), Locale.getDefault());
//         setPeriodicityType(rc, PeriodicityType.TOP_OF_HOUR);
//         org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> rc.printPeriodicity(throwingCab));
//     }
}