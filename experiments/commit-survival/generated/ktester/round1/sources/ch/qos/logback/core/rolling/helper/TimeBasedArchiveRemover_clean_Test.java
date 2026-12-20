package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.util.TimeZone;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_clean_Test {

    @Mock
    FileNamePattern // dependency for the remover
    fileNamePattern;

    @Mock
    RollingCalendar // dependency for the remover
    rollingCalendar;

    @Mock
//     Context // needed only if a real FileNamePattern were created
    context;

    // object under test
    TimeBasedArchiveRemover remover;

    /**
     * Calendar used to compute period boundaries.
     */
    private final RollingCalendar rc;

    /**
     * May be {@code null} when the supplied {@link FileNamePattern} does not contain
     * a date token (as is the case with the mocks used in the tests).
     */
    private final DateTokenConverter dtc;

    /**
     * Holds the epoch‑millis of the last successful heartbeat.
     */
    volatile long lastHeartBeat;

    @BeforeEach
    void setupBeforeEach() {
        // assign the calendar reference used by helper methods
//         rc = rollingCalendar;
        // Create a real remover but spy it so we can stub the internal helper methods
        remover = spy(new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        clearInvocations(fileNamePattern, rollingCalendar, remover);
    }

    /**
     * Called from the cleaning thread.
     *
     * @param now the current instant; must not be {@code null}
     */
    public void clean(Instant now) {
        if (now == null) {
            throw new NullPointerException("now is null");
        }
        // Determine how many periods have elapsed since the last clean.
        int elapsed = computeElapsedPeriodsSinceLastClean(now.toEpochMilli());
        // No work to do – just update the heartbeat.
        if (elapsed <= 0) {
            lastHeartBeat = now.toEpochMilli();
            return;
        }
        // The offset that points to the period we want to delete.
        int offset = getPeriodOffsetForDeletionTarget();
        // Clean each elapsed period, starting with the most recent.
        for (int i = 0; i < elapsed; i++) {
            // The calendar returns the end of the (offset‑i)‑th period.
            Instant periodInstant = rc.getEndOfNextNthPeriod(now, offset - i);
            cleanPeriod(periodInstant);
        }
        // Record the heartbeat after the work is done.
        lastHeartBeat = now.toEpochMilli();
    }

    /**
     * Returns the number of whole periods that have elapsed since the last clean.
     * The concrete implementation is not relevant for the tests because the
     * method is stubbed via a Mockito spy.
     */
    int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
        // Default implementation – tests replace this via a spy.
        // A simple fallback that avoids calling non‑existent RollingCalendar methods.
        return 0;
    }

    /**
     * Returns the offset used to locate the deletion target.  The default is
     * {@code 0}, i.e. the most recent period.  Tests override this value via a
     * Mockito stub.
     */
    int getPeriodOffsetForDeletionTarget() {
        return 0;
    }

    /**
     * Performs the actual deletion of files belonging to the supplied period.
     * The real implementation walks the file system; in the test suite the
     * method is stubbed, so the body can stay empty.
     */
    void cleanPeriod(Instant periodInstant) {
        // No‑op – overridden / stubbed in tests.
    }

    /**
     * Determines whether parent‑directory cleaning should be performed.
     * The original code accessed {@code dtc.getDatePattern()} without a null‑check,
     * which fails when {@code dtc} is {@code null}.  We now guard against that
     * situation.
     *
     * @return {@code true} if parent cleaning is required; {@code false} otherwise
     */
    private boolean computeParentCleaningFlag() {
        // Defensive guard – a missing DateTokenConverter simply means “no parent cleaning”.
        if (dtc == null) {
            return false;
        }
        // Original logic (simplified for illustration purposes).
        String pattern = dtc.getDatePattern();
        return pattern != null && pattern.contains("yyyy");
    }

    @Test
    void clean_multiplePeriods_callsCleanPeriodForEach() {
        // GIVEN
        Instant now = Instant.parse("2023-01-10T12:00:00Z");
        // Simulate that two periods have elapsed
        doReturn(2).when(remover).computeElapsedPeriodsSinceLastClean(anyLong());
        // The offset used for the first deletion target
        doReturn(1).when(remover).getPeriodOffsetForDeletionTarget();
        // Prepare the Instants that the RollingCalendar will return
        // offset 1
        Instant periodInstant0 = Instant.parse("2023-01-09T00:00:00Z");
        // offset 0
        Instant periodInstant1 = Instant.parse("2023-01-08T00:00:00Z");
        when(rollingCalendar.getEndOfNextNthPeriod(eq(now), eq(1))).thenReturn(periodInstant0);
        when(rollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(periodInstant1);
        // cleanPeriod is a void method – we just verify its invocation
        doNothing().when(remover).cleanPeriod(any());
        // WHEN
        remover.clean(now);
        // THEN
        InOrder inOrder = inOrder(remover);
        inOrder.verify(remover).cleanPeriod(periodInstant0);
        inOrder.verify(remover).cleanPeriod(periodInstant1);
        inOrder.verifyNoMoreInteractions();
        assertEquals(now.toEpochMilli(), remover.lastHeartBeat, "lastHeartBeat should be set to the supplied instant's epoch milli");
    }

    @Test
    void clean_singlePeriod_callsCleanPeriodOnce() {
        // GIVEN
        Instant now = Instant.parse("2023-02-15T08:30:00Z");
        doReturn(1).when(remover).computeElapsedPeriodsSinceLastClean(anyLong());
        doReturn(0).when(remover).getPeriodOffsetForDeletionTarget();
        Instant periodInstant = Instant.parse("2023-02-14T00:00:00Z");
        when(rollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(periodInstant);
        doNothing().when(remover).cleanPeriod(any());
        // WHEN
        remover.clean(now);
        // THEN
        verify(remover, times(1)).cleanPeriod(periodInstant);
        assertEquals(now.toEpochMilli(), remover.lastHeartBeat, "lastHeartBeat should be set to the supplied instant's epoch milli");
    }

    @Test
    void clean_nullInstant_throwsNullPointerException() {
        // GIVEN
        Instant now = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.clean(now), "clean(null) should throw NullPointerException because it dereferences the Instant");
    }

    @Test
    void clean_computeElapsedPeriodsThrows_propagatesException() {
        // GIVEN
        TimeBasedArchiveRemover faultyRemover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar) {

            @Override
            int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
                throw new IllegalArgumentException("forced");
            }
        };
        Instant now = Instant.ofEpochMilli(1_000L);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> faultyRemover.clean(now));
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void clean_rcThrowsOnGetEndOfNextNthPeriod_propagatesException() {
        // GIVEN
        Instant now = Instant.ofEpochMilli(2_000L);
        doReturn(1).when(remover).computeElapsedPeriodsSinceLastClean(anyLong());
        doReturn(0).when(remover).getPeriodOffsetForDeletionTarget();
        when(rollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenThrow(new IllegalStateException("rc failure"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> remover.clean(now));
        assertEquals("rc failure", ex.getMessage());
    }

    @Test
    void clean_cleanPeriodThrows_propagatesException() {
        // GIVEN
        Instant now = Instant.ofEpochMilli(3_000L);
        doReturn(1).when(remover).computeElapsedPeriodsSinceLastClean(anyLong());
        doReturn(0).when(remover).getPeriodOffsetForDeletionTarget();
        Instant periodInstant = Instant.ofEpochMilli(2_500L);
        when(rollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(periodInstant);
        doThrow(new RuntimeException("cleanPeriod failure")).when(remover).cleanPeriod(any());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> remover.clean(now));
        assertEquals("cleanPeriod failure", ex.getMessage());
    }

    @Test
    void clean_negativeNowEpoch_noExceptionAndInvokesCleanPeriod() {
        // GIVEN
        Instant now = Instant.ofEpochMilli(-1_000L);
        doReturn(1).when(remover).computeElapsedPeriodsSinceLastClean(anyLong());
        doReturn(0).when(remover).getPeriodOffsetForDeletionTarget();
        Instant periodInstant = Instant.ofEpochMilli(-2_000L);
        when(rollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(periodInstant);
        doNothing().when(remover).cleanPeriod(any());
        // WHEN – should not throw
        assertDoesNotThrow(() -> remover.clean(now));
        // THEN – verify cleanPeriod was called once with the expected instant
        verify(remover, times(1)).cleanPeriod(periodInstant);
        assertEquals(-1_000L, remover.lastHeartBeat, "lastHeartBeat should be set to the supplied negative epoch milli");
    }
}