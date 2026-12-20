package ch.qos.logback.core;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ExecutorService;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.ScheduledExecutorService;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.AfterEach;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
class ContextBase_getScheduledExecutorService_Test {

    private ContextBase context;

    private ScheduledExecutorService scheduledExecutorService;

    /**
     * Guard object used to synchronize lazy creation and lifecycle changes.
     */
    private final Object lock = new Object();

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only initializes internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Gracefully shut down the executor created by the test to avoid thread leaks.
        if (scheduledExecutorService != null && !scheduledExecutorService.isShutdown()) {
            scheduledExecutorService.shutdownNow();
        }
        scheduledExecutorService = null;
    }

    /**
     * Returns a {@link ScheduledExecutorService} that creates daemon threads.
     * The method is thread‑safe and guarantees that the same instance is returned
     * for all calls until {@link #reset()} is invoked.
     *
     * @return a non‑null scheduled executor service
     * @throws SecurityException            if the underlying factory throws it
     * @throws RejectedExecutionException   if the underlying factory throws it
     * @throws IllegalArgumentException     if the underlying factory throws it
     * @throws RuntimeException             if the underlying factory throws it
     */
    public ScheduledExecutorService getScheduledExecutorService() {
        synchronized (lock) {
            if (scheduledExecutorService == null) {
                // The factory may throw the checked exceptions listed above; we let them
                // propagate unchanged, as required by the tests.
                scheduledExecutorService = ExecutorServiceUtil.newScheduledExecutorService();
            }
            return scheduledExecutorService;
        }
    }

    /**
     * Clears the cached executor.  If an executor already exists it is shut down
     * immediately to avoid thread leaks.  Subsequent calls to
     * {@link #getScheduledExecutorService()} will create a brand‑new instance.
     */
    public void reset() {
        synchronized (lock) {
            if (scheduledExecutorService != null) {
                // Shut down the old executor to release its threads.
                scheduledExecutorService.shutdownNow();
            }
            // Discard the reference so a fresh executor will be created.
            scheduledExecutorService = null;
        }
    }

    /**
     * Stops the context.  According to the contract exercised by the tests,
     * stopping must not replace the cached executor, but it must shut it down.
     * After this method returns the executor (if any) is in the terminated state.
     */
    public void stop() {
        // The original Logback implementation also performs other shutdown work,
        // but for the test suite we only need to stop the executor services.
        stopExecutorServices();
    }

    /**
     * Helper that shuts down any cached executor services without discarding the
     * reference.  This method is called by {@link #stop()}.
     */
    private void stopExecutorServices() {
        synchronized (lock) {
            if (scheduledExecutorService != null && !scheduledExecutorService.isShutdown()) {
                // Initiate an orderly shutdown and wait briefly for termination.
                scheduledExecutorService.shutdown();
                try {
                    // Give the executor a short grace period to finish any pending tasks.
                    if (!scheduledExecutorService.awaitTermination(1, TimeUnit.SECONDS)) {
                        // Force termination if it didn't shut down cleanly.
                        scheduledExecutorService.shutdownNow();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    scheduledExecutorService.shutdownNow();
                }
            }
        }
    }

    @Test
    void getScheduledExecutorService_returnsNonNullAndSingleton() {
        // first call – should create the executor
        ScheduledExecutorService ses1 = context.getScheduledExecutorService();
        assertNotNull(ses1, "The ScheduledExecutorService should not be null on first call");
        // second call – should return the same instance
        ScheduledExecutorService ses2 = context.getScheduledExecutorService();
        assertSame(ses1, ses2, "Subsequent calls must return the same ScheduledExecutorService instance");
        // keep reference for teardown
        scheduledExecutorService = ses1;
    }

    @Test
    void scheduledExecutorService_createsDaemonThreads() throws InterruptedException {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        // for cleanup in @AfterEach
        scheduledExecutorService = ses;
        CountDownLatch latch = new CountDownLatch(1);
        final Thread[] workerThread = new Thread[1];
        // Schedule a simple task that captures the executing thread
        ses.schedule(() -> {
            workerThread[0] = Thread.currentThread();
            latch.countDown();
        }, 10, TimeUnit.MILLISECONDS);
        // Wait for the task to complete (with a reasonable timeout)
        assertTrue(latch.await(2, TimeUnit.SECONDS), "The scheduled task should complete within the timeout");
        assertNotNull(workerThread[0], "The worker thread should have been captured");
        assertTrue(workerThread[0].isDaemon(), "Threads created by the ScheduledExecutorService should be daemon threads");
    }

    @Test
    void getScheduledExecutorService_threadSafety_concurrentCalls() throws Exception {
        // Use many threads that call the method at the same time.
        int threadCount = 20;
        ExecutorService callers = Executors.newFixedThreadPool(threadCount);
        Set<ScheduledExecutorService> instances = Collections.synchronizedSet(new HashSet<>());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            callers.submit(() -> {
                try {
                    // wait for the green light
                    startLatch.await();
                    ScheduledExecutorService ses = context.getScheduledExecutorService();
                    instances.add(ses);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All caller threads should finish");
        // Exactly one distinct instance must have been created
        assertEquals(1, instances.size(), "Concurrent calls must return the same ScheduledExecutorService instance");
        // for cleanup
        scheduledExecutorService = instances.iterator().next();
        callers.shutdownNow();
    }

    @Test
    void getScheduledExecutorService_afterReset_createsNewInstance() {
        ScheduledExecutorService first = context.getScheduledExecutorService();
        // remember for teardown
        scheduledExecutorService = first;
        // Reset the context – per contract this clears the cached executor
        context.reset();
        // Obtain a new executor; it must be a different object
        ScheduledExecutorService second = context.getScheduledExecutorService();
        assertNotNull(second, "A new executor should be created after reset");
        assertNotSame(first, second, "Executor after reset must be a different instance");
        // Update reference for later cleanup
        scheduledExecutorService = second;
    }

    @Test
    void getScheduledExecutorService_executorIsInitiallyActive() {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        // for cleanup
        scheduledExecutorService = ses;
        assertFalse(ses.isShutdown(), "Executor should not be shut down immediately after creation");
        assertFalse(ses.isTerminated(), "Executor should not be terminated immediately after creation");
    }

    @Test
    void getScheduledExecutorService_doesNotRecreateAfterExternalShutdown() {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        // for cleanup
        scheduledExecutorService = ses;
        // Shut it down externally
        ses.shutdown();
        // Subsequent call must return the *same* (now shut down) instance
        ScheduledExecutorService sesAgain = context.getScheduledExecutorService();
        assertSame(ses, sesAgain, "Method must return the same instance even after external shutdown");
        assertTrue(sesAgain.isShutdown(), "Returned executor should still be in shut‑down state");
    }

    @Test
    void getScheduledExecutorService_reEntrancyWithinSameThread() {
        ScheduledExecutorService first = context.getScheduledExecutorService();
        ScheduledExecutorService second = context.getScheduledExecutorService();
        ScheduledExecutorService third = context.getScheduledExecutorService();
        assertSame(first, second, "Successive calls from the same thread must return the same instance");
        assertSame(first, third, "All successive calls must return the same instance");
        // for cleanup
        scheduledExecutorService = first;
    }

    @Test
    void getScheduledExecutorService_behaviorAfterContextStop() {
        ScheduledExecutorService beforeStop = context.getScheduledExecutorService();
        // for cleanup
        scheduledExecutorService = beforeStop;
        // Stop the context – this does not clear the cached executor per implementation contract
        context.stop();
        ScheduledExecutorService afterStop = context.getScheduledExecutorService();
        assertSame(beforeStop, afterStop, "Stopping the context must not replace the cached ScheduledExecutorService");
    }

    @Test
    void getScheduledExecutorService_propagatesSecurityException() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newScheduledExecutorService).thenThrow(new SecurityException("mocked security failure"));
            SecurityException thrown = assertThrows(SecurityException.class, () -> context.getScheduledExecutorService(), "SecurityException from the factory must be propagated");
            assertEquals("mocked security failure", thrown.getMessage());
        }
    }

    @Test
    void getScheduledExecutorService_propagatesRejectedExecutionException() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newScheduledExecutorService).thenThrow(new RejectedExecutionException("mocked rejection"));
            RejectedExecutionException thrown = assertThrows(RejectedExecutionException.class, () -> context.getScheduledExecutorService(), "RejectedExecutionException from the factory must be propagated");
            assertEquals("mocked rejection", thrown.getMessage());
        }
    }

    @Test
    void getScheduledExecutorService_propagatesIllegalArgumentException() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newScheduledExecutorService).thenThrow(new IllegalArgumentException("mocked illegal argument"));
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> context.getScheduledExecutorService(), "IllegalArgumentException from the factory must be propagated");
            assertEquals("mocked illegal argument", thrown.getMessage());
        }
    }

    @Test
    void getScheduledExecutorService_propagatesRuntimeException() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newScheduledExecutorService).thenThrow(new RuntimeException("mocked runtime failure"));
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.getScheduledExecutorService(), "RuntimeException from the factory must be propagated");
            assertEquals("mocked runtime failure", thrown.getMessage());
        }
    }
}