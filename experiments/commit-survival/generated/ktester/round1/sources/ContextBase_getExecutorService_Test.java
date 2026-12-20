package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_getExecutorService_Test {

    private ContextBase context;

    private ExecutorService executorService;

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        context = new ContextBase();
        executorService = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Gracefully shut down the executor created during the test, if any
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }

    @Test
    void executorServiceIsCreatedAndDaemonized() throws InterruptedException {
        // given
        executorService = context.getExecutorService();
        // when – submit a task that records the executing thread
        final ArrayList<Thread> executingThreads = new ArrayList<>();
        executorService.execute(() -> {
            synchronized (executingThreads) {
                executingThreads.add(Thread.currentThread());
                executingThreads.notifyAll();
            }
        });
        // then – wait for the task to run and verify the thread is a daemon
        synchronized (executingThreads) {
            while (executingThreads.isEmpty()) {
                executingThreads.wait();
            }
        }
        assertTrue(executingThreads.get(0).isDaemon(), "The thread used by ContextBase's executor should be a daemon thread.");
    }

    @Test
    void executorServiceReturnedIsSameInstanceOnRepeatedCalls() {
        // given
        ExecutorService first = context.getExecutorService();
        // when
        ExecutorService second = context.getExecutorService();
        // then
        assertSame(first, second, "Subsequent calls to getExecutorService() must return the same instance.");
        // keep reference for teardown
        executorService = first;
    }

    @Test
    void executorServiceIsThreadPoolExecutor() {
        // given
        executorService = context.getExecutorService();
        // then
        assertTrue(executorService instanceof ThreadPoolExecutor, "ContextBase should create a ThreadPoolExecutor via ExecutorServiceUtil.");
    }

    /**
     * Simulates concurrent calls to {@code getExecutorService()} from several threads.
     * Verifies that:
     * <ul>
     *   <li>All threads receive the identical executor instance.</li>
     *   <li>The static factory method is invoked exactly once.</li>
     * </ul>
     */
    @Test
    void concurrentCallsReturnSameExecutorAndFactoryInvokedOnce() throws Exception {
        // Counter to capture how many times the static factory is called
        AtomicInteger factoryInvocationCount = new AtomicInteger(0);
        ThreadPoolExecutor fakeExecutor = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
        // Mock the static method
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newThreadPoolExecutor).thenAnswer(invocation -> {
                factoryInvocationCount.incrementAndGet();
                return fakeExecutor;
            });
            int threadCount = 10;
            CountDownLatch readyLatch = new CountDownLatch(threadCount);
            CountDownLatch startLatch = new CountDownLatch(1);
            CountDownLatch doneLatch = new CountDownLatch(threadCount);
            List<ExecutorService> results = Collections.synchronizedList(new ArrayList<>());
            for (int i = 0; i < threadCount; i++) {
                new Thread(() -> {
                    // signal readiness
                    readyLatch.countDown();
                    try {
                        // wait for the go‑signal
                        startLatch.await();
                        results.add(context.getExecutorService());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        // signal completion
                        doneLatch.countDown();
                    }
                }).start();
            }
            // Ensure all threads are ready, then fire them simultaneously
            readyLatch.await();
            startLatch.countDown();
            // wait for all threads to finish
            doneLatch.await();
            // All returned references must be the same object
            ExecutorService first = results.get(0);
            for (ExecutorService es : results) {
                assertSame(first, es, "All concurrent calls must return the same executor instance.");
            }
            // Verify the factory was called only once
            assertEquals(1, factoryInvocationCount.get(), "ExecutorServiceUtil.newThreadPoolExecutor() should be invoked exactly once.");
            // Keep reference for teardown
            executorService = first;
        }
    }

    /**
     * Ensures that two distinct {@link ContextBase} objects do not share the same
     * executor instance. Each instance should lazily create its own {@link ThreadPoolExecutor}.
     */
    @Test
    void distinctContextBaseInstancesHaveDistinctExecutors() {
        ContextBase ctx1 = new ContextBase();
        ContextBase ctx2 = new ContextBase();
        ExecutorService exec1 = ctx1.getExecutorService();
        ExecutorService exec2 = ctx2.getExecutorService();
        assertNotSame(exec1, exec2, "Different ContextBase instances must not share the same executor.");
        // keep references for teardown
        // ctx1's executor will be shut down by @AfterEach
        executorService = exec1;
        // shut down the second executor manually
        exec2.shutdownNow();
    }

    /**
     * When {@link ExecutorServiceUtil#newThreadPoolExecutor()} throws a runtime
     * exception, {@code getExecutorService()} must let it propagate.
     */
    @Test
    void exceptionFromFactoryIsPropagated() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newThreadPoolExecutor).thenThrow(new IllegalStateException("Factory failure"));
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.getExecutorService(), "The IllegalStateException from the factory should propagate.");
            assertEquals("Factory failure", thrown.getMessage());
        }
    }

    /**
     * If the factory returns an {@link ExecutorService} that is not a
     * {@link ThreadPoolExecutor}, the cast inside {@code getExecutorService()}
     * will fail with a {@link ClassCastException}.
     */
    @Test
    void classCastExceptionWhenFactoryReturnsIncompatibleType() {
        // Create a dummy ExecutorService that is NOT a ThreadPoolExecutor
        ExecutorService dummy = mock(ExecutorService.class);
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newThreadPoolExecutor).thenReturn(dummy);
            assertThrows(ClassCastException.class, () -> context.getExecutorService(), "A ClassCastException should be thrown when the factory returns a non‑ThreadPoolExecutor.");
        }
    }
}
