import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import java.util.concurrent.Executors;
import ch.qos.logback.core.rolling.helper.FileNamePattern;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_cleanAsynchronously_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ExecutorService mockExecutor;

    @Mock
    Future<?> mockFuture;

    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // ----- System under test ------------------------------------------------
    TimeBasedArchiveRemover remover;

    /**
     * Executor that records submitted {@link Runnable}s but does not execute them.
     * The {@link #submit(Runnable)} method returns a fresh {@link CompletableFuture}
     * that remains incomplete.
     */
    class DelayedExecutor implements ExecutorService {

        final List<Runnable> tasks = new ArrayList<>();

        @Override
        public Future<?> submit(Runnable task) {
            tasks.add(task);
            // Return a future that is not completed yet
            return new CompletableFuture<>();
        }

        // Boilerplate – not used in the tests
        @Override
        public void shutdown() {
        }

        @Override
        public List<Runnable> shutdownNow() {
            return null;
        }

        @Override
        public boolean isShutdown() {
            return false;
        }

        @Override
        public boolean isTerminated() {
            return false;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return false;
        }

        @Override
        public <T> Future<T> submit(Callable<T> task) {
            return null;
        }

        @Override
        public <T> Future<T> submit(Runnable task, T result) {
            return null;
        }

        @Override
        public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) {
            return null;
        }

        @Override
        public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public <T> T invokeAny(Collection<? extends Callable<T>> tasks) {
            return null;
        }

        @Override
        public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public void execute(Runnable command) {
        }
    }

    /**
     * Executor that records each submitted {@link Runnable} and returns a distinct
     * {@link CompletableFuture} that can be completed manually by the test.
     */
    class RecordingExecutor implements ExecutorService {

        final List<Runnable> recorded = new ArrayList<>();

        final List<CompletableFuture<Void>> futures = new ArrayList<>();

        @Override
        public Future<?> submit(Runnable task) {
            recorded.add(task);
            CompletableFuture<Void> cf = new CompletableFuture<>();
            futures.add(cf);
            return cf;
        }

        // Boilerplate – not used in the tests
        @Override
        public void shutdown() {
        }

        @Override
        public List<Runnable> shutdownNow() {
            return null;
        }

        @Override
        public boolean isShutdown() {
            return false;
        }

        @Override
        public boolean isTerminated() {
            return false;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return false;
        }

        @Override
        public <T> Future<T> submit(Callable<T> task) {
            return null;
        }

        @Override
        public <T> Future<T> submit(Runnable task, T result) {
            return null;
        }

        @Override
        public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) {
            return null;
        }

        @Override
        public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public <T> T invokeAny(Collection<? extends Callable<T>> tasks) {
            return null;
        }

        @Override
        public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public void execute(Runnable command) {
        }
    }

    // Boilerplate for the other methods – not used in this test
    @BeforeEach
    void setupBeforeEach() {
        remover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
        remover.setContext(mockContext);
        when(mockContext.getAlternateExecutorService()).thenReturn(mockExecutor);
        // Use a generic matcher to avoid capture‑type issues
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn(mockFuture);
    }

    @AfterEach
    void teardownAfterEach() {
        clearInvocations(mockContext, mockExecutor, mockFuture);
    }

    /**
     * Extracts the {@code Instant} stored inside the package‑private inner class
     * {@code ArhiveRemoverRunnable}. The inner class is expected to have a single
     * {@code Instant} field (named something like "now" or "instant").
     */
    private static Instant extractInstantFromRunnable(Runnable runnable) {
        try {
            for (Field f : runnable.getClass().getDeclaredFields()) {
                if (f.getType().equals(Instant.class)) {
                    f.setAccessible(true);
                    return (Instant) f.get(runnable);
                }
            }
            fail("Unable to locate Instant field inside ArhiveRemoverRunnable");
            // unreachable
            return null;
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void cleanAsynchronously_submitsRunnableAndReturnsFuture() {
        // GIVEN
        Instant now = Instant.now();
        // WHEN
        Future<?> result = remover.cleanAsynchronously(now);
        // THEN
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutor, times(1)).submit(runnableCaptor.capture());
        Runnable submittedRunnable = runnableCaptor.getValue();
        assertNotNull(submittedRunnable, "Submitted runnable must not be null");
        assertTrue(submittedRunnable.getClass().getSimpleName().contains("ArhiveRemoverRunnable"), "Submitted runnable should be an ArhiveRemoverRunnable");
        assertSame(mockFuture, result, "Returned Future should be the one from the executor");
    }

    @Test
    void cleanAsynchronously_withSynchronousExecutor_returnsCompletedFutureAndRunnableHasInstant() throws Exception {
        // GIVEN a real executor that runs the task immediately
        ExecutorService syncExec = Executors.newSingleThreadExecutor();
        when(mockContext.getAlternateExecutorService()).thenReturn(syncExec);
        Instant now = Instant.parse("2023-01-01T12:00:00Z");
        // WHEN
        Future<?> future = remover.cleanAsynchronously(now);
        // THEN
        assertTrue(future.isDone(), "Future should be completed because the executor runs synchronously");
        // Verify the inner runnable contains the correct Instant
        Class<?>[] declared = TimeBasedArchiveRemover.class.getDeclaredClasses();
        Class<?> runnableClass = null;
        for (Class<?> c : declared) {
            if (c.getSimpleName().contains("ArhiveRemoverRunnable")) {
                runnableClass = c;
                break;
            }
        }
        assertNotNull(runnableClass, "Inner class ArhiveRemoverRunnable not found");
        Runnable runnable = (Runnable) runnableClass.getDeclaredConstructor(TimeBasedArchiveRemover.class, Instant.class).newInstance(remover, now);
        Instant extracted = extractInstantFromRunnable(runnable);
        assertEquals(now, extracted, "Runnable should store the Instant supplied to cleanAsynchronously");
        syncExec.shutdownNow();
    }

//     @Test
//     void cleanAsynchronously_executorSubmitThrowsRuntimeException_propagates() {
//         // GIVEN
//         RuntimeException submitException = new RuntimeException("submit failed");
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenThrow(submitException);
//         Instant now = Instant.parse("2023-06-15T08:30:00Z");
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> remover.cleanAsynchronously(now));
//         assertSame(submitException, thrown, "Exception from executor.submit should propagate unchanged");
//     }

    @Test
    void cleanAsynchronously_nullAlternateExecutorService_throwsNullPointerException() {
        // GIVEN
        when(mockContext.getAlternateExecutorService()).thenReturn(null);
        Instant now = Instant.parse("2024-12-31T23:59:59Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.cleanAsynchronously(now), "Calling cleanAsynchronously with a null executor should throw NPE");
    }

    @Test
    void cleanAsynchronously_nullInstant_throwsNullPointerException() {
        // GIVEN
        Instant now = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> remover.cleanAsynchronously(now), "Passing null Instant should result in NPE");
    }

    @Test
    void cleanAsynchronously_delayedExecution_futureNotDoneUntilRun() throws Exception {
        // GIVEN a custom executor that returns a CompletableFuture not yet completed
        DelayedExecutor delayedExecutor = new DelayedExecutor();
        when(mockContext.getAlternateExecutorService()).thenReturn(delayedExecutor);
        Instant now = Instant.parse("2025-05-20T10:15:30Z");
        // WHEN
        Future<?> future = remover.cleanAsynchronously(now);
        // THEN
        assertFalse(future.isDone(), "Future should not be done immediately after submission");
        assertEquals(1, delayedExecutor.tasks.size(), "Exactly one task should have been submitted");
        // Simulate execution
        Runnable task = delayedExecutor.tasks.get(0);
        task.run();
        // Complete the future that was returned by submit
        ((CompletableFuture<?>) future).complete(null);
        assertTrue(future.isDone(), "Future should be done after the task completes");
    }

    @Test
    void cleanAsynchronously_multipleCallsProduceIndependentFuturesAndInstants() throws Exception {
        // GIVEN a custom executor that records each runnable and returns a distinct CompletableFuture
        RecordingExecutor recExec = new RecordingExecutor();
        when(mockContext.getAlternateExecutorService()).thenReturn(recExec);
        Instant now1 = Instant.parse("2023-03-01T00:00:00Z");
        Instant now2 = Instant.parse("2023-03-02T00:00:00Z");
        // WHEN
        Future<?> f1 = remover.cleanAsynchronously(now1);
        Future<?> f2 = remover.cleanAsynchronously(now2);
        // THEN
        assertNotSame(f1, f2, "Each call should return a distinct Future instance");
        assertEquals(2, recExec.recorded.size(), "Two runnables must have been submitted");
        Instant extracted1 = extractInstantFromRunnable((Runnable) recExec.recorded.get(0));
        Instant extracted2 = extractInstantFromRunnable((Runnable) recExec.recorded.get(1));
        assertEquals(now1, extracted1, "First runnable must contain the first Instant");
        assertEquals(now2, extracted2, "Second runnable must contain the second Instant");
    }

//     @Test
//     void cleanAsynchronously_executorReturnsExceptionalFuture_propagatesException() throws Exception {
//         // GIVEN an executor that returns a Future already completed exceptionally
//         CompletableFuture<Void> exceptional = new CompletableFuture<>();
//         exceptional.completeExceptionally(new IllegalStateException("boom"));
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn((Future<?>) exceptional);
//         Instant now = Instant.parse("2024-01-01T00:00:00Z");
//         // WHEN
//         Future<?> future = remover.cleanAsynchronously(now);
//         // THEN
//         ExecutionException ee = assertThrows(ExecutionException.class, future::get, "Calling get() on the exceptional future should throw ExecutionException");
//         assertTrue(ee.getCause() instanceof IllegalStateException, "Cause of ExecutionException should be the original IllegalStateException");
//     }

//     @Test
//     void cleanAsynchronously_executorRejectsTask_propagatesRejectedExecutionException() {
//         // GIVEN an executor that throws RejectedExecutionException on submit
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenThrow(new RejectedExecutionException("rejected"));
//         Instant now = Instant.parse("2022-12-31T23:59:59Z");
//         // WHEN / THEN
//         assertThrows(RejectedExecutionException.class, () -> remover.cleanAsynchronously(now), "RejectedExecutionException should propagate out of cleanAsynchronously");
//     }

//     @Test
//     void cleanAsynchronously_executorSubmitReturnsNull_returnsNullFuture() {
//         // GIVEN an executor that returns null (non‑standard but allowed)
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn(null);
//         Instant now = Instant.parse("2026-07-15T12:30:00Z");
//         // WHEN
//         Future<?> result = remover.cleanAsynchronously(now);
//         // THEN
//         assertNull(result, "When executor.submit returns null, cleanAsynchronously should return null");
//     }

    @Test
    void cleanAsynchronously_nullContext_throwsNullPointerException() {
        // GIVEN a remover with no context set
        TimeBasedArchiveRemover removerNoContext = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
        Instant now = Instant.parse("2023-07-01T00:00:00Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> removerNoContext.cleanAsynchronously(now), "Calling cleanAsynchronously with a null context should throw NPE");
    }

    @Test
    void cleanAsynchronously_contextThrowsRuntimeException_propagates() {
        // GIVEN a context whose getAlternateExecutorService throws
        when(mockContext.getAlternateExecutorService()).thenThrow(new IllegalStateException("bad context"));
        Instant now = Instant.parse("2024-03-15T12:34:56Z");
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> remover.cleanAsynchronously(now));
        assertEquals("bad context", thrown.getMessage(), "Exception from context should be propagated unchanged");
    }

    @Test
    void cleanAsynchronously_ArhiveRemoverRunnableConstructorThrowsIllegalArgumentException() {
        // This test assumes that the inner runnable validates the Instant.
        // We pass an obviously invalid Instant (far before epoch) to trigger it.
        Instant invalid = Instant.parse("1960-01-01T00:00:00Z");
        assertThrows(IllegalArgumentException.class, () -> remover.cleanAsynchronously(invalid), "Constructor validation should cause IllegalArgumentException for an invalid Instant");
    }

//     @Test
//     void cleanAsynchronously_executorReturnsCancelledFuture() {
//         // GIVEN a Future that is already cancelled
//         Future<?> cancelledFuture = mock(Future.class);
//         when(cancelledFuture.isCancelled()).thenReturn(true);
//         when(cancelledFuture.isDone()).thenReturn(true);
//         when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn(cancelledFuture);
//         Instant now = Instant.parse("2025-11-11T11:11:11Z");
//         // WHEN
//         Future<?> result = remover.cleanAsynchronously(now);
//         // THEN
//         assertTrue(result.isCancelled(), "Returned Future should report cancelled");
//         assertTrue(result.isDone(), "Cancelled Future should also be done");
//     }
}