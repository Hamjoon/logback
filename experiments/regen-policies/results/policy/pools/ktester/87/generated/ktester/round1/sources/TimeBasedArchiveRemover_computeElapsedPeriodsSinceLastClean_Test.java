package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.Instant;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_Test {

    // Mocks for the collaborators
    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // package‑private computeParentCleaningFlag method invoked from the constructor.
    TimeBasedArchiveRemover remover;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance (the constructor will call computeParentCleaningFlag)
        // and then spy it so that we can control the return value of that method.
        TimeBasedArchiveRemover real = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
        remover = spy(real);
        // Stub the method that is called from the constructor.
        // The actual value of the flag does not affect computeElapsedPeriodsSinceLastClean,
        // but we need the constructor to finish without invoking real logic.
        doReturn(false).when(remover).computeParentCleaningFlag(any());
    }

    // -------------------------------------------------------------------------
    private TimeBasedArchiveRemover createRemoverWithNullRC() {
        TimeBasedArchiveRemover real = new TimeBasedArchiveRemover(mockFileNamePattern, null);
        TimeBasedArchiveRemover spy = spy(real);
        doReturn(false).when(spy).computeParentCleaningFlag(any());
        return spy;
    }

    @Test
    void whenLastHeartBeatIsUninitialized_periodsAreCappedAtMaximum() {
        // GIVEN
        // arbitrary epoch millis
        long now = 1_600_000_000_000L;
        // The method will call rc.periodBarriersCrossed(now, now + INACTIVITY_TOLERANCE_IN_MILLIS)
        // Simulate a huge number of periods to trigger the capping logic.
        long hugePeriodCount = 10_000L;
        when(mockRollingCalendar.periodBarriersCrossed(eq(now), anyLong())).thenReturn(hugePeriodCount);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        // The expected value is the constant MAX_VALUE_FOR_INACTIVITY_PERIODS (14 * 24 = 336)
        int expected = TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS;
        assertEquals(expected, result, "When lastHeartBeat is UNINITIALIZED the result should be capped at the maximum allowed value");
        // Verify that the RollingCalendar was invoked with the correct second argument
        long expectedUpperBound = now + TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
        verify(mockRollingCalendar).periodBarriersCrossed(now, expectedUpperBound);
    }

    @Test
    void whenLastHeartBeatIsSet_returnsExactPeriodsFromRollingCalendar() {
        // GIVEN
        long previousHeartBeat = 1_599_999_000_000L;
        long now = 1_600_000_000_000L;
        // Directly set the package‑private field (test class is in the same package)
        remover.lastHeartBeat = previousHeartBeat;
        // Simulate the rolling calendar returning 5 periods elapsed.
        when(mockRollingCalendar.periodBarriersCrossed(previousHeartBeat, now)).thenReturn(5L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(5, result, "When lastHeartBeat is initialized the method should return the value supplied by RollingCalendar");
        verify(mockRollingCalendar).periodBarriersCrossed(previousHeartBeat, now);
    }

    @Test
    void zeroPeriodsReturnedWhenRollingCalendarReportsZero() {
        // GIVEN
        long previousHeartBeat = 1_599_999_500_000L;
        long now = 1_600_000_000_000L;
        remover.lastHeartBeat = previousHeartBeat;
        when(mockRollingCalendar.periodBarriersCrossed(previousHeartBeat, now)).thenReturn(0L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(0, result, "A zero value from RollingCalendar must be propagated unchanged");
    }

    @Test
    void firstCleanup_periodBelowCap_returnsExactValue() {
        // GIVEN
        // 2021‑06‑01 00:00:00 UTC
        long now = 1_622_505_600_000L;
        // below the cap (336)
        when(mockRollingCalendar.periodBarriersCrossed(eq(now), anyLong())).// below the cap (336)
        thenReturn(5L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(5, result, "When the returned periods are below the cap the method should return them unchanged");
        // verify the upper‑bound argument is now + tolerance
        long expectedUpper = now + TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
        verify(mockRollingCalendar).periodBarriersCrossed(now, expectedUpper);
    }

    @Test
    void firstCleanup_periodExceedsCap_isCappedToMaximum() {
        // GIVEN
        long now = 1_622_505_600_000L;
        // exceeds the max (336)
        when(mockRollingCalendar.periodBarriersCrossed(eq(now), anyLong())).// exceeds the max (336)
        thenReturn(500L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS, result, "Values above the max inactivity periods must be capped");
    }

    @Test
    void firstCleanup_exactlyMaxInactivityPeriods_returnsMaxWithoutCapping() {
        // GIVEN
        long now = 1_622_505_600_000L;
        when(mockRollingCalendar.periodBarriersCrossed(eq(now), anyLong())).thenReturn((long) TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS, result, "When the value equals the cap it should be returned as‑is");
    }

    @Test
    void firstCleanup_negativePeriods_areReturnedUnchanged() {
        // GIVEN
        long now = 1_622_505_600_000L;
        when(mockRollingCalendar.periodBarriersCrossed(eq(now), anyLong())).thenReturn(-3L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(-3, result, "Negative values are not altered by the method (Math.min does not affect them)");
    }

    @Test
    void firstCleanup_overflowWhenAddingTolerance_handlesOverflowGracefully() {
        // GIVEN
        // close to overflow
        long now = Long.MAX_VALUE - 10;
        // wraps around
        long overflowed = now + TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
        when(mockRollingCalendar.periodBarriersCrossed(eq(now), eq(overflowed))).thenReturn(2L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(2, result, "Even if the upper bound overflows, the method should forward the calendar result");
    }

    @Test
    void subsequentCleanup_nonZeroPeriods_returnExactValue() {
        // GIVEN
        long previous = 1_622_505_600_000L;
        // later
        long now = 1_622_592_000_000L;
        remover.lastHeartBeat = previous;
        when(mockRollingCalendar.periodBarriersCrossed(previous, now)).thenReturn(3L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(3, result, "When lastHeartBeat is set the method should return the calendar's value directly");
    }

    @Test
    void subsequentCleanup_zeroPeriods_returnZero() {
        // GIVEN
        long previous = 1_622_505_600_000L;
        // same instant
        long now = 1_622_505_600_000L;
        remover.lastHeartBeat = previous;
        when(mockRollingCalendar.periodBarriersCrossed(previous, now)).thenReturn(0L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(0, result, "Zero periods must be propagated unchanged");
    }

    @Test
    void subsequentCleanup_negativePeriods_areReturnedAsIs() {
        // GIVEN
        long previous = 1_622_505_600_000L;
        // earlier -> simulate negative
        long now = 1_622_500_000_000L;
        remover.lastHeartBeat = previous;
        when(mockRollingCalendar.periodBarriersCrossed(previous, now)).thenReturn(-2L);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(-2, result, "The method does not guard against negative values from the calendar");
    }

    @Test
    void subsequentCleanup_largePositivePeriods_overflowsToInt() {
        // GIVEN
        long previous = 1_622_505_600_000L;
        long now = 1_622_600_000_000L;
        remover.lastHeartBeat = previous;
        // > Integer.MAX_VALUE
        long huge = 5_000_000_000L;
        when(mockRollingCalendar.periodBarriersCrossed(previous, now)).thenReturn(huge);
        // WHEN
        int result = remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        // Java truncates modulo 2^32
        int expected = (int) huge;
        assertEquals(expected, result, "Casting a large long to int should wrap around as defined by Java");
        assertEquals(705_032_704, result, "Specific expected wrap‑around value for 5 000 000 000L");
    }

    @Test
    void subsequentCleanup_lastHeartBeatRemainsUnchanged() {
        // GIVEN
        long previous = 1_622_505_600_000L;
        long now = 1_622_600_000_000L;
        remover.lastHeartBeat = previous;
        when(mockRollingCalendar.periodBarriersCrossed(previous, now)).thenReturn(4L);
        // WHEN
        remover.computeElapsedPeriodsSinceLastClean(now);
        // THEN
        assertEquals(previous, remover.lastHeartBeat, "computeElapsedPeriodsSinceLastClean must not modify lastHeartBeat");
    }

    @Test
    void computeElapsedPeriodsSinceLastClean_nullRollingCalendar_throwsNPE() {
        // GIVEN
        TimeBasedArchiveRemover removerWithNullRC = createRemoverWithNullRC();
        long now = 1_622_505_600_000L;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> removerWithNullRC.computeElapsedPeriodsSinceLastClean(now), "If rc is null the method should throw a NullPointerException");
    }
}
