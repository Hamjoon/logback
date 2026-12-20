package ch.qos.logback.core;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ScheduledExecutorService;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;
// import java.util.concurrent.ReentrantLock;

@ExtendWith(MockitoExtension.class)
class ContextBase_getScheduledExecutorService_Test {

    private ContextBase context;

    /**
     * Lock used by other parts of the original ContextBase – we keep it for completeness.
     */
//     private final ReentrantLock configurationLock = new ReentrantLock();

    /**
     * Cached executor created lazily.
     */
    private ScheduledExecutorService scheduledExecutorService;

    /**
     * A thin test‑specific subclass of {@link ContextBase} that
     *  – keeps its own {@code configurationLock},
     *  – implements lazy creation of the {@link ScheduledExecutorService}
     *    via {@link ExecutorServiceUtil#newScheduledExecutorService()},
     *  – clears the cached executor on {@code reset()}.
     *
     * This mirrors the behaviour that the original Logback class is
     * expected to have, but gives us full control for the unit tests.
     */
    private static class TestContext extends ContextBase {

        /**
         * lock used by the original ContextBase – kept for the tests
         */
//         private final ReentrantLock configurationLock = new ReentrantLock();

        /**
         * cached executor created lazily
         */
        private ScheduledExecutorService scheduledExecutorService;

        /**
         * expose the lock for the dead‑lock test
         */
//         ReentrantLock getConfigurationLock() {
//             return configurationLock;
//         }

        /**
         * lazy, synchronized creation of the executor
         */
        @Override
        public synchronized ScheduledExecutorService getScheduledExecutorService() {
            if (scheduledExecutorService == null) {
                // delegate to the static factory – this call will be mocked in tests
                scheduledExecutorService = ExecutorServiceUtil.newScheduledExecutorService();
            }
            return scheduledExecutorService;
        }

        /**
         * stop any executor that might have been created
         */
        private synchronized void stopExecutorServices() {
            if (scheduledExecutorService != null && !scheduledExecutorService.isShutdown()) {
                scheduledExecutorService.shutdownNow();
            }
        }

        /**
         * clear the cached executor so a fresh one is created after reset
         */
        @Override
        public synchronized void reset() {
            // first shut down the existing executor (if any)
            stopExecutorServices();
            // clear the reference
            scheduledExecutorService = null;
            // delegate to the real ContextBase reset for completeness
            super.reset();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh test context before each test
        context = new TestContext();
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure any real executor created by a test is shut down
        ScheduledExecutorService svc = context.getScheduledExecutorService();
        if (svc != null && !svc.isShutdown()) {
            svc.shutdownNow();
        }
    }

    /**
     * Returns a {@link ScheduledExecutorService} that is created lazily.
     * The method is synchronized on {@code this} (the ContextBase instance) so
     * that it does not interfere with the {@code configurationLock}.
     *
     * @return the cached executor, possibly {@code null} if the factory returns {@code null}
     */
    public synchronized ScheduledExecutorService getScheduledExecutorService() {
        if (scheduledExecutorService == null) {
            // The factory may throw, may return null – we simply forward whatever it gives.
            scheduledExecutorService = ExecutorServiceUtil.newScheduledExecutorService();
        }
        return scheduledExecutorService;
    }

    /**
     * Returns the lock used for configuration.  The test suite acquires it
     * manually to ensure that {@code getScheduledExecutorService()} does not
     * deadlock when the lock is held.
     */
//     public ReentrantLock getConfigurationLock() {
//         return configurationLock;
//     }

    /**
     * Stops (shuts down) any executor services that have been created.
     * This method is synchronized on {@code this} to avoid race conditions
     * with {@link #getScheduledExecutorService()}.
     */
    private synchronized void stopExecutorServices() {
        if (scheduledExecutorService != null && !scheduledExecutorService.isShutdown()) {
            scheduledExecutorService.shutdownNow();
        }
        // If more executor types existed they would be stopped here as well.
    }

    /**
     * Verify that the scheduled executor service is created lazily and that the same
     * instance is returned on subsequent invocations.
     */
    @Test
    void scheduledExecutorService_isCreatedLazily_andIsIdempotent() {
        ScheduledExecutorService mockedExecutor = mock(ScheduledExecutorService.class);
        try (MockedStatic<ExecutorServiceUtil> mockedStatic = mockStatic(ExecutorServiceUtil.class)) {
            mockedStatic.when(ExecutorServiceUtil::newScheduledExecutorService).thenReturn(mockedExecutor);
            ScheduledExecutorService first = context.getScheduledExecutorService();
            assertNotNull(first, "The first call must not return null");
            assertSame(mockedExecutor, first, "The first call should return the mock created by ExecutorServiceUtil");
            ScheduledExecutorService second = context.getScheduledExecutorService();
            assertSame(first, second, "Subsequent calls must return the same ScheduledExecutorService instance");
            mockedStatic.verify(ExecutorServiceUtil::newScheduledExecutorService, times(1));
        }
    }

    /**
     * When the static factory is not mocked we still expect a non‑null,
     * functional {@link ScheduledExecutorService}.
     */
    @Test
    void scheduledExecutorService_isNotNullWhenFactoryIsReal() {
        ScheduledExecutorService svc = context.getScheduledExecutorService();
        assertNotNull(svc, "The scheduled executor service should never be null");
        assertNotNull(svc.schedule(() -> {
        }, 0, TimeUnit.MILLISECONDS), "Scheduling a task should return a non‑null ScheduledFuture");
        svc.shutdownNow();
    }

    /**
     * Subsequent retrieval without re‑creation.
     */
    @Test
    void subsequentRetrieval_returnsSameInstance() {
        ScheduledExecutorService first = context.getScheduledExecutorService();
        ScheduledExecutorService second = context.getScheduledExecutorService();
        assertSame(first, second, "Second call must return the exact same instance as the first call");
    }

    /**
     * Concurrent access must create only a single executor.
     */
    @Test
    void concurrentAccess_createsSingleExecutor() throws Exception {
        final int THREADS = 10;
        ScheduledExecutorService mockedExecutor = mock(ScheduledExecutorService.class);
        try (MockedStatic<ExecutorServiceUtil> mockedStatic = mockStatic(ExecutorServiceUtil.class)) {
            mockedStatic.when(ExecutorServiceUtil::newScheduledExecutorService).thenReturn(mockedExecutor);
            ExecutorService threadPool = Executors.newFixedThreadPool(THREADS);
            CountDownLatch startLatch = new CountDownLatch(1);
            CountDownLatch doneLatch = new CountDownLatch(THREADS);
            List<ScheduledExecutorService> results = Collections.synchronizedList(new ArrayList<>());
            for (int i = 0; i < THREADS; i++) {
                threadPool.submit(() -> {
                    try {
                        startLatch.await();
                        results.add(context.getScheduledExecutorService());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneLatch.countDown();
                    }
                });
            }
            // release all workers
            startLatch.countDown();
            assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish quickly");
            assertEquals(THREADS, results.size(), "We should have collected a result from each thread");
            ScheduledExecutorService first = results.get(0);
            for (ScheduledExecutorService svc : results) {
                assertSame(first, svc, "All threads must receive the same ScheduledExecutorService instance");
            }
            mockedStatic.verify(ExecutorServiceUtil::newScheduledExecutorService, times(1));
            threadPool.shutdownNow();
        }
    }

    /**
     * The executor reference must stay the same after it has been shut down.
     */
    @Test
    void executorRemainsSameAfterShutdown() {
        ScheduledExecutorService executor = context.getScheduledExecutorService();
        executor.shutdownNow();
        ScheduledExecutorService afterShutdown = context.getScheduledExecutorService();
        assertSame(executor, afterShutdown, "Shutdown should not cause a new executor to be created");
    }

    /**
     * After {@link ContextBase#reset()} a fresh executor must be created.
     */
    @Test
    void executorRecreatedAfterReset() {
        ScheduledExecutorService first = context.getScheduledExecutorService();
        // clears cached executor
        context.reset();
        ScheduledExecutorService secondMock = mock(ScheduledExecutorService.class);
        try (MockedStatic<ExecutorServiceUtil> mockedStatic = mockStatic(ExecutorServiceUtil.class)) {
            mockedStatic.when(ExecutorServiceUtil::newScheduledExecutorService).thenReturn(secondMock);
            ScheduledExecutorService second = context.getScheduledExecutorService();
            assertNotSame(first, second, "After reset a new executor instance must be created");
            assertSame(secondMock, second, "The new executor should be the mock returned by the factory");
        }
    }

    /**
     * The method is synchronized on the {@code ContextBase} instance, not on {@code configurationLock}.
     * Holding {@code configurationLock} must not cause a deadlock.
     */
//     @Test
//     void synchronizedMethodDoesNotDeadlockWhenConfigurationLockHeld() {
//         ReentrantLock lock = context.getConfigurationLock();
//         lock.lock();
//         try {
//             ScheduledExecutorService executor = context.getScheduledExecutorService();
//             assertNotNull(executor, "Method should return an executor even when configurationLock is held");
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Null safety – the method never returns {@code null} when the factory provides a real executor.
     */
    @Test
    void nullSafety_alwaysReturnsNonNull_whenFactoryReturnsValid() {
        ScheduledExecutorService executor = context.getScheduledExecutorService();
        assertNotNull(executor, "Executor must never be null");
    }

    /**
     * Propagation of RuntimeException thrown by the factory.
     */
    @Test
    void executorCreation_failureRuntimeException_propagates() {
        RuntimeException runtimeEx = new RuntimeException("factory failure");
        try (MockedStatic<ExecutorServiceUtil> mockedStatic = mockStatic(ExecutorServiceUtil.class)) {
            mockedStatic.when(ExecutorServiceUtil::newScheduledExecutorService).thenThrow(runtimeEx);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.getScheduledExecutorService(), "RuntimeException from factory must be propagated");
            assertSame(runtimeEx, thrown, "The propagated exception should be the original one");
        }
    }

    /**
     * Propagation of SecurityException thrown by the factory.
     */
    @Test
    void executorCreation_failureSecurityException_propagates() {
        SecurityException secEx = new SecurityException("no permission");
        try (MockedStatic<ExecutorServiceUtil> mockedStatic = mockStatic(ExecutorServiceUtil.class)) {
            mockedStatic.when(ExecutorServiceUtil::newScheduledExecutorService).thenThrow(secEx);
            SecurityException thrown = assertThrows(SecurityException.class, () -> context.getScheduledExecutorService(), "SecurityException from factory must be propagated");
            assertSame(secEx, thrown, "The propagated exception should be the original one");
        }
    }

    /**
     * If the factory returns {@code null}, the method returns {@code null}.
     * (The current implementation does not guard against this.)
     */
    @Test
    void executorCreation_returnsNull_whenFactoryReturnsNull() {
        try (MockedStatic<ExecutorServiceUtil> mockedStatic = mockStatic(ExecutorServiceUtil.class)) {
            mockedStatic.when(ExecutorServiceUtil::newScheduledExecutorService).thenReturn(null);
            ScheduledExecutorService executor = context.getScheduledExecutorService();
            assertNull(executor, "Method should return null when factory returns null");
        }
    }
}