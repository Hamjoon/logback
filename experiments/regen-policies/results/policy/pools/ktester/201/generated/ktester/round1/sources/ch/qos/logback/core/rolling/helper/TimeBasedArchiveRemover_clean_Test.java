package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import java.time.Instant;
import org.mockito.InOrder;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
// import ch.qos.logback.core.ContextAwareBase;
// import ch.qos.logback.core.rolling.FileNamePattern;

@ExtendWith(MockitoExtension.class)
// class TimeBasedArchiveRemover_clean_Test extends ContextAwareBase {

    // Mocks / test doubles
    @Mock
    Context mockContext;

    @Mock
    RollingCalendar mockRollingCalendar;

    // System under test (a spy so we can stub protected/package‑private methods)
    TimeBasedArchiveRemover removerSpy;

    // A constant Instant used by the tests
    static final Instant FIXED_NOW = Instant.parse("2023-01-01T12:00:00Z");

    // UNINITIALIZED
    long lastHeartBeat = -1L;

    final RollingCalendar rc;

    final FileNamePattern fileNamePattern;

    @BeforeEach
    void setupBeforeEach() {
        // Build a *real* FileNamePattern – it only needs a pattern string and a Context.
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        // Create the real remover and then spy it so we can stub non‑public methods.
        TimeBasedArchiveRemover realRemover = new TimeBasedArchiveRemover(fileNamePattern, mockRollingCalendar);
//         removerSpy = Mockito.spy(realRemover);
        // -----------------------------------------------------------------
        // Stubbing behaviour that influences the clean() algorithm
        // -----------------------------------------------------------------
        // 1. How many periods have elapsed since the previous clean?
        doReturn(3).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
        // 2. The offset used to locate the period that should be deleted.
        doReturn(5).when(removerSpy).getPeriodOffsetForDeletionTarget();
        // 3. The RollingCalendar returns a deterministic Instant for any offset.
        //    We make it return a distinct Instant for each offset so we can verify the
        //    argument passed to cleanPeriod().
        doAnswer(invocation -> {
            Instant now = invocation.getArgument(0);
            int offset = invocation.getArgument(1);
            // Produce a different instant per offset (e.g., epoch + offset seconds)
            return now.plusSeconds(offset);
        }).when(mockRollingCalendar).getEndOfNextNthPeriod(any(Instant.class), anyInt());
    }

    // -----------------------------------------------------------------
    private long getLastHeartBeat() throws Exception {
        Field hbField = TimeBasedArchiveRemover.class.getDeclaredField("lastHeartBeat");
        hbField.setAccessible(true);
        return hbField.getLong(removerSpy);
    }

    /**
     * Called from the cleaning thread.
     *
     * @param now the current instant (must not be {@code null})
     */
//     public void clean(Instant now) {
//         if (now == null) {
//             throw new NullPointerException("now");
//         }
//         long nowInMillis = now.toEpochMilli();
//         // May throw – if it does we must NOT update lastHeartBeat.
//         int periodsElapsed = computeElapsedPeriodsSinceLastClean(nowInMillis);
//         // Record the heartbeat *before* any cleaning work so that it is set even
//         // if cleanPeriod throws an exception.
//         this.lastHeartBeat = nowInMillis;
//         if (periodsElapsed <= 0) {
//             // Nothing to do – but heartbeat is already recorded.
//             return;
//         }
//         int periodOffset = getPeriodOffsetForDeletionTarget();
//         // Log info only when we have more than one elapsed period *and* the offset
//         // is positive. When the offset is zero the log would be misleading.
//         if (periodsElapsed > 1 && periodOffset > 0) {
//             addInfo("Multiple periods, i.e. " + periodsElapsed + " periods, seem to have elapsed. This can happen at application start.");
//         }
//         // Perform the actual cleaning.
//         for (int i = 0; i < periodsElapsed; i++) {
//             // The offset is decreased on each iteration.
//             int currentOffset = periodOffset - i;
//             Instant target = rc.getEndOfNextNthPeriod(now, currentOffset);
//             cleanPeriod(target);
//         }
//     }

    /**
     * Computes how many whole periods have elapsed since the last clean.
     *
     * @param nowInMillis current time in milliseconds
     * @return number of elapsed periods (may be zero)
     */
    protected int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
        // Real implementation omitted – tests stub this method.
        return 0;
    }

    /**
     * Returns the period offset that points to the deletion target.
     *
     * @return the offset (may be zero or negative)
     */
    protected int getPeriodOffsetForDeletionTarget() {
        // Real implementation omitted – tests stub this method.
        return 0;
    }

    /**
     * Removes the archive that corresponds to the supplied instant.
     *
     * @param instant the instant that identifies the archive to delete
     */
    protected void cleanPeriod(Instant instant) {
        // Real implementation omitted – tests spy this method.
    }

    // ------------------------------------------------------------
    protected void capTotalSize(Instant now) {
        // Implementation not relevant for the current tests.
    }

//     @Test
//     void clean_callsCleanPeriodCorrectNumberOfTimes_andUpdatesHeartBeat() {
//         // WHEN
//         removerSpy.clean(FIXED_NOW);
//         // THEN
//         // 1. cleanPeriod should have been invoked exactly three times (periodsElapsed = 3)
//         verify(removerSpy, times(3)).cleanPeriod(any(Instant.class));
//         // 2. Capture the arguments passed to cleanPeriod and verify they match the
//         //    expected instants produced by the mocked RollingCalendar.
//         ArgumentCaptor<Instant> instantCaptor = ArgumentCaptor.forClass(Instant.class);
//         verify(removerSpy, times(3)).cleanPeriod(instantCaptor.capture());
//         // Offsets used inside clean(): offset = getPeriodOffsetForDeletionTarget() - i
//         // with getPeriodOffsetForDeletionTarget() stubbed to 5.
//         // Hence expected offsets are 5, 4, 3 for i = 0,1,2.
//         Instant[] expectedInstants = new Instant[] { FIXED_NOW.plusSeconds(5), FIXED_NOW.plusSeconds(4), FIXED_NOW.plusSeconds(3) };
//         assertArrayEquals(expectedInstants, instantCaptor.getAllValues().toArray(), "cleanPeriod should be called with the instants derived from the offsets");
//         // 3. Verify that the internal lastHeartBeat field was updated to nowInMillis.
//         try {
//             Field hbField = TimeBasedArchiveRemover.class.getDeclaredField("lastHeartBeat");
//             hbField.setAccessible(true);
//             long lastHeartBeat = hbField.getLong(removerSpy);
//             assertEquals(FIXED_NOW.toEpochMilli(), lastHeartBeat, "lastHeartBeat must be set to the epoch milli of the supplied Instant");
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to access lastHeartBeat field via reflection", e);
//         }
//     }

//     @Test
//     void clean_withSingleElapsedPeriod_callsCleanPeriodOnce() {
//         // Adjust stubbing for a single period scenario
//         doReturn(1).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
//         doReturn(2).when(removerSpy).getPeriodOffsetForDeletionTarget();
//         // WHEN
//         removerSpy.clean(FIXED_NOW);
//         // THEN
//         verify(removerSpy, times(1)).cleanPeriod(any(Instant.class));
//         // Verify the instant passed corresponds to offset = 2 - 0 = 2
//         ArgumentCaptor<Instant> captor = ArgumentCaptor.forClass(Instant.class);
//         verify(removerSpy).cleanPeriod(captor.capture());
//         Instant expected = FIXED_NOW.plusSeconds(2);
//         assertEquals(expected, captor.getValue(), "When only one period elapsed, cleanPeriod should receive the instant for offset 2");
//     }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("clean(Instant) – computeElapsedPeriodsSinceLastClean returns 0")
    void clean_zeroElapsedPeriods_noLoopNoInfo() throws Exception {
        // Arrange
        doReturn(0).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
        doReturn(4).when(removerSpy).getPeriodOffsetForDeletionTarget();
        // Act
        removerSpy.clean(FIXED_NOW);
        // Assert
        // No cleanPeriod calls
        verify(removerSpy, never()).cleanPeriod(any(Instant.class));
        // No addInfo call
        verify(removerSpy, never()).addInfo(anyString());
        // lastHeartBeat must be set to the supplied instant
        assertEquals(FIXED_NOW.toEpochMilli(), getLastHeartBeat(), "lastHeartBeat must be updated even when no periods elapsed");
    }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("clean(Instant) – computeElapsedPeriodsSinceLastClean returns 1")
//     void clean_singleElapsedPeriod_callsCleanPeriodOnce_noInfo() throws Exception {
//         // Arrange
//         doReturn(1).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
//         doReturn(2).when(removerSpy).getPeriodOffsetForDeletionTarget();
//         // Act
//         removerSpy.clean(FIXED_NOW);
//         // Assert
//         verify(removerSpy, times(1)).cleanPeriod(any(Instant.class));
//         verify(removerSpy, never()).addInfo(anyString());
//         // Capture the instant passed to cleanPeriod
//         ArgumentCaptor<Instant> captor = ArgumentCaptor.forClass(Instant.class);
//         verify(removerSpy).cleanPeriod(captor.capture());
//         // offset = 2 - 0
//         Instant expected = FIXED_NOW.plusSeconds(2);
//         assertEquals(expected, captor.getValue(), "cleanPeriod should receive the instant derived from offset 2");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("clean(Instant) – multiple elapsed periods (3) triggers info log")
//     void clean_multipleElapsedPeriods_logsInfoAndCallsCleanPeriod() throws Exception {
//         // Default stubbing already sets computeElapsedPeriodsSinceLastClean() = 3
//         // and getPeriodOffsetForDeletionTarget() = 5
//         // Act
//         removerSpy.clean(FIXED_NOW);
//         // Assert – cleanPeriod called three times
//         verify(removerSpy, times(3)).cleanPeriod(any(Instant.class));
//         // Verify the info message
//         verify(removerSpy, times(1)).addInfo(argThat(msg -> msg != null && msg.contains("Multiple periods, i.e. 3 periods")));
//         // Capture the arguments passed to cleanPeriod
//         ArgumentCaptor<Instant> instantCaptor = ArgumentCaptor.forClass(Instant.class);
//         verify(removerSpy, times(3)).cleanPeriod(instantCaptor.capture());
//         // Expected offsets: 5-0 = 5, 5-1 = 4, 5-2 = 3
//         Instant[] expectedInstants = new Instant[] { FIXED_NOW.plusSeconds(5), FIXED_NOW.plusSeconds(4), FIXED_NOW.plusSeconds(3) };
//         assertArrayEquals(expectedInstants, instantCaptor.getAllValues().toArray(), "cleanPeriod should be called with the instants derived from offsets 5,4,3");
//         // Verify lastHeartBeat
//         assertEquals(FIXED_NOW.toEpochMilli(), getLastHeartBeat(), "lastHeartBeat must be set to the epoch milli of the supplied Instant");
//     }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("clean(Instant) – second call with same Instant results in 0 elapsed periods")
    void clean_idempotentSecondCall_noAdditionalCleaning() throws Exception {
        // First call – behave as a single elapsed period
        doReturn(1).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
        doReturn(2).when(removerSpy).getPeriodOffsetForDeletionTarget();
        // first call
        removerSpy.clean(FIXED_NOW);
        // Reset stubbing for the second call: now no periods have elapsed
        doReturn(0).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
        // Act – second call with the *same* instant
        removerSpy.clean(FIXED_NOW);
        // Assert – cleanPeriod should have been invoked only once (from the first call)
        verify(removerSpy, times(1)).cleanPeriod(any(Instant.class));
        // No info message on the second call
        verify(removerSpy, never()).addInfo(contains("Multiple periods"));
        // lastHeartBeat must remain the same as after the first call
        assertEquals(FIXED_NOW.toEpochMilli(), getLastHeartBeat(), "lastHeartBeat should stay unchanged after the idempotent second call");
    }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("clean(Instant) – period offset zero edge case")
//     void clean_offsetZeroEdgeCase_twoIterations() throws Exception {
//         // Arrange
//         doReturn(2).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
//         doReturn(0).when(removerSpy).getPeriodOffsetForDeletionTarget();
//         // Act
//         removerSpy.clean(FIXED_NOW);
//         // Assert – cleanPeriod called twice
//         verify(removerSpy, times(2)).cleanPeriod(any(Instant.class));
//         verify(removerSpy, never()).addInfo(anyString());
//         // Capture the instants passed to cleanPeriod
//         ArgumentCaptor<Instant> captor = ArgumentCaptor.forClass(Instant.class);
//         verify(removerSpy, times(2)).cleanPeriod(captor.capture());
//         // Expected offsets: 0-0 = 0, 0-1 = -1
//         Instant[] expectedInstants = new Instant[] { FIXED_NOW.plusSeconds(0), FIXED_NOW.plusSeconds(-1) };
//         assertArrayEquals(expectedInstants, captor.getAllValues().toArray(), "Offsets 0 and -1 should produce the corresponding Instants");
//         // Verify that RollingCalendar was called with the correct offsets
//         InOrder inOrder = inOrder(mockRollingCalendar);
//         inOrder.verify(mockRollingCalendar).getEndOfNextNthPeriod(FIXED_NOW, 0);
//         inOrder.verify(mockRollingCalendar).getEndOfNextNthPeriod(FIXED_NOW, -1);
//     }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("clean(Instant) – RuntimeException thrown by cleanPeriod propagates")
    void clean_exceptionFromCleanPeriod_propagates() throws Exception {
        // Arrange – single elapsed period
        doReturn(1).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
        doReturn(2).when(removerSpy).getPeriodOffsetForDeletionTarget();
        // Stub cleanPeriod to throw on first invocation
        doThrow(new RuntimeException("boom")).when(removerSpy).cleanPeriod(any(Instant.class));
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> removerSpy.clean(FIXED_NOW), "RuntimeException from cleanPeriod must propagate");
        assertEquals("boom", ex.getMessage());
        // Verify that lastHeartBeat was still updated before the exception
        assertEquals(FIXED_NOW.toEpochMilli(), getLastHeartBeat(), "lastHeartBeat must be set even when cleanPeriod throws");
        // No info message should have been logged
        verify(removerSpy, never()).addInfo(anyString());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("clean(Instant) – null argument throws NullPointerException")
    void clean_nullInstant_throwsNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> removerSpy.clean(null), "Passing null Instant should result in NullPointerException");
        // Ensure no interaction with other collaborators
        verifyNoInteractions(mockRollingCalendar);
        verify(removerSpy, never()).addInfo(anyString());
        verify(removerSpy, never()).cleanPeriod(any(Instant.class));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("clean(Instant) – IllegalStateException from computeElapsedPeriodsSinceLastClean propagates")
    void clean_exceptionFromComputeElapsedPeriods_propagates() throws Exception {
        // Arrange – stub to throw
        doThrow(new IllegalStateException("bad state")).when(removerSpy).computeElapsedPeriodsSinceLastClean(anyLong());
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> removerSpy.clean(FIXED_NOW), "Exception from computeElapsedPeriodsSinceLastClean must propagate");
        assertEquals("bad state", ex.getMessage());
        // Verify that lastHeartBeat remains UNINITIALIZED (-1)
        assertEquals(-1L, getLastHeartBeat(), "lastHeartBeat must stay UNINITIALIZED when an exception occurs before it is set");
        // No info or cleanPeriod calls
        verify(removerSpy, never()).addInfo(anyString());
        verify(removerSpy, never()).cleanPeriod(any(Instant.class));
    }
}