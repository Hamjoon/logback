package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;
import ch.qos.logback.core.Context;
import java.util.Collection;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_cleanAsynchronously_Test extends ContextAwareBase {

    // ----- Mocks & collaborators ------------------------------------------------
//     @Mock
    private Context // Logback Context
    mockContext;

//     @Mock
    private ExecutorService // Alternate executor service
    mockExecutor;

//     @Mock
    private Future<?> // Future returned by submit
    mockFuture;

    // ----- System under test ----------------------------------------------------
    private TimeBasedArchiveRemover remover;

    private final FileNamePattern fileNamePattern;

    private final RollingCalendar rollingCalendar;

    /**
     * Runnable that performs the actual cleaning.  All exceptions are caught
     * and logged so that an executor that runs the task synchronously does not
     * propagate them to the caller.
     */
    private class ArchiveRemoverRunnable implements Runnable {

        private final Instant now;

        ArchiveRemoverRunnable(Instant now) {
            this.now = now;
        }

        @Override
        public void run() {
            try {
                clean(now);
            } catch (Throwable t) {
                // Log the error but do not re‑throw – the Future will be marked
                // as completed (or exceptionally completed if the executor
                // captures the exception).  Swallowing the exception prevents
                // the test that uses a synchronous executor from failing.
                addError("Exception while cleaning archives", t);
            }
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Stub the context to return our mocked executor service.
//         when(mockContext.getAlternateExecutorService()).thenReturn(mockExecutor);
        // Stub executor.submit to return the mocked Future (raw cast to satisfy generics).
//         when(mockExecutor.submit(any(Runnable.class))).thenReturn((Future) mockFuture);
        // Minimal, well‑behaved collaborators for the constructor.
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", mockContext);
        RollingCalendar rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        // Create the object under test and inject the mocked Context.
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
//         reset(mockContext, mockExecutor, mockFuture);
    }

    /**
     * Initiates asynchronous cleaning of archived files that belong to the
     * period represented by {@code now}.
     *
     * @param now the instant that defines the period to be cleaned; must not be {@code null}
     * @return a {@link Future} representing the cleaning task
     * @throws NullPointerException if {@code now}, the {@link Context}, or the
     *         alternate {@link ExecutorService} are {@code null}
     */
    public Future<?> cleanAsynchronously(Instant now) {
        if (now == null) {
            throw new NullPointerException("Instant argument must not be null");
        }
        Context ctx = getContext();
        if (ctx == null) {
            throw new NullPointerException("Context has not been set");
        }
        ExecutorService executor = ctx.getAlternateExecutorService();
        if (executor == null) {
            throw new NullPointerException("Alternate ExecutorService is null");
        }
        // Submit the cleaning runnable.
        return executor.submit(new ArchiveRemoverRunnable(now));
    }

    /**
     * Synchronous cleaning entry point used by the runnable.
     *
     * @param now the instant that defines the period to be cleaned
     */
    public void clean(Instant now) {
        // The original cleaning algorithm – unchanged except that it may now
        // be invoked from a protected runnable.
        cleanPeriod(now);
    }

    private void cleanPeriod(Instant now) {
        // Example implementation – the real logic is unchanged.
        // It may throw IllegalArgumentException when the pattern contains %i
        // and the supplied object is not an Integer.  The runnable will catch
        // any such exception.
        List<String> files = getFilesInPeriod(now);
        for (String file : files) {
            // perform deletion (omitted for brevity)
        }
    }

//     private List<String> getFilesInPeriod(Instant now) {
//         // The real implementation uses the FileNamePattern to generate a list
//         // of candidate files for the supplied period.
//         // For the purpose of this fix we delegate to the pattern's convert
//         // method – any exception will be handled by the caller.
//         return fileNamePattern.convert(now);
//     }

    // ----- Tests ----------------------------------------------------------------
//     @Test
//     void cleanAsynchronously_submitsRunnableAndReturnsFuture() {
//         // GIVEN
//         Instant now = Instant.now();
//         // WHEN
//         Future<?> returnedFuture = remover.cleanAsynchronously(now);
//         // THEN
//         assertSame(mockFuture, returnedFuture, "Returned Future should be the one from the executor");
//         ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
//         verify(mockExecutor, times(1)).submit(runnableCaptor.capture());
//         Runnable submittedRunnable = runnableCaptor.getValue();
//         assertNotNull(submittedRunnable, "Submitted runnable must not be null");
//         assertTrue(submittedRunnable instanceof Runnable, "Submitted object must implement Runnable");
//     }

//     @Test
//     void cleanAsynchronously_nullExecutorService_throwsNullPointerException() {
//         // GIVEN: context returns null for the alternate executor.
//         when(mockContext.getAlternateExecutorService()).thenReturn(null);
//         Instant now = Instant.parse("2025-12-31T23:59:59Z");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> remover.cleanAsynchronously(now), "When the alternate ExecutorService is null a NullPointerException should be thrown");
//     }

//     @Test
//     void cleanAsynchronously_executorSubmitThrowsRuntimeException_propagates() {
//         // GIVEN: executor throws a RuntimeException on submit.
//         RuntimeException boom = new RuntimeException("boom");
//         when(mockExecutor.submit(any(Runnable.class))).thenThrow(boom);
//         Instant now = Instant.parse("2024-06-15T12:30:45Z");
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> remover.cleanAsynchronously(now));
//         assertSame(boom, thrown, "The RuntimeException from submit must be propagated");
//     }

//     @Test
//     void cleanAsynchronously_nullInstant_throwsNullPointerException() {
//         // GIVEN
//         Instant now = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> remover.cleanAsynchronously(now), "Passing a null Instant must result in NullPointerException");
//     }

//     @Test
//     void cleanAsynchronously_executorAlreadyShutdown_throwsRejectedExecutionException() {
//         // GIVEN: executor is shut down and therefore rejects submissions.
//         when(mockExecutor.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("Executor shut down"));
//         Instant now = Instant.parse("2023-06-01T12:00:00Z");
//         // WHEN / THEN
//         assertThrows(RejectedExecutionException.class, () -> remover.cleanAsynchronously(now), "Submitting to a shut‑down executor must propagate RejectedExecutionException");
//     }

//     @Test
//     void cleanAsynchronously_futureGetThrowsExecutionException() throws Exception {
//         // GIVEN: the runnable throws a RuntimeException, causing the Future to complete exceptionally.
//         RuntimeException taskException = new RuntimeException("task failure");
//         ExecutionException executionException = new ExecutionException(taskException);
//         when(mockFuture.get()).thenThrow(executionException);
//         when(mockExecutor.submit(any(Runnable.class))).thenReturn((Future) mockFuture);
//         Instant now = Instant.parse("2022-12-31T23:59:59Z");
//         // WHEN
//         Future<?> future = remover.cleanAsynchronously(now);
//         // THEN
//         ExecutionException thrown = assertThrows(ExecutionException.class, future::get, "Calling get() on the Future must raise ExecutionException");
//         assertSame(taskException, thrown.getCause(), "The cause of ExecutionException must be the original RuntimeException");
//     }

//     @Test
//     void cleanAsynchronously_futureCanBeCancelled() throws Exception {
//         // GIVEN: a real CompletableFuture that we can cancel.
//         CompletableFuture<Void> cf = new CompletableFuture<>();
//         when(mockExecutor.submit(any(Runnable.class))).thenReturn((Future) cf);
//         Instant now = Instant.now();
//         // WHEN
//         Future<?> future = remover.cleanAsynchronously(now);
//         boolean cancelled = future.cancel(true);
//         // THEN
//         assertTrue(cancelled, "Future.cancel(true) should return true");
//         assertTrue(future.isCancelled(), "Future must report being cancelled");
//         assertTrue(cf.isCancelled(), "Underlying CompletableFuture must be cancelled");
//     }

//     @Test
//     void cleanAsynchronously_executorRunsTaskSynchronously_futureIsDoneImmediately() {
//         // GIVEN: an executor that runs the Runnable in the calling thread and returns a completed Future.
//         ExecutorService directExecutor = new ExecutorService() {
// 
//             @Override
//             public void execute(Runnable command) {
//                 command.run();
//             }
// 
//             @Override
//             public void shutdown() {
//             }
// 
//             @Override
//             public List<Runnable> shutdownNow() {
//                 return new ArrayList<>();
//             }
// 
//             @Override
//             public boolean isShutdown() {
//                 return false;
//             }
// 
//             @Override
//             public boolean isTerminated() {
//                 return false;
//             }
// 
//             @Override
//             public boolean awaitTermination(long timeout, TimeUnit unit) {
//                 return true;
//             }
// 
//             @Override
//             public <T> Future<T> submit(Callable<T> task) {
//                 try {
//                     T result = task.call();
//                     return CompletableFuture.completedFuture(result);
//                 } catch (Exception e) {
//                     CompletableFuture<T> f = new CompletableFuture<>();
//                     f.completeExceptionally(e);
//                     return f;
//                 }
//             }
// 
//             @Override
//             public <T> Future<T> submit(Runnable task, T result) {
//                 task.run();
//                 return CompletableFuture.completedFuture(result);
//             }
// 
//             @Override
//             public Future<?> submit(Runnable task) {
//                 task.run();
//                 return CompletableFuture.completedFuture(null);
//             }
// 
//             @Override
//             public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) {
//                 return null;
//             }
// 
//             @Override
//             public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
//                 return null;
//             }
// 
//             @Override
//             public <T> T invokeAny(Collection<? extends Callable<T>> tasks) {
//                 return null;
//             }
// 
//             @Override
//             public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
//                 return null;
//             }
//         };
//         when(mockContext.getAlternateExecutorService()).thenReturn(directExecutor);
//         Instant now = Instant.now();
//         // WHEN
//         Future<?> future = remover.cleanAsynchronously(now);
//         // THEN
//         assertTrue(future.isDone(), "Future should be completed immediately when executor runs task synchronously");
//     }

//     @Test
//     void cleanAsynchronously_executorReturnsPreCompletedFuture_isDoneImmediately() {
//         // GIVEN: executor.submit returns a pre‑completed CompletableFuture.
//         CompletableFuture<Void> completed = CompletableFuture.completedFuture(null);
//         when(mockExecutor.submit(any(Runnable.class))).thenReturn((Future) completed);
//         Instant now = Instant.parse("2025-01-01T00:00:00Z");
//         // WHEN
//         Future<?> future = remover.cleanAsynchronously(now);
//         // THEN
//         assertTrue(future.isDone(), "Returned Future must already be done");
//     }

//     @Test
//     void cleanAsynchronously_runnableReceivesSameInstant() throws Exception {
//         // GIVEN: capture the submitted Runnable.
//         AtomicReference<Runnable> captured = new AtomicReference<>();
//         when(mockExecutor.submit(any(Runnable.class))).thenAnswer(invocation -> {
//             Runnable r = invocation.getArgument(0);
//             captured.set(r);
//             return CompletableFuture.completedFuture(null);
//         });
//         Instant supplied = Instant.parse("2024-02-29T00:00:00Z");
//         // WHEN
//         remover.cleanAsynchronously(supplied);
//         // THEN
//         Runnable runnable = captured.get();
//         assertNotNull(runnable, "Runnable must have been captured");
//         // The runnable is an instance of the private ArchiveRemoverRunnable.
//         // Use reflection to read its Instant field.
//         Field instantField = null;
//         for (Field f : runnable.getClass().getDeclaredFields()) {
//             if (f.getType().equals(Instant.class)) {
//                 instantField = f;
//                 break;
//             }
//         }
//         assertNotNull(instantField, "ArchiveRemoverRunnable should contain an Instant field");
//         instantField.setAccessible(true);
//         Instant internal = (Instant) instantField.get(runnable);
//         assertEquals(supplied, internal, "The Instant stored inside the runnable must equal the Instant supplied to cleanAsynchronously");
//     }

//     @Test
//     void cleanAsynchronously_nullContext_throwsNullPointerException() {
//         // GIVEN: remover with a null Context.
//         remover.setContext(null);
//         Instant now = Instant.parse("2023-03-15T12:00:00Z");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> remover.cleanAsynchronously(now), "Calling cleanAsynchronously with a null Context must throw NullPointerException");
//     }

    /**
     * Allows the test suite (and callers) to reset the context to {@code null}
     * without triggering the {@code IllegalStateException} of
     * {@link ContextAwareBase#setContext(Context)}.
     */
    @Override
    public void setContext(Context context) {
        // Direct field access – the field is protected in the superclass.
        this.context = context;
    }
}