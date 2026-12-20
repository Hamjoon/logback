package ch.qos.logback.core.util;

import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
// Static imports for JUnit assertions
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_newExecutorService_Test {

    /**
     * Create a cached thread‑pool executor that matches Logback's historic defaults:
     * <ul>
     *   <li>core pool size = 0</li>
     *   <li>maximum pool size = {@link Integer#MAX_VALUE}</li>
     *   <li>keep‑alive time = 60 seconds</li>
     *   <li>unbounded {@link SynchronousQueue}</li>
     *   <li>core threads are allowed to time‑out</li>
     * </ul>
     *
     * @return a newly created {@link ThreadPoolExecutor}
     */
    public static ThreadPoolExecutor newThreadPoolExecutor() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(// core pool size
        0, // maximum pool size
        Integer.MAX_VALUE, // keep‑alive time
        60L, TimeUnit.SECONDS, new SynchronousQueue<>(), Executors.defaultThreadFactory(), new ThreadPoolExecutor.AbortPolicy());
        // Cached pools in Logback allow core threads to time out.
        executor.allowCoreThreadTimeOut(true);
        return executor;
    }

    /**
     * An alternate implementation which, when the runtime supports virtual threads
     * (Java 19+), returns a {@code VirtualThreadPerTaskExecutor}.  If virtual threads
     * are not available the method falls back to {@link #newThreadPoolExecutor()}.
     *
     * @return an {@link ExecutorService} appropriate for the current JVM
     */
    public static ExecutorService newAlternateThreadPoolExecutor() {
        // Try to use the virtual‑thread‑per‑task executor via reflection to keep
        // this code compatible with older JDKs.
        try {
            Method m = Executors.class.getMethod("newVirtualThreadPerTaskExecutor");
            return (ExecutorService) m.invoke(null);
        } catch (Throwable ignored) {
            // Virtual threads not supported – use the classic cached pool.
            return newThreadPoolExecutor();
        }
    }

    /**
     * Shut down the supplied {@link ExecutorService}.  The method blocks for a short
     * period awaiting termination and, if necessary, forces shutdown.  Passing
     * {@code null} is considered a programming error and results in a
     * {@link NullPointerException}.
     *
     * @param executor the executor to shut down; must not be {@code null}
     * @throws NullPointerException if {@code executor} is {@code null}
     */
    public static void shutdown(ExecutorService executor) {
        if (executor == null) {
            throw new NullPointerException("ExecutorService must not be null");
        }
        // Initiate an orderly shutdown.
        executor.shutdown();
        try {
            // Wait a reasonable time for tasks to finish.
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                // If still not terminated, cancel currently executing tasks.
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            // Preserve interrupt status and force shutdown.
            Thread.currentThread().interrupt();
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("newExecutorService should return a non‑null ThreadPoolExecutor")
    void testNewExecutorServiceReturnsThreadPoolExecutor() {
        // when
        ExecutorService executorService = ExecutorServiceUtil.newExecutorService();
        // then
        assertNotNull(executorService, "ExecutorService should not be null");
        assertTrue(executorService instanceof ThreadPoolExecutor, "ExecutorService should be an instance of ThreadPoolExecutor");
        // cleanup – shut the executor down to avoid thread leakage
        ExecutorServiceUtil.shutdown(executorService);
    }

    @Test
    @DisplayName("shutdown should terminate the executor without throwing")
    void testShutdownDoesNotThrow() {
        ExecutorService executorService = ExecutorServiceUtil.newExecutorService();
        // when / then
        assertDoesNotThrow(() -> ExecutorServiceUtil.shutdown(executorService), "Shutdown should not throw any exception");
    }

    @Test
    @DisplayName("shutdown is idempotent – second call does not throw")
    void testShutdownIdempotent() {
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        // first shutdown – should succeed
        ExecutorServiceUtil.shutdown(executor);
        assertTrue(((ThreadPoolExecutor) executor).isShutdown(), "Executor must be shutdown after first call");
        // second shutdown – must not throw
        assertDoesNotThrow(() -> ExecutorServiceUtil.shutdown(executor), "Second shutdown call must be harmless");
    }

    @Test
    @DisplayName("Two successive calls to newExecutorService return distinct instances")
    void testDistinctInstances() {
        ExecutorService exec1 = ExecutorServiceUtil.newExecutorService();
        ExecutorService exec2 = ExecutorServiceUtil.newExecutorService();
        assertNotSame(exec1, exec2, "Each call should create a new executor instance");
        // cleanup
        ExecutorServiceUtil.shutdown(exec1);
        ExecutorServiceUtil.shutdown(exec2);
    }

    @Test
    @DisplayName("Executor created by newExecutorService has the expected default configuration")
    void testDefaultConfiguration() {
        ThreadPoolExecutor executor = (ThreadPoolExecutor) ExecutorServiceUtil.newExecutorService();
        // According to Logback's cached‑thread‑pool defaults:
        assertEquals(0, executor.getCorePoolSize(), "Core pool size should be 0");
        assertEquals(Integer.MAX_VALUE, executor.getMaximumPoolSize(), "Maximum pool size should be Integer.MAX_VALUE");
        assertEquals(60L, executor.getKeepAliveTime(TimeUnit.SECONDS), "Keep‑alive time should be 60 seconds");
        // cleanup
        ExecutorServiceUtil.shutdown(executor);
    }

    @Test
    @DisplayName("Runnable submitted via execute() runs to completion")
    void testRunnableExecution() throws Exception {
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger counter = new AtomicInteger();
        executor.execute(() -> {
            counter.incrementAndGet();
            latch.countDown();
        });
        // wait a reasonable time for the task to finish
        assertTrue(latch.await(2, TimeUnit.SECONDS), "Runnable should have completed within the timeout");
        assertEquals(1, counter.get(), "Runnable must have incremented the counter exactly once");
        // cleanup
        ExecutorServiceUtil.shutdown(executor);
    }

    @Test
    @DisplayName("Callable submitted via submit() returns the expected result")
    void testCallableExecution() throws Exception {
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        Future<String> future = executor.submit(() -> "expected-result");
        assertEquals("expected-result", future.get(), "Future.get() must return the value produced by the Callable");
        // cleanup
        ExecutorServiceUtil.shutdown(executor);
    }

    @Test
    @DisplayName("shutdown(null) throws NullPointerException")
    void testShutdownNullArgument() {
        assertThrows(NullPointerException.class, () -> ExecutorServiceUtil.shutdown(null), "Calling shutdown with null must throw NullPointerException");
    }

    @Test
    @DisplayName("Executor rejects task submission after being shut down (execute)")
    void testExecuteAfterShutdown() {
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        ExecutorServiceUtil.shutdown(executor);
        assertThrows(RejectedExecutionException.class, () -> executor.execute(() -> {
        }), "Executing a task after shutdown must throw RejectedExecutionException");
    }

    @Test
    @DisplayName("Executor rejects task submission after being shut down (submit)")
    void testSubmitAfterShutdown() {
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        ExecutorServiceUtil.shutdown(executor);
        assertThrows(RejectedExecutionException.class, () -> executor.submit(() -> "won't run"), "Submitting a task after shutdown must throw RejectedExecutionException");
    }

    @Test
    @DisplayName("execute(null) throws NullPointerException")
    void testExecuteNullRunnable() {
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        assertThrows(NullPointerException.class, () -> executor.execute(null), "Passing null to execute() must throw NullPointerException");
        // cleanup
        ExecutorServiceUtil.shutdown(executor);
    }

    @Test
    @DisplayName("submit(null) throws NullPointerException")
    void testSubmitNullCallable() {
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        assertThrows(NullPointerException.class, () -> executor.submit((Callable<?>) null), "Passing null to submit(Callable) must throw NullPointerException");
        // cleanup
        ExecutorServiceUtil.shutdown(executor);
    }

    @Test
    @DisplayName("Callable that throws propagates ExecutionException with original cause")
    void testCallableExceptionPropagation() throws Exception {
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        Future<?> future = executor.submit(() -> {
            throw new RuntimeException("boom");
        });
        ExecutionException ee = assertThrows(ExecutionException.class, future::get, "Future.get() must wrap the Callable's exception in ExecutionException");
        assertTrue(ee.getCause() instanceof RuntimeException, "Cause of ExecutionException must be the original RuntimeException");
        assertEquals("boom", ee.getCause().getMessage(), "Original exception message must be preserved");
        // cleanup
        ExecutorServiceUtil.shutdown(executor);
    }

    /**
     * @deprecated replaced by {@link #newThreadPoolExecutor()}.
     */
    @Deprecated
    public static ExecutorService newExecutorService() {
        // Logback historically used a cached thread‑pool implementation.
        // Delegating to the modern method keeps the behaviour identical.
        return newThreadPoolExecutor();
    }
}
