package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_Test {

    // -----------------------------------------------------------------------
    private TimeBasedArchiveRemover remover;

    @Mock
    private Context // needed for FileNamePattern ctor
    contextMock;

    // can be a mock – its internals are not used here
    private FileNamePattern fileNamePatternMock;

    // spy so we can stub periodBarriersCrossed
    private RollingCalendar rollingCalendarSpy;

    @BeforeEach
    void setupBeforeEach() {
        // initialise Mockito annotations (for @Mock fields)
        MockitoAnnotations.openMocks(this);
        // mock FileNamePattern – the constructor of TimeBasedArchiveRemover only stores it
        fileNamePatternMock = mock(FileNamePattern.class);
        // create a real RollingCalendar and then spy it (the pattern string is irrelevant for the tests)
        RollingCalendar realRc = new RollingCalendar("yyyy-MM-dd");
        rollingCalendarSpy = spy(realRc);
        // instantiate the class under test with a non‑null RollingCalendar
        remover = new TimeBasedArchiveRemover(fileNamePatternMock, rollingCalendarSpy);
        // at this point remover.lastHeartBeat == TimeBasedArchiveRemover.UNINITIALIZED
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – helps GC in large test suites
        remover = null;
        rollingCalendarSpy = null;
        fileNamePatternMock = null;
    }

    /**
     * Provides test data for the four groups that exercise the normal logic
     * (first call with/without capping, subsequent call with zero/non‑zero periods).
     */
    private static Stream<Arguments> provideNormalCases() {
        // 2021‑06‑01 00:00:00 UTC (arbitrary)
        long now = 1_622_505_600_000L;
        // 2021‑06‑02 00:00:00 UTC
        long laterNow = 1_622_592_000_000L;
        return Stream.of(// Uninitialized lastHeartBeat – periods within limit
        arguments("Uninitialized within limit", TimeBasedArchiveRemover.UNINITIALIZED, now, // mocked barriers crossed
        5L, 5), // Uninitialized lastHeartBeat – periods exceed max (MAX_VALUE_FOR_INACTIVITY_PERIODS = 336)
        arguments("Uninitialized exceeds max", TimeBasedArchiveRemover.UNINITIALIZED, now, 500L, TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS), // Initialized lastHeartBeat – zero periods
        arguments("Initialized zero periods", // same as now
        1_622_505_600_000L, now, 0L, 0), // Initialized lastHeartBeat – non‑zero periods
        arguments("Initialized non‑zero periods", // earlier timestamp
        1_622_505_600_000L, laterNow, 12L, 12));
    }

    @Test
    void computeElapsedPeriodsSinceLastClean_firstCall_returnsBarriersCrossedWhenBelowMax() {
        // given
        // arbitrary epoch millis
        long now = 1_600_000_000_000L;
        long tolerance = TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
        when(rollingCalendarSpy.periodBarriersCrossed(now, now + tolerance)).thenReturn(20L);
        // when
        int periods = remover.computeElapsedPeriodsSinceLastClean(now);
        // then
        assertEquals(20, periods, "When the first clean runs and the barrier count is below the max, the exact value should be returned");
    }

    @Test
    void computeElapsedPeriodsSinceLastClean_firstCall_capsToMaximumWhenBarrierExceedsMax() {
        // given
        long now = 1_600_000_000_000L;
        long tolerance = TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
        // request a value larger than the defined maximum
        when(rollingCalendarSpy.periodBarriersCrossed(now, now + tolerance)).thenReturn(500L);
        // when
        int periods = remover.computeElapsedPeriodsSinceLastClean(now);
        // then
        assertEquals(TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS, periods, "The result must be capped at MAX_VALUE_FOR_INACTIVITY_PERIODS");
    }

    @Test
    void computeElapsedPeriodsSinceLastClean_subsequentCall_usesLastHeartBeat() {
        // given
        long previousHeartBeat = 1_000L;
        long now = 2_000L;
        // manually set the protected field (allowed because the test resides in the same package)
        remover.lastHeartBeat = previousHeartBeat;
        when(rollingCalendarSpy.periodBarriersCrossed(previousHeartBeat, now)).thenReturn(5L);
        // when
        int periods = remover.computeElapsedPeriodsSinceLastClean(now);
        // then
        assertEquals(5, periods, "When not the first call, the method should use the stored lastHeartBeat value");
    }

    @Test
    void computeElapsedPeriodsSinceLastClean_subsequentCall_returnsZeroWhenNoBarrierCrossed() {
        // given
        long previousHeartBeat = 1_500L;
        // same instant → zero periods
        long now = 1_500L;
        remover.lastHeartBeat = previousHeartBeat;
        when(rollingCalendarSpy.periodBarriersCrossed(previousHeartBeat, now)).thenReturn(0L);
        // when
        int periods = remover.computeElapsedPeriodsSinceLastClean(now);
        // then
        assertEquals(0, periods, "A zero return from periodBarriersCrossed should be propagated unchanged");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalCases")
    void computeElapsedPeriodsSinceLastClean_variousScenarios(String description, long presetLastHeartBeat, long nowInMillis, long mockedBarriers, int expectedResult) {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Set the internal lastHeartBeat to the desired state.
        remover.lastHeartBeat = presetLastHeartBeat;
        // Determine which call to stub based on the state of lastHeartBeat.
        if (presetLastHeartBeat == TimeBasedArchiveRemover.UNINITIALIZED) {
            long tolerance = TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
            when(rollingCalendarSpy.periodBarriersCrossed(nowInMillis, nowInMillis + tolerance)).thenReturn(mockedBarriers);
        } else {
            when(rollingCalendarSpy.periodBarriersCrossed(presetLastHeartBeat, nowInMillis)).thenReturn(mockedBarriers);
        }
        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        int actual = remover.computeElapsedPeriodsSinceLastClean(nowInMillis);
        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        assertEquals(expectedResult, actual, () -> "Scenario '" + description + "' produced an unexpected period count");
    }

    @Test
    void computeElapsedPeriodsSinceLastClean_nullRollingCalendar_throwsNPE() {
        // given: construct a remover with a null RollingCalendar
        TimeBasedArchiveRemover removerWithNullRc = new TimeBasedArchiveRemover(fileNamePatternMock, null);
        long now = 1_622_505_600_000L;
        // when / then: invoking the method should throw NullPointerException
        assertThrows(NullPointerException.class, () -> removerWithNullRc.computeElapsedPeriodsSinceLastClean(now), "When rc is null, computeElapsedPeriodsSinceLastClean must throw NPE");
    }
}
