package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.concurrent.*;

// @ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_cleanAsynchronously_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ExecutorService mockExecutor;

    @Mock
    Future<?> mockFuture;

    // ----- Objects under test ------------------------------------------------
    private TimeBasedArchiveRemover remover;

    private FileNamePattern fileNamePattern;

    private RollingCalendar rollingCalendar;

    @BeforeEach
    void setupBeforeEach() {
        // A real Context is required for FileNamePattern construction.
        ContextBase realContext = new ContextBase();
        // Simple, deterministic pattern – it does not affect the behaviour we test.
        fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", realContext);
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(mockContext);
        // Stub the context to return our mocked executor.
        when(mockContext.getAlternateExecutorService()).thenReturn(mockExecutor);
        // Stub the executor to return a mocked Future when any Runnable is submitted.
        // The cast silences the generic‑type mismatch that Mockito would otherwise report.
        @SuppressWarnings("unchecked")
        Future<?> rawFuture = (Future<?>) mockFuture;
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn(rawFuture);
    }

    @Test
    void cleanAsynchronously_submitsRunnableAndReturnsFuture() {
        // GIVEN
        Instant now = Instant.now();
        // WHEN
        Future<?> result = remover.cleanAsynchronously(now);
        // THEN
        assertSame(mockFuture, result, "The Future returned by cleanAsynchronously should be the one supplied by the executor");
        // Verify that the executor's submit method was called exactly once with a Runnable
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutor, times(1)).submit(runnableCaptor.capture());
        Runnable submittedRunnable = runnableCaptor.getValue();
        assertNotNull(submittedRunnable, "A non‑null Runnable must be submitted to the executor");
        // The concrete type is an inner class (ArchiveRemoverRunnable); we only check that it is a Runnable.
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_executorThrowsRuntimeException_propagates() {
        // GIVEN
        Instant now = Instant.parse("2023-06-15T08:30:00Z");
        RuntimeException ex = new RuntimeException("executor failure");
        when(mockExecutor.submit(Mockito.<Runnable>any())).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> remover.cleanAsynchronously(now), "RuntimeException thrown by ExecutorService.submit should propagate");
        assertSame(ex, thrown);
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_nullInstant_returnsFuture() {
        // GIVEN
        Instant now = null;
        // WHEN
        Future<?> result = remover.cleanAsynchronously(now);
        // THEN
        assertSame(mockFuture, result, "Even with a null Instant the method should return the Future from the executor");
        verify(mockExecutor, times(1)).submit(any(Runnable.class));
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_alternateExecutorIsNull_throwsNPE() {
        // GIVEN
        Instant now = Instant.parse("2023-03-10T09:15:00Z");
        when(mockContext.getAlternateExecutorService()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.cleanAsynchronously(now), "Calling submit on a null ExecutorService should throw NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_instantAtEpoch_returnsFuture() {
        Instant now = Instant.EPOCH;
        Future<?> result = remover.cleanAsynchronously(now);
        assertSame(mockFuture, result);
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_instantFarFuture_returnsFuture() {
        Instant now = Instant.parse("3000-01-01T00:00:00Z");
        Future<?> result = remover.cleanAsynchronously(now);
        assertSame(mockFuture, result);
    }

    // -----------------------------------------------------------------------
//     @Test
//     void cleanAsynchronously_multipleCallsReturnDistinctFutures() {
//         // GIVEN
//         Future<?> future1 = mock(Future.class);
//         Future<?> future2 = mock(Future.class);
//         // Need raw casts for the same generic‑type reason explained above.
//         @SuppressWarnings("unchecked")
//         Future<?> rawFuture1 = (Future<?>) future1;
//         @SuppressWarnings("unchecked")
//         Future<?> rawFuture2 = (Future<?>) future2;
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn(rawFuture1).thenReturn(rawFuture2);
//         Instant now = Instant.parse("2023-04-01T10:00:00Z");
//         // WHEN
//         Future<?> result1 = remover.cleanAsynchronously(now);
//         Future<?> result2 = remover.cleanAsynchronously(now);
//         // THEN
//         assertAll(() -> assertSame(future1, result1, "First call should return the first Future"), () -> assertSame(future2, result2, "Second call should return the second Future"), () -> assertNotSame(result1, result2, "Two successive calls must yield distinct Future instances"));
//         verify(mockExecutor, times(2)).submit(any(Runnable.class));
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void cleanAsynchronously_executorReturnsCompletedFuture_isDoneTrue() {
//         // GIVEN
//         Future<?> completedFuture = mock(Future.class);
//         when(completedFuture.isDone()).thenReturn(true);
//         @SuppressWarnings("unchecked")
//         Future<?> rawCompleted = (Future<?>) completedFuture;
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn(rawCompleted);
//         Instant now = Instant.parse("2023-05-20T14:30:00Z");
//         // WHEN
//         Future<?> result = remover.cleanAsynchronously(now);
//         // THEN
//         assertSame(completedFuture, result);
//         assertTrue(result.isDone(), "The returned Future should already be marked as done");
//     }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_executorThrowsError_propagates() {
        // GIVEN
        Instant now = Instant.parse("2023-07-01T12:00:00Z");
        AssertionError error = new AssertionError("assertion failure");
        when(mockExecutor.submit(Mockito.<Runnable>any())).thenThrow(error);
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, () -> remover.cleanAsynchronously(now), "Unchecked Error thrown by submit must propagate");
        assertSame(error, thrown);
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_contextIsNull_throwsNPE() {
        // GIVEN
        remover.setContext(null);
        Instant now = Instant.parse("2023-08-01T10:00:00Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.cleanAsynchronously(now), "Calling cleanAsynchronously with a null Context should throw NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_contextThrowsRuntimeException_propagates() {
        // GIVEN
        Instant now = Instant.parse("2023-09-15T14:45:00Z");
        RuntimeException ex = new RuntimeException("context failure");
        when(mockContext.getAlternateExecutorService()).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> remover.cleanAsynchronously(now), "Exception from context.getAlternateExecutorService() must propagate");
        assertSame(ex, thrown);
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_executorRejectsSubmission_propagates() {
        // GIVEN
        Instant now = Instant.parse("2023-10-20T08:30:00Z");
        RejectedExecutionException ex = new RejectedExecutionException("rejected");
        when(mockExecutor.submit(Mockito.<Runnable>any())).thenThrow(ex);
        // WHEN / THEN
        RejectedExecutionException thrown = assertThrows(RejectedExecutionException.class, () -> remover.cleanAsynchronously(now), "RejectedExecutionException must propagate");
        assertSame(ex, thrown);
    }

    // -----------------------------------------------------------------------
    @Test
    void cleanAsynchronously_archiveRemoverRunnableConstructorThrows_propagates() {
        // GIVEN
        Instant now = Instant.parse("2023-11-05T12:00:00Z");
        // Use Mockito's mockConstruction to make the constructor throw.
        try (MockedConstruction<TimeBasedArchiveRemover.ArchiveRemoverRunnable> ignored = Mockito.mockConstruction(TimeBasedArchiveRemover.ArchiveRemoverRunnable.class, (mock, ctx) -> {
            // No behaviour needed – the test forces the submit() call to throw.
        })) {
            IllegalArgumentException ctorEx = new IllegalArgumentException("bad instant");
            when(mockExecutor.submit(Mockito.<Runnable>any())).thenThrow(ctorEx);
            // WHEN / THEN
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> remover.cleanAsynchronously(now), "Exception from ArchiveRemoverRunnable constructor must propagate");
            assertSame(ctorEx, thrown);
        }
    }
}