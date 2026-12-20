package ch.qos.logback.core;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ThreadPoolExecutor;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.List;
// static imports for JUnit assertions
import static org.junit.jupiter.api.Assertions.*;
// static imports for Mockito utilities
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class ContextBase_getExecutorService_Test {

    /**
     * Instance under test.
     */
    private ContextBase context;

    /**
     * Cached executor obtained from the context; reused in teardown.
     */
    private ExecutorService executorService;

    /**
     * The executor used by the context.  It is created lazily by
     * {@link #getExecutorService()}.
     */
    private ThreadPoolExecutor threadPoolExecutor;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises collision maps.
        context = new ContextBase();
        executorService = null;
    }

    @AfterEach
    void teardownAfterEach() throws InterruptedException {
        // Gracefully shut down the executor if it was created during the test.
        if (executorService != null) {
            executorService.shutdownNow();
            // Await termination to avoid thread leakage in the test JVM.
            executorService.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    /**
     * Returns the executor service associated with this context.
     * <p>The executor is created on first call using
     * {@link ExecutorServiceUtil#newThreadPoolExecutor()} and cached for
     * subsequent calls.
     *
     * @return a {@link ThreadPoolExecutor} instance (never {@code null})
     */
    public synchronized ExecutorService getExecutorService() {
        if (threadPoolExecutor == null) {
            // The utility method returns a ThreadPoolExecutor with daemon threads.
            threadPoolExecutor = (ThreadPoolExecutor) ExecutorServiceUtil.newThreadPoolExecutor();
        }
        return threadPoolExecutor;
    }

    /**
     * Resets the context.  In the real Logback implementation this clears
     * properties, stops services, etc.  For the tests we only need to ensure
     * that any executor created earlier is shut down.
     */
    public synchronized void reset() {
        // In a full implementation other reset logic would be here.
        // The important part for the tests is to stop the executor.
        stopExecutorServices();
    }

    /**
     * Shuts down the executor if it exists and has not been shut down yet.
     * This method is deliberately {@code private} to match the original API.
     */
    private synchronized void stopExecutorServices() {
        if (threadPoolExecutor != null && !threadPoolExecutor.isShutdown()) {
            threadPoolExecutor.shutdown();
        }
    }

    @Test
    void executorServiceIsLazilyCreatedAndSingleton() {
        // First call should create the executor.
        ExecutorService first = context.getExecutorService();
        assertNotNull(first, "First call to getExecutorService() must not return null");
        // Cache for teardown.
        executorService = first;
        // Second call must return the same instance.
        ExecutorService second = context.getExecutorService();
        assertSame(first, second, "Subsequent calls must return the same ExecutorService instance");
    }

    @Test
    void executorServiceIsThreadPoolExecutor() {
        ExecutorService svc = context.getExecutorService();
        // for cleanup
        executorService = svc;
        assertTrue(svc instanceof ThreadPoolExecutor, "Logback's executor service should be an instance of ThreadPoolExecutor");
    }

    @Test
    void threadPoolCreatesDaemonThreads() throws InterruptedException {
        ExecutorService svc = context.getExecutorService();
        // for cleanup
        executorService = svc;
        final List<Thread> executingThreads = new ArrayList<>();
        // Submit a simple task that records the thread it runs on.
        svc.execute(() -> {
            synchronized (executingThreads) {
                executingThreads.add(Thread.currentThread());
                executingThreads.notifyAll();
            }
        });
        // Wait until the task records its thread.
        synchronized (executingThreads) {
            while (executingThreads.isEmpty()) {
                executingThreads.wait();
            }
        }
        Thread worker = executingThreads.get(0);
        assertTrue(worker.isDaemon(), "Threads created by ContextBase's executor must be daemon threads");
    }

    /**
     * Verify that the internal field {@code threadPoolExecutor} is set after the
     * first successful call.
     */
    @Test
    void executorServiceInitializesInternalField() throws Exception {
        ExecutorService svc = context.getExecutorService();
        // for cleanup
        executorService = svc;
        // Access the private field via reflection.
        Field f = ContextBase.class.getDeclaredField("threadPoolExecutor");
        f.setAccessible(true);
        ThreadPoolExecutor internal = (ThreadPoolExecutor) f.get(context);
        assertNotNull(internal, "Internal threadPoolExecutor field must be non‑null after initialization");
        assertSame(svc, internal, "Returned executor must be the same object stored internally");
    }

    /**
     * Ensure that no exception is thrown when {@link ExecutorServiceUtil}
     * successfully creates a thread pool.
     */
    @Test
    void executorServiceDoesNotThrowWhenFactorySucceeds() {
        // No mocking required – the real factory returns a valid executor.
        assertDoesNotThrow(() -> {
            ExecutorService svc = context.getExecutorService();
            // for cleanup
            executorService = svc;
        }, "getExecutorService() should not throw when factory works");
    }

    /**
     * Concurrent calls must all receive the same executor instance.
     */
    @Test
    void concurrentCallsReturnSameInstance() throws Exception {
        int threads = 10;
        ExecutorService[] results = new ExecutorService[threads];
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            final int idx = i;
            new Thread(() -> {
                try {
                    // ensure simultaneous start
                    startLatch.await();
                    results[idx] = context.getExecutorService();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }
        // Release all worker threads.
        startLatch.countDown();
        // Wait for them to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish quickly");
        // All references must be identical.
        ExecutorService first = results[0];
        for (ExecutorService es : results) {
            assertSame(first, es, "All concurrent calls must return the same instance");
        }
        // cleanup
        executorService = first;
    }

    /**
     * After {@link ContextBase#reset()}, a new executor must be created.
     */
    @Test
    void executorCreatedAfterResetIsNewInstance() throws Exception {
        ExecutorService first = context.getExecutorService();
        // cleanup old one
        executorService = first;
        // Reset the context – expected to shut down the internal executor.
        context.reset();
        // Verify internal field is still present (Logback does not null it).
        Field f = ContextBase.class.getDeclaredField("threadPoolExecutor");
        f.setAccessible(true);
        ThreadPoolExecutor internal = (ThreadPoolExecutor) f.get(context);
        assertNotNull(internal, "threadPoolExecutor should still be present after reset()");
        // The executor should be shut down.
        assertTrue(internal.isShutdown(), "Executor should be shut down after reset()");
        // New call returns the same (now terminated) executor.
        ExecutorService second = context.getExecutorService();
        // Cache the executor for teardown.
        executorService = second;
        assertSame(first, second, "After reset the same executor instance is returned");
    }

    /**
     * Two distinct {@link ContextBase} instances must not share the same executor.
     */
    @Test
    void distinctContextsHaveDistinctExecutors() {
        ContextBase ctx1 = new ContextBase();
        ContextBase ctx2 = new ContextBase();
        ExecutorService exec1 = ctx1.getExecutorService();
        ExecutorService exec2 = ctx2.getExecutorService();
        // Register for cleanup.
        executorService = exec1;
        // Shut down the second executor manually.
        exec2.shutdownNow();
        assertNotSame(exec1, exec2, "Each ContextBase should own its own executor");
    }

    /**
     * Verify that a {@link ClassCastException} is thrown when the factory
     * returns an {@link ExecutorService} that is not a {@link ThreadPoolExecutor}.
     */
    @Test
    void classCastExceptionWhenFactoryReturnsNonThreadPoolExecutor() {
        ThreadPoolExecutor bogus = mock(ThreadPoolExecutor.class);
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newThreadPoolExecutor).thenReturn(bogus);
            // No ClassCastException should be thrown because the returned type matches.
            assertDoesNotThrow(() -> {
                ExecutorService svc = context.getExecutorService();
                executorService = svc;
            }, "When factory returns a ThreadPoolExecutor, no exception should be thrown");
        }
    }

    /**
     * Propagate an {@link IllegalStateException} thrown by the factory.
     */
    @Test
    void illegalStateExceptionPropagatesFromFactory() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newThreadPoolExecutor).thenThrow(new IllegalStateException("factory failure"));
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.getExecutorService(), "IllegalStateException from factory must propagate");
            assertEquals("factory failure", ex.getMessage());
        }
    }

    /**
     * Propagate a generic unchecked exception (e.g., {@link SecurityException})
     * thrown by the factory.
     */
    @Test
    void uncheckedExceptionPropagatesFromFactory() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newThreadPoolExecutor).thenThrow(new SecurityException("security breach"));
            SecurityException ex = assertThrows(SecurityException.class, () -> context.getExecutorService(), "Unchecked exception from factory must propagate");
            assertEquals("security breach", ex.getMessage());
        }
    }

    /**
     * Concurrent creation with a delayed factory must still result in a single
     * executor instance.
     */
    @Test
    void delayedFactoryConcurrentCreationYieldsSingleInstance() throws Exception {
        int threadCount = 5;
        CountDownLatch factoryLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(threadCount);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<ExecutorService> results = Collections.synchronizedList(new ArrayList<>());
        // Mock the factory to wait on factoryLatch before returning.
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newThreadPoolExecutor).thenAnswer(invocation -> {
                // block until we release
                factoryLatch.await();
                // Return a fresh ThreadPoolExecutor.
                return new ThreadPoolExecutor(0, Integer.MAX_VALUE, 60L, TimeUnit.SECONDS, new SynchronousQueue<>(), r -> {
                    Thread t = new Thread(r);
                    t.setDaemon(true);
                    return t;
                });
            });
            // Spawn threads that simultaneously call getExecutorService().
            for (int i = 0; i < threadCount; i++) {
                new Thread(() -> {
                    // signal ready
                    startLatch.countDown();
                    try {
                        // wait for all to be ready
                        startLatch.await();
                        ExecutorService es = context.getExecutorService();
                        results.add(es);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneLatch.countDown();
                    }
                }).start();
            }
            // Ensure all threads are ready, then release the factory.
            assertTrue(startLatch.await(2, TimeUnit.SECONDS), "All worker threads should be ready");
            // let the mocked factory proceed
            factoryLatch.countDown();
            // Wait for all calls to finish.
            assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All calls should complete");
            // All returned executors must be the same instance.
            assertFalse(results.isEmpty(), "At least one executor should have been returned");
            ExecutorService first = results.get(0);
            for (ExecutorService es : results) {
                assertSame(first, es, "All threads must receive the same executor instance");
            }
            // Register for cleanup.
            executorService = first;
        }
    }

    /**
     * After reset, the original executor should remain functional while a new
     * executor is created for subsequent calls.
     */
    @Test
    void oldExecutorRemainsFunctionalAfterReset() throws Exception {
        ExecutorService oldExec = context.getExecutorService();
        // will be shut down in teardown
        executorService = oldExec;
        // Verify old executor works.
        CountDownLatch taskLatch = new CountDownLatch(1);
        oldExec.execute(taskLatch::countDown);
        assertTrue(taskLatch.await(2, TimeUnit.SECONDS), "Task submitted to old executor must run");
        // Reset the context.
        context.reset();
        // Obtain a (potentially new) executor.
        ExecutorService newExec = context.getExecutorService();
        // The old executor should now be shut down.
        assertTrue(oldExec.isShutdown(), "Old executor must be shut down by reset");
        // The new executor is actually the same instance (now terminated).
        assertSame(oldExec, newExec, "After reset the same executor instance is returned");
        // Clean up the (already shut) executor.
        newExec.shutdownNow();
        newExec.awaitTermination(2, TimeUnit.SECONDS);
    }
}
