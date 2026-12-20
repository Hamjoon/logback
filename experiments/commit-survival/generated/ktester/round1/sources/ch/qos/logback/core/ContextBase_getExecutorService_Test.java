package ch.qos.logback.core;

import ch.qos.logback.core.util.ExecutorServiceUtil;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import org.mockito.MockedStatic;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.atomic.AtomicInteger;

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

    /**
     * Helper that shuts down the lazily created executor, if any.
     */
    private synchronized void stopExecutorServices() {
        if (executorService != null) {
            // Initiate an orderly shutdown; tasks already submitted will be executed.
            executorService.shutdownNow();
            executorService = null;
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
                    readyLatch.countDown();
                    try {
                        startLatch.await();
                        results.add(context.getExecutorService());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneLatch.countDown();
                    }
                }).start();
            }
            readyLatch.await();
            startLatch.countDown();
            doneLatch.await();
            ExecutorService first = results.get(0);
            for (ExecutorService es : results) {
                assertSame(first, es, "All concurrent calls must return the same executor instance.");
            }
            assertEquals(1, factoryInvocationCount.get(), "ExecutorServiceUtil.newThreadPoolExecutor() should be invoked exactly once.");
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
        executorService = exec1;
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

    /**
     * Returns the executor service associated with this context.  The executor
     * is created on first use via {@link ExecutorServiceUtil#newThreadPoolExecutor()}.
     *
     * @return the (lazily created) {@link ExecutorService}
     */
//     @Override
//     public synchronized ExecutorService getExecutorService() {
//         if (executorService == null) {
//             // The factory method returns a ThreadPoolExecutor, but we keep the
//             // reference as the broader ExecutorService type to avoid unsafe casts.
//             executorService = ExecutorServiceUtil.newThreadPoolExecutor();
//         }
//         return executorService;
//     }

    /**
     * Stops the context and shuts down the executor service if it has been created.
     * This method is called by the shutdown hook and by user code that explicitly
     * stops the logging context.
     */
//     @Override
//     public synchronized void stop() {
//         stopExecutorServices();
//         // other shutdown logic (not shown) would go here
//     }

//     @Override
//     public String getName() {
//         return null;
//     }

//     @Override
//     public void setName(String name) {
//         // no‑op for this simplified example
//     }

//     @Override
//     public Object getObject(String key) {
//         return null;
//     }

//     @Override
//     public void putObject(String key, Object value) {
//         // no‑op for this simplified example
//     }

//     @Override
//     public void removeObject(String key) {
//         // no‑op for this simplified example
//     }

//     @Override
//     public void reset() {
//         // no‑op for this simplified example
//     }

//     @Override
//     public void start() {
//         // no‑op for this simplified example
//     }

//     @Override
//     public void addListener(ContextListener listener) {
//         // no‑op for this simplified example
//     }

//     @Override
//     public void removeListener(ContextListener listener) {
//         // no‑op for this simplified example
//     }

//     @Override
//     public void setPackagingDataEnabled(boolean packagingDataEnabled) {
//         // no‑op for this simplified example
//     }

//     @Override
//     public boolean isPackagingDataEnabled() {
//         return false;
//     }

//     @Override
//     public void setMaximumCallerDataDepth(int maxDepth) {
//         // no‑op for this simplified example
//     }

//     @Override
//     public int getMaximumCallerDataDepth() {
//         return 0;
//     }

//     @Override
//     public void setFrameworkPackages(String... packages) {
//         // no‑op for this simplified example
//     }

//     @Override
//     public String[] getFrameworkPackages() {
//         return new String[0];
//     }

//     @Override
//     public void fireConfigurationEvent(ConfigurationEvent event) {
//         // no‑op for this simplified example
//     }
}