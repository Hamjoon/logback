package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class ContextBase_getAlternateExecutorService_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it only initialises internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Shut down the alternate executor (if it has been created) to avoid thread‑leaks.
        ExecutorService exec = context.getAlternateExecutorService();
        if (exec != null && !exec.isShutdown()) {
            exec.shutdownNow();
        }
    }

    @Test
    void alternateExecutorService_isCreatedAndSingleton() {
        // First call – should create a new executor.
        ExecutorService first = context.getAlternateExecutorService();
        assertNotNull(first, "First call should return a non‑null executor");
        // Second call – should return the same instance.
        ExecutorService second = context.getAlternateExecutorService();
        assertSame(first, second, "Subsequent calls must return the same executor instance");
    }

    @Test
    void alternateExecutorService_threadsAreDaemon() throws InterruptedException {
        ExecutorService exec = context.getAlternateExecutorService();
        // Use a latch so the test thread can wait until the worker thread records its daemon flag.
        CountDownLatch latch = new CountDownLatch(1);
        List<Thread> workerThreads = new ArrayList<>(1);
        exec.execute(() -> {
            // Capture the current thread.
            workerThreads.add(Thread.currentThread());
            // signal that the thread has run
            latch.countDown();
        });
        // Wait for the task to complete (with a reasonable timeout to avoid hanging tests).
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Worker thread did not finish in time");
        assertEquals(1, workerThreads.size(), "Exactly one worker thread should have been captured");
        Thread worker = workerThreads.get(0);
        assertTrue(worker.isDaemon(), "Threads created by the alternate executor must be daemon threads");
    }

    /**
     * Verify that concurrent calls to {@code getAlternateExecutorService()}
     * all receive the same executor instance.
     */
    @Test
    void alternateExecutorService_threadSafety_concurrentCalls() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService[] results = new ExecutorService[THREAD_COUNT];
        CountDownLatch ready = new CountDownLatch(THREAD_COUNT);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREAD_COUNT);
        for (int i = 0; i < THREAD_COUNT; i++) {
            final int idx = i;
            new Thread(() -> {
                // signal that this thread is ready
                ready.countDown();
                try {
                    // wait for the go‑signal
                    start.await();
                    results[idx] = context.getAlternateExecutorService();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            }).start();
        }
        // Ensure all threads are ready before releasing them simultaneously.
        assertTrue(ready.await(5, TimeUnit.SECONDS), "Threads did not become ready in time");
        // fire!
        start.countDown();
        assertTrue(done.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        // All returned references must be non‑null and identical.
        ExecutorService first = results[0];
        assertNotNull(first, "Executor should not be null");
        for (int i = 1; i < THREAD_COUNT; i++) {
            assertSame(first, results[i], "All threads must receive the same executor instance");
        }
    }

    /**
     * After {@code reset()} the cached executor must be cleared,
     * causing a fresh instance to be created on the next call.
     */
    @Test
    void alternateExecutorService_afterResetCreatesNewInstance() {
        ExecutorService first = context.getAlternateExecutorService();
        assertNotNull(first, "First executor must be non‑null");
        // Reset the context – expected to clear the cached executor.
        context.reset();
        ExecutorService second = context.getAlternateExecutorService();
        assertNotNull(second, "Second executor must be non‑null after reset");
        assertNotSame(first, second, "Executor after reset should be a new instance");
    }

    /**
     * When the executor has been shut down, {@code getAlternateExecutorService()}
     * must still return the same (shut‑down) instance – it never recreates it.
     */
    @Test
    void alternateExecutorService_afterShutdownReturnsSameInstance() {
        ExecutorService exec = context.getAlternateExecutorService();
        // graceful shutdown
        exec.shutdown();
        ExecutorService again = context.getAlternateExecutorService();
        assertSame(exec, again, "Method must return the same instance even after shutdown");
        assertTrue(exec.isShutdown(), "Returned executor should report being shut down");
    }

    /**
     * {@code getExecutorService()} and {@code getAlternateExecutorService()}
     * must each lazily create their own executor; the two instances must differ.
     */
    @Test
    void alternateExecutorService_isDistinctFrom_getExecutorService() {
        ExecutorService alt = context.getAlternateExecutorService();
        ExecutorService regular = context.getExecutorService();
        assertNotNull(alt, "Alternate executor must be non‑null");
        assertNotNull(regular, "Regular executor must be non‑null");
        assertNotSame(alt, regular, "The two executors must be distinct instances");
    }

    /**
     * Verify that the concrete type returned by {@code getAlternateExecutorService()}
     * is a {@link ThreadPoolExecutor} (or a subclass thereof), as produced by
     * {@link ExecutorServiceUtil#newAlternateThreadPoolExecutor()}.
     */
    @Test
    void alternateExecutorService_typeVerification() {
        ExecutorService exec = context.getAlternateExecutorService();
        assertTrue(exec instanceof ThreadPoolExecutor, "Alternate executor should be an instance of ThreadPoolExecutor");
    }

    /**
     * Stress test: run {@code reset()} concurrently with multiple calls to
     * {@code getAlternateExecutorService()}. The method must never throw
     * {@link NullPointerException} and must end up with exactly one executor
     * instance (all non‑null returns refer to the same object).
     */
    @Test
    void alternateExecutorService_concurrentResetRaceCondition() throws Exception {
        final int CALLER_THREADS = 15;
        List<ExecutorService> observed = Collections.synchronizedList(new ArrayList<>());
        // callers + reset thread
        CountDownLatch ready = new CountDownLatch(CALLER_THREADS + 1);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(CALLER_THREADS + 1);
        // Thread that repeatedly calls reset()
        Thread resetThread = new Thread(() -> {
            ready.countDown();
            try {
                start.await();
                // Call reset a few times to increase the chance of a race.
                for (int i = 0; i < 5; i++) {
                    context.reset();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                done.countDown();
            }
        });
        resetThread.start();
        // Caller threads that invoke getAlternateExecutorService()
        for (int i = 0; i < CALLER_THREADS; i++) {
            new Thread(() -> {
                ready.countDown();
                try {
                    start.await();
                    ExecutorService es = context.getAlternateExecutorService();
                    if (es != null) {
                        observed.add(es);
                    }
                } catch (Exception e) {
                    // Capture any unexpected exception for later assertion.
                    throw new RuntimeException(e);
                } finally {
                    done.countDown();
                }
            }).start();
        }
        // Ensure all threads are ready.
        assertTrue(ready.await(5, TimeUnit.SECONDS), "Threads did not become ready in time");
        // Release them simultaneously.
        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS), "Threads did not finish in time");
        // At least one executor should have been observed.
        assertFalse(observed.isEmpty(), "At least one executor instance should have been returned");
        // All observed instances must be the same object.
        Set<ExecutorService> distinct = new HashSet<>(observed);
        assertEquals(1, distinct.size(), "Exactly one distinct executor instance must exist despite concurrent reset");
        // Verify that the single instance is still functional (e.g., can accept a task).
        ExecutorService theExec = distinct.iterator().next();
        CountDownLatch taskLatch = new CountDownLatch(1);
        theExec.execute(taskLatch::countDown);
        assertTrue(taskLatch.await(5, TimeUnit.SECONDS), "Executor should still accept tasks after race");
    }
}
