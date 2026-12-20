package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_Test {

    // Mocks for the dependencies required by TimeBasedArchiveRemover
    @Mock
    FileNamePattern fileNamePatternMock;

    @Mock
    RollingCalendar rollingCalendarMock;

    // Instance under test – a tiny subclass that forces the parent‑clean flag to false
    TimeBasedArchiveRemover remover;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance but override the method that inspects the pattern.
        remover = new TimeBasedArchiveRemover(fileNamePatternMock, rollingCalendarMock) {

            @Override
            boolean computeParentCleaningFlag(FileNamePattern fileNamePattern) {
                // For the purpose of these unit tests we do not need parent‑clean logic.
                return false;
            }
        };
        // Ensure a clean state before each test
        remover.lastHeartBeat = TimeBasedArchiveRemover.UNINITIALIZED;
        remover.callCount = 0;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks so that interactions from one test do not affect another
        clearInvocations(rollingCalendarMock, fileNamePatternMock);
    }

    /**
     * Parameter provider for first‑cleanup scenarios where {@code lastHeartBeat} is UNINITIALIZED.
     */
    private static Stream<Arguments> firstCleanupProvider() {
        return Stream.of(// first cleanup – zero periods
        Arguments.of(1000L, 0L, "zero periods should be returned unchanged"), // first cleanup – exactly at max inactivity limit
        Arguments.of(123_456_789L, (long) TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS, "exactly MAX_VALUE_FOR_INACTIVITY_PERIODS must be returned"), // first cleanup – negative periods
        Arguments.of(5_000L, -7L, "negative periods are propagated"));
    }

    /**
     * Parameter provider for subsequent‑cleanup scenarios where {@code lastHeartBeat} is already set.
     */
    private static Stream<Arguments> subsequentCleanupProvider() {
        return Stream.of(// subsequent cleanup – negative periods
        Arguments.of(6_000L, 8_000L, -3L, "negative periods should be propagated"), // subsequent cleanup – periods exceed max inactivity cap but are NOT limited
        Arguments.of(10_000L, 15_000L, 500L, "value exceeding cap must be returned unchanged"), // subsequent cleanup – periods larger than Integer.MAX_VALUE (mock returns MAX_VALUE)
        Arguments.of(20_000L, 25_000L, (long) Integer.MAX_VALUE, "Integer.MAX_VALUE should be returned unchanged"));
    }

    /**
     * Helper to create a remover instance with a {@code null} RollingCalendar via reflection.
     */
    private TimeBasedArchiveRemover createRemoverWithNullRc() throws Exception {
        // Use the same subclass as in @BeforeEach but pass null to the super‑constructor.
        TimeBasedArchiveRemover r = new TimeBasedArchiveRemover(fileNamePatternMock, null) {

            @Override
            boolean computeParentCleaningFlag(FileNamePattern fileNamePattern) {
                return false;
            }
        };
        // The field is final, but reflection can still modify it for testing purposes.
        java.lang.reflect.Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(r, null);
        return r;
    }

    @Test
    void whenLastHeartBeatUninitialized_returnsBarriersCrossedAndIsCapped() {
        // GIVEN
        // arbitrary epoch millis
        long now = 1_600_000_000_000L;
        // Simulate a very large number of periods to trigger the cap
        long hugePeriodCount = TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS + 100L;
        when(rollingCalendarMock.periodBarriersCrossed(eq(now), anyLong())).thenReturn(hugePeriodCount);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS, result, "Result should be capped to MAX_VALUE_FOR_INACTIVITY_PERIODS");
        // Verify that the second argument passed to periodBarriersCrossed is now + tolerance
        long expectedSecondArg = now + TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
        verify(rollingCalendarMock, times(1)).periodBarriersCrossed(eq(now), eq(expectedSecondArg));
    }

    @Test
    void whenLastHeartBeatUninitialized_returnsActualBarriersCrossedIfBelowCap() {
        // GIVEN
        long now = 1_600_000_000_000L;
        // less than the cap
        long periodCount = 7L;
        when(rollingCalendarMock.periodBarriersCrossed(eq(now), anyLong())).thenReturn(periodCount);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals((int) periodCount, result);
        long expectedSecondArg = now + TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
        verify(rollingCalendarMock).periodBarriersCrossed(eq(now), eq(expectedSecondArg));
    }

    @Test
    void whenLastHeartBeatInitialized_usesLastHeartBeatAsStart() {
        // GIVEN
        long now = 1_600_000_000_000L;
        long previousHeartBeat = 1_599_999_000_000L;
        remover.lastHeartBeat = previousHeartBeat;
        long periodCount = 3L;
        when(rollingCalendarMock.periodBarriersCrossed(previousHeartBeat, now)).thenReturn(periodCount);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals((int) periodCount, result);
        verify(rollingCalendarMock).periodBarriersCrossed(previousHeartBeat, now);
    }

    @Test
    void whenLastHeartBeatInitialized_andZeroPeriodsElapsed_returnsZero() {
        // GIVEN
        long now = 1_600_000_000_000L;
        long previousHeartBeat = 1_599_999_500_000L;
        remover.lastHeartBeat = previousHeartBeat;
        when(rollingCalendarMock.periodBarriersCrossed(previousHeartBeat, now)).thenReturn(0L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(0, result);
        verify(rollingCalendarMock).periodBarriersCrossed(previousHeartBeat, now);
    }

    @ParameterizedTest(name = "[{index}] now={0}, mockedReturn={1} => {2}")
    @MethodSource("firstCleanupProvider")
    void firstCleanupVariousScenarios(long nowInMillis, long mockedReturn, String description) {
        // GIVEN
        when(rollingCalendarMock.periodBarriersCrossed(eq(nowInMillis), anyLong())).thenReturn(mockedReturn);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(nowInMillis);
        // THEN
        assertEquals((int) mockedReturn, result, description);
        long expectedSecondArg = nowInMillis + TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
        verify(rollingCalendarMock).periodBarriersCrossed(eq(nowInMillis), eq(expectedSecondArg));
    }

    @ParameterizedTest(name = "[{index}] lastHB={0}, now={1}, mockedReturn={2} => {3}")
    @MethodSource("subsequentCleanupProvider")
    void subsequentCleanupVariousScenarios(long lastHeartBeat, long nowInMillis, long mockedReturn, String description) {
        // GIVEN
        remover.lastHeartBeat = lastHeartBeat;
        when(rollingCalendarMock.periodBarriersCrossed(lastHeartBeat, nowInMillis)).thenReturn(mockedReturn);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(nowInMillis);
        // THEN
        assertEquals((int) mockedReturn, result, description);
        verify(rollingCalendarMock).periodBarriersCrossed(lastHeartBeat, nowInMillis);
    }

    @Test
    void whenRollingCalendarIsNull_andFirstCleanup_throwsNullPointerException() throws Exception {
        // GIVEN
        TimeBasedArchiveRemover nullRcRemover = createRemoverWithNullRc();
        long now = 1_000L;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullRcRemover.computeElapsedPeriodsSinceLastClean(now), "Calling with a null RollingCalendar should throw NPE on first cleanup");
    }

    @Test
    void whenRollingCalendarIsNull_andSubsequentCleanup_throwsNullPointerException() throws Exception {
        // GIVEN
        TimeBasedArchiveRemover nullRcRemover = createRemoverWithNullRc();
        // Simulate that a previous heartbeat has been recorded
        java.lang.reflect.Field hbField = TimeBasedArchiveRemover.class.getDeclaredField("lastHeartBeat");
        hbField.setAccessible(true);
        hbField.setLong(nullRcRemover, 1_000L);
        long now = 2_000L;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullRcRemover.computeElapsedPeriodsSinceLastClean(now), "Calling with a null RollingCalendar should throw NPE on subsequent cleanup");
    }

    @Test
    void whenRollingCalendarThrowsException_onFirstCleanup_exceptionPropagates() {
        // GIVEN
        long now = 1_500L;
        when(rollingCalendarMock.periodBarriersCrossed(eq(now), anyLong())).thenThrow(new IllegalArgumentException("boom!"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> remover.computeElapsedPeriodsSinceLastClean(now));
        assertEquals("boom!", ex.getMessage());
    }

    @Test
    void whenRollingCalendarThrowsException_onSubsequentCleanup_exceptionPropagates() {
        // GIVEN
        long lastHeartBeat = 1_000L;
        long now = 2_500L;
        remover.lastHeartBeat = lastHeartBeat;
        when(rollingCalendarMock.periodBarriersCrossed(lastHeartBeat, now)).thenThrow(new RuntimeException("runtime failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> remover.computeElapsedPeriodsSinceLastClean(now));
        assertEquals("runtime failure", ex.getMessage());
    }
}