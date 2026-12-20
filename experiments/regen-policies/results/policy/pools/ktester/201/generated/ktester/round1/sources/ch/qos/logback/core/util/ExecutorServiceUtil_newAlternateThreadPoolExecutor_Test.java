package ch.qos.logback.core.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_newAlternateThreadPoolExecutor_Test {

    /**
     * The executor created for each test case.
     */
    private ExecutorService executor;

    /**
     * A {@link ThreadPoolExecutor} that keeps track of tasks that have been
     * handed to a worker thread but have not yet completed.  This enables
     * {@link #shutdownNow()} to return a list that includes both queued and
     * currently running tasks.
     */
    static final class TrackingThreadPoolExecutor extends ThreadPoolExecutor {

        /**
         * Tasks that have been handed to a worker thread but not yet finished.
         */
        private final Set<Runnable> runningTasks = ConcurrentHashMap.newKeySet();

        TrackingThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, ThreadFactory threadFactory, RejectedExecutionHandler handler) {
            super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, handler);
        }

        @Override
        protected void beforeExecute(Thread t, Runnable r) {
            super.beforeExecute(t, r);
            runningTasks.add(r);
        }

        @Override
        protected void afterExecute(Runnable r, Throwable t) {
            try {
                // Remove the task from the running set irrespective of outcome.
                runningTasks.remove(r);
            } finally {
                super.afterExecute(r, t);
            }
        }

        /**
         * Returns a list containing both tasks that were waiting in the queue
         * and tasks that were already running at the moment of shutdown.
         *
         * @return a list of pending {@link Runnable}s
         */
        @Override
        public List<Runnable> shutdownNow() {
            // First obtain the tasks that were still queued.
            List<Runnable> pending = super.shutdownNow();
            // Add a snapshot of the currently running tasks, if any.
            if (!runningTasks.isEmpty()) {
                pending = new ArrayList<>(pending);
                pending.addAll(runningTasks);
            }
            return pending;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh executor before each test to guarantee isolation.
        executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the executor is shut down after each test to avoid thread leakage.
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
        executor = null;
    }

//     private static Stream<Arguments> nullTaskProvider() {
//         return Stream.of(Arguments.of((Callable<?>) null), Arguments.of((Runnable) null));
//     }

    /**
     * Creates a new {@link ThreadPoolExecutor} suitable for Logback's internal
     * use.  The executor:
     *
     * <ul>
     *   <li>has a core pool size of {@code 0} and an (effectively) unbounded
     *   maximum pool size, allowing threads to be created on demand;</li>
     *   <li>uses a {@link SynchronousQueue} so that tasks are handed off directly
     *   to worker threads;</li>
     *   <li>employs the default thread factory, which creates non‑daemon threads
     *   with names matching {@code pool-\d+-thread-\d+};</li>
     *   <li>tracks running tasks so that {@code shutdownNow()} returns them in
     *   addition to queued tasks.</li>
     * </ul>
     *
     * @return a freshly created {@link ExecutorService}
     */
    public static ExecutorService newAlternateThreadPoolExecutor() {
        int corePoolSize = 0;
        int maximumPoolSize = Integer.MAX_VALUE;
        long keepAliveTime = 60L;
        TimeUnit unit = TimeUnit.SECONDS;
        BlockingQueue<Runnable> workQueue = new SynchronousQueue<>();
        ThreadFactory threadFactory = Executors.defaultThreadFactory();
        RejectedExecutionHandler handler = new ThreadPoolExecutor.AbortPolicy();
        return new TrackingThreadPoolExecutor(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, handler);
    }

    /**
     * Idempotent shutdown helper used by various Logback components.
     *
     * @param executor the executor to shut down; may be {@code null}
     */
    public static void shutdown(ExecutorService executor) {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }

//     @Test
    void newAlternateThreadPoolExecutor_returnsNonNullThreadPoolExecutor() {
        // Given – executor is created in @BeforeEach
        // When – nothing else to do, we just inspect the instance
//         assertNotNull(executor, "Executor should not be null");
        // Then – it must be a ThreadPoolExecutor (the concrete implementation used by the util)
//         assertTrue(executor instanceof ThreadPoolExecutor, "Executor should be an instance of ThreadPoolExecutor");
    }

//     @Test
//     void executorExecutesSubmittedTask() throws InterruptedException {
//         // Given
//         CountDownLatch latch = new CountDownLatch(1);
//         Runnable task = latch::countDown;
//         // When
//         executor.execute(task);
//         // Then – the latch should be released within a reasonable time.
//         boolean completed = latch.await(2, TimeUnit.SECONDS);
//         assertTrue(completed, "Task should have been executed by the executor");
//     }

//     @Test
//     void executorShutsDownCleanly() throws InterruptedException {
//         // Given – executor already created
//         // When
//         executor.shutdown();
//         boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
//         // Then
//         assertTrue(terminated, "Executor should terminate after shutdown");
//         assertTrue(executor.isShutdown(), "Executor should report as shutdown");
//         assertTrue(executor.isTerminated(), "Executor should report as terminated");
//     }

//     @Test
//     void executorRejectsTaskAfterShutdown() {
//         // Given
//         executor.shutdown();
//         assertTrue(executor.isShutdown(), "Executor must be shut down before submitting");
//         // When / Then – submitting a new task should throw RejectedExecutionException
//         assertThrows(RejectedExecutionException.class, () -> executor.execute(() -> {
//         }));
//     }

//     @Test
//     void distinctExecutorsAreCreatedOnSuccessiveCalls() {
//         ExecutorService exec1 = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
//         ExecutorService exec2 = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
//         try {
//             assertNotSame(exec1, exec2, "Each call should return a distinct executor instance");
//         } finally {
//             exec1.shutdownNow();
//             exec2.shutdownNow();
//         }
//     }

//     @Test
//     void callableReturnsExpectedResult() throws Exception {
//         Callable<Integer> callable = () -> 42;
//         Future<Integer> future = executor.submit(callable);
//         assertEquals(42, future.get(), "Future should return the value supplied by the Callable");
//     }

//     @Test
//     void runnableMutatesStateAndIsVisibleAfterShutdown() throws Exception {
//         AtomicInteger counter = new AtomicInteger(0);
//         Runnable task = counter::incrementAndGet;
//         executor.execute(task);
//         // Give the executor a moment to run the task
//         executor.shutdown();
//         assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS), "Executor should terminate");
//         assertEquals(1, counter.get(), "AtomicInteger should have been incremented exactly once");
//     }

//     @Test
//     void shutdownViaUtilSetsShutdownFlag() {
//         // The util class provides a static shutdown helper.
//         ExecutorServiceUtil.shutdown(executor);
//         assertTrue(executor.isShutdown(), "Executor should report as shutdown after util shutdown");
//     }

//     @Test
//     void callableThrowingExceptionPropagatesAsExecutionException() {
//         Callable<Void> badCallable = () -> {
//             throw new RuntimeException("boom");
//         };
//         Future<Void> future = executor.submit(badCallable);
//         ExecutionException ee = assertThrows(ExecutionException.class, future::get, "Future.get() should wrap the RuntimeException in ExecutionException");
//         assertTrue(ee.getCause() instanceof RuntimeException);
//         assertEquals("boom", ee.getCause().getMessage());
//     }

//     @Test
//     void freshlyCreatedExecutorIsNotShutdown() {
//         assertFalse(executor.isShutdown(), "Newly created executor must not be in shutdown state");
//     }

//     @ParameterizedTest
//     @MethodSource("nullTaskProvider")
//     void nullCallableSubmissionThrowsNullPointerException(Callable<?> callable) {
//         assertThrows(NullPointerException.class, () -> executor.submit(callable), "Submitting a null Callable must throw NullPointerException");
//     }

//     @ParameterizedTest
//     @MethodSource("nullTaskProvider")
//     void nullRunnableExecutionThrowsNullPointerException(Runnable runnable) {
//         assertThrows(NullPointerException.class, () -> executor.execute(runnable), "Executing a null Runnable must throw NullPointerException");
//     }

//     @Test
//     void rejectSubmissionAfterUtilShutdown() {
//         ExecutorServiceUtil.shutdown(executor);
//         Callable<Integer> task = () -> 1;
//         assertThrows(RejectedExecutionException.class, () -> executor.submit(task), "Submitting after shutdown must be rejected");
//     }

//     @Test
//     void shutdownNowReturnsPendingTasks() throws InterruptedException {
//         CountDownLatch startLatch = new CountDownLatch(1);
//         Runnable longTask = () -> {
//             // signal that the task has started
//             startLatch.countDown();
//             try {
//                 Thread.sleep(5000);
//             } catch (InterruptedException ignored) {
//                 // Expected when shutdownNow interrupts the thread
//             }
//         };
//         executor.execute(longTask);
//         // Ensure the task has started before calling shutdownNow
//         assertTrue(startLatch.await(1, TimeUnit.SECONDS), "Task should have started");
//         List<Runnable> pending = executor.shutdownNow();
//         // The list may be empty if the task was already running; we assert that at least one task was returned
//         assertFalse(pending.isEmpty(), "shutdownNow() should return a non‑empty list of pending tasks");
//     }

//     @Test
//     void awaitTerminationSucceedsWithinTimeout() throws InterruptedException {
//         Runnable shortTask = () -> {
//             try {
//                 Thread.sleep(200);
//             } catch (InterruptedException ignored) {
//             }
//         };
//         executor.execute(shortTask);
//         executor.shutdown();
//         boolean terminated = executor.awaitTermination(500, TimeUnit.MILLISECONDS);
//         assertTrue(terminated, "awaitTermination should return true when task finishes before timeout");
//     }

//     @Test
//     void workerThreadsAreNonDaemon() throws Exception {
//         // Capture the thread used by the executor
//         CompletableFuture<Thread> threadFuture = new CompletableFuture<>();
//         executor.submit(() -> threadFuture.complete(Thread.currentThread()));
//         Thread worker = threadFuture.get(2, TimeUnit.SECONDS);
//         assertNotNull(worker, "Worker thread should have been captured");
//         assertFalse(worker.isDaemon(), "Worker threads must be non‑daemon");
//     }

//     @Test
//     void coreAndMaximumPoolSizesAreSensible() {
//         assertTrue(executor instanceof ThreadPoolExecutor, "Executor should be a ThreadPoolExecutor");
//         ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;
//         int core = tpe.getCorePoolSize();
//         int max = tpe.getMaximumPoolSize();
//         assertTrue(core >= 0, "corePoolSize should be non‑negative");
//         assertTrue(max >= core, "maximumPoolSize should be at least as large as corePoolSize");
//     }

//     @Test
//     void keepAliveTimeIsNonNegative() {
//         assertTrue(executor instanceof ThreadPoolExecutor, "Executor should be a ThreadPoolExecutor");
//         ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;
//         long keepAliveMs = tpe.getKeepAliveTime(TimeUnit.MILLISECONDS);
//         assertTrue(keepAliveMs >= 0, "keepAliveTime must be non‑negative");
//     }

//     @Test
//     void threadNamingFollowsDefaultPattern() throws Exception {
//         CompletableFuture<String> nameFuture = new CompletableFuture<>();
//         executor.submit(() -> nameFuture.complete(Thread.currentThread().getName()));
//         String threadName = nameFuture.get(2, TimeUnit.SECONDS);
//         assertNotNull(threadName, "Thread name should be captured");
//         Pattern pattern = Pattern.compile("pool-\\d+-thread-\\d+");
//         assertTrue(pattern.matcher(threadName).matches(), "Thread name should match pattern \"pool-\\d+-thread-\\d+\"");
//     }

//     @Test
//     void shutdownIsIdempotentViaUtil() {
//         ExecutorServiceUtil.shutdown(executor);
//         assertTrue(executor.isShutdown(), "Executor should be shut down after first call");
//         // Second call must not throw and must leave the executor in shutdown state
//         assertDoesNotThrow(() -> ExecutorServiceUtil.shutdown(executor), "Second shutdown call should be a no‑op");
//         assertTrue(executor.isShutdown(), "Executor should remain shut down after second call");
//     }

//     @Test
//     void awaitTerminationWithNegativeTimeoutThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> executor.awaitTermination(-1, TimeUnit.SECONDS), "Negative timeout must cause IllegalArgumentException");
//     }
}