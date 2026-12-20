package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class ContextBase_getScheduledExecutorService_Test {

    private ContextBase context;

    @Nested
    @DisplayName("Exception propagation when ExecutorServiceUtil fails")
    class ExecutorCreationFailureTests {

        /**
         * Helper that replaces {@link ExecutorServiceUtil#newScheduledExecutorService()}
         * with a stub that throws the supplied exception.
         */
        private void withMockedFactoryThrowing(RuntimeException toThrow, Executable testBody) {
            try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
                mocked.when(ExecutorServiceUtil::newScheduledExecutorService).thenThrow(toThrow);
                testBody.execute();
            } catch (Throwable t) {
                // Rethrow as unchecked to satisfy the test framework.
                throw new RuntimeException(t);
            }
        }

        @Test
        @DisplayName("IllegalStateException from factory is propagated")
        void illegalStateExceptionPropagated() {
            RuntimeException cause = new IllegalStateException("Factory failure");
            withMockedFactoryThrowing(cause, () -> {
                assertThrows(IllegalStateException.class, () -> context.getScheduledExecutorService(), "IllegalStateException should propagate to the caller");
            });
        }

        @Test
        @DisplayName("SecurityException from factory is propagated")
        void securityExceptionPropagated() {
            RuntimeException cause = new SecurityException("No permission to create threads");
            withMockedFactoryThrowing(cause, () -> {
                assertThrows(SecurityException.class, () -> context.getScheduledExecutorService(), "SecurityException should propagate to the caller");
            });
        }

        @Test
        @DisplayName("RejectedExecutionException from factory is propagated")
        void rejectedExecutionExceptionPropagated() {
            RuntimeException cause = new RejectedExecutionException("Thread pool saturated");
            withMockedFactoryThrowing(cause, () -> {
                assertThrows(RejectedExecutionException.class, () -> context.getScheduledExecutorService(), "RejectedExecutionException should propagate to the caller");
            });
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Shut down the executor to avoid thread leakage between tests.
        if (context != null) {
            ScheduledExecutorService ses = context.getScheduledExecutorService();
            if (ses != null && !ses.isShutdown()) {
                ses.shutdownNow();
            }
        }
    }

    @Test
    @DisplayName("getScheduledExecutorService should lazily create and return the same instance")
    void scheduledExecutorServiceIsLazilyCreatedAndSingleton() {
        // First call – should create the executor
        ScheduledExecutorService exec1 = context.getScheduledExecutorService();
        assertNotNull(exec1, "First call should return a non‑null executor");
        // Second call – should return the same instance
        ScheduledExecutorService exec2 = context.getScheduledExecutorService();
        assertSame(exec1, exec2, "Subsequent calls must return the same executor instance");
    }

    @Test
    @DisplayName("Threads created by the scheduled executor must be daemon threads")
    void scheduledExecutorThreadsAreDaemon() throws InterruptedException {
        ScheduledExecutorService exec = context.getScheduledExecutorService();
        final List<Thread> threadCapture = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        exec.submit(() -> {
            threadCapture.add(Thread.currentThread());
            latch.countDown();
        });
        // Wait a reasonable time for the task to run
        boolean completed = latch.await(5, TimeUnit.SECONDS);
        assertTrue(completed, "The scheduled task should complete within the timeout");
        assertFalse(threadCapture.isEmpty(), "Thread capture list should contain the executing thread");
        Thread worker = threadCapture.get(0);
        assertTrue(worker.isDaemon(), "Scheduled executor thread should be a daemon thread");
    }

    @Test
    @DisplayName("Concurrent calls create only one executor (thread‑safety)")
    void concurrentCallsCreateOnlyOneExecutor() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService threadPool = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Future<ScheduledExecutorService>> futures = new ArrayList<>();
        // Each task calls the getter and returns the obtained reference.
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(threadPool.submit(() -> context.getScheduledExecutorService()));
        }
        // Collect all returned references.
        Set<ScheduledExecutorService> distinctExecutors = ConcurrentHashMap.newKeySet();
        for (Future<ScheduledExecutorService> f : futures) {
            distinctExecutors.add(f.get(5, TimeUnit.SECONDS));
        }
        threadPool.shutdownNow();
        // There must be exactly one distinct executor instance.
        assertEquals(1, distinctExecutors.size(), "All concurrent invocations must return the identical ScheduledExecutorService instance");
    }

    @Test
    @DisplayName("Newly created executor is active (not shut down or terminated)")
    void newlyCreatedExecutorIsActive() {
        ScheduledExecutorService exec = context.getScheduledExecutorService();
        assertFalse(exec.isShutdown(), "Executor should not be shut down immediately after creation");
        assertFalse(exec.isTerminated(), "Executor should not be terminated immediately after creation");
    }

    @Test
    @DisplayName("Returned executor is a concrete ScheduledThreadPoolExecutor")
    void executorIsConcreteImplementation() {
        ScheduledExecutorService exec = context.getScheduledExecutorService();
        // The concrete type used by ExecutorServiceUtil is ScheduledThreadPoolExecutor.
        assertTrue(exec instanceof ScheduledThreadPoolExecutor, "Executor should be an instance of ScheduledThreadPoolExecutor");
    }

    @Test
    @DisplayName("After reset(), a new executor instance is created")
    void resetCreatesNewExecutor() {
        ScheduledExecutorService first = context.getScheduledExecutorService();
        // Expected to clear the cached executor.
        context.reset();
        ScheduledExecutorService second = context.getScheduledExecutorService();
        assertNotSame(first, second, "Executor after reset() must be a different instance");
    }

    @Test
    @DisplayName("stop() shuts down the executor and subsequent call creates a fresh one")
    void stopShutsDownExecutorAndRecreates() {
        ScheduledExecutorService first = context.getScheduledExecutorService();
        assertFalse(first.isShutdown(), "Pre‑condition: executor must be active before stop()");
        // Lifecycle stop should shut down executor services.
        context.stop();
        assertTrue(first.isShutdown(), "Executor must be shut down after stop()");
        // A new call should lazily create a fresh executor.
        ScheduledExecutorService second = context.getScheduledExecutorService();
        assertNotSame(first, second, "A new executor instance must be created after stop()");
        assertFalse(second.isShutdown(), "Newly created executor must be active");
    }

    @Test
    @DisplayName("Concurrent reads after initialization return the same executor without extra creation")
    void concurrentReadsAfterInitReturnSameInstance() throws Exception {
        // Ensure the executor is created before spawning worker threads.
        ScheduledExecutorService initExec = context.getScheduledExecutorService();
        final int THREAD_COUNT = 30;
        ExecutorService threadPool = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Future<ScheduledExecutorService>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(threadPool.submit(() -> context.getScheduledExecutorService()));
        }
        Set<ScheduledExecutorService> distinct = ConcurrentHashMap.newKeySet();
        for (Future<ScheduledExecutorService> f : futures) {
            distinct.add(f.get(5, TimeUnit.SECONDS));
        }
        threadPool.shutdownNow();
        // The only distinct instance must be the one created during the pre‑condition.
        assertEquals(1, distinct.size(), "All concurrent reads after initialization must return the same executor instance");
        assertSame(initExec, distinct.iterator().next(), "The instance returned after concurrent reads must be the originally created executor");
    }

    @Test
    @DisplayName("Only one executor is created even when mocked factory is called concurrently")
    void concurrentCallsWithMockedFactoryCreateOnlyOneInstance() throws Exception {
        // Counter to verify how many times the factory method is actually invoked.
        AtomicInteger factoryInvocationCount = new AtomicInteger(0);
        ScheduledExecutorService mockExecutor = Executors.newSingleThreadScheduledExecutor();
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newScheduledExecutorService).thenAnswer(invocation -> {
                factoryInvocationCount.incrementAndGet();
                return mockExecutor;
            });
            final int THREAD_COUNT = 15;
            ExecutorService threadPool = Executors.newFixedThreadPool(THREAD_COUNT);
            List<Future<ScheduledExecutorService>> futures = new ArrayList<>();
            for (int i = 0; i < THREAD_COUNT; i++) {
                futures.add(threadPool.submit(() -> context.getScheduledExecutorService()));
            }
            Set<ScheduledExecutorService> distinct = ConcurrentHashMap.newKeySet();
            for (Future<ScheduledExecutorService> f : futures) {
                distinct.add(f.get(5, TimeUnit.SECONDS));
            }
            threadPool.shutdownNow();
            // The factory must have been called exactly once.
            assertEquals(1, factoryInvocationCount.get(), "Factory method should be invoked only once despite concurrent calls");
            assertEquals(1, distinct.size(), "All threads must receive the same executor instance");
            assertSame(mockExecutor, distinct.iterator().next(), "The instance returned must be the one supplied by the mocked factory");
        }
    }
}
