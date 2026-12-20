package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ThreadFactory;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_newThreadPoolExecutor_Test {

    /**
     * Small helper that exercises a {@link java.util.concurrent.ThreadFactory}
     * created by {@link ExecutorServiceUtil} and asserts the expected
     * characteristics of the produced thread.
     */
    private static class ThreadFactoryTestHelper {

        static void verifyThreadFactory(java.util.concurrent.ThreadFactory factory) {
            assertNotNull(factory, "ThreadFactory must not be null");
            // Create a dummy runnable that does nothing
            Runnable dummy = () -> {
            };
            // Produce a thread using the factory
            Thread thread = factory.newThread(dummy);
            assertNotNull(thread, "Factory must return a non‑null Thread");
            // The thread must be a daemon thread
            assertTrue(thread.isDaemon(), "Thread created by the factory must be daemon");
            // The name must start with the expected prefix and contain a numeric suffix
            String name = thread.getName();
            assertTrue(name.startsWith("logback-"), "Thread name should start with 'logback-', but was: " + name);
            // Verify that the suffix is an integer greater than zero
            String suffix = name.substring("logback-".length());
            assertDoesNotThrow(() -> {
                int num = Integer.parseInt(suffix);
                assertTrue(num > 0, "Thread number suffix must be positive");
            }, "Thread name suffix should be a positive integer");
        }
    }

    @Test
    void newThreadPoolExecutor_ShouldCreateExecutorWithExpectedConfiguration() {
        // GIVEN – the static utility method is ready to be invoked (no extra setup required)
        // WHEN
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        // THEN – verify core configuration
        assertNotNull(executor, "Executor must not be null");
        assertEquals(CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize(), "Core pool size should match CoreConstants.CORE_POOL_SIZE");
        assertEquals(CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize(), "Maximum pool size should match CoreConstants.MAX_POOL_SIZE");
        assertEquals(0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS), "Keep‑alive time should be 0 milliseconds");
        assertTrue(executor.getQueue() instanceof SynchronousQueue, "Queue should be an instance of SynchronousQueue");
        // THEN – verify thread‑factory behaviour
        // reuse same executor
        ThreadPoolExecutor executorForFactoryCheck = executor;
        ThreadFactoryTestHelper.verifyThreadFactory(executorForFactoryCheck.getThreadFactory());
        // Cleanup the executor to avoid thread leakage in the test JVM
        executor.shutdownNow();
    }

    /**
     * Ensure that the thread factory used by the executor is the exact same
     * instance as the private static field {@code THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE}.
     * Access to the private field is performed via reflection.
     */
    @Test
    void newThreadPoolExecutor_UsesExpectedThreadFactoryInstance() throws Exception {
        // GIVEN – obtain the private static field via reflection
        Field factoryField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        factoryField.setAccessible(true);
        ThreadFactory expectedFactory = (ThreadFactory) factoryField.get(null);
        // WHEN
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        // THEN – the executor's factory must be the same instance
        assertSame(expectedFactory, executor.getThreadFactory(), "Executor should use the static THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        // Cleanup
        executor.shutdownNow();
    }

    /**
     * Verify that successive threads created by the custom thread factory have
     * monotonically increasing numeric suffixes in their names.
     */
    @Test
    void threadFactory_ShouldGenerateIncreasingThreadNames() {
        // GIVEN
        ThreadFactory factory = ExecutorServiceUtil.newThreadPoolExecutor().getThreadFactory();
        // WHEN – create two threads
        Thread t1 = factory.newThread(() -> {
        });
        Thread t2 = factory.newThread(() -> {
        });
        // THEN – both threads must be daemon and have the correct prefix
        assertTrue(t1.isDaemon(), "First thread must be daemon");
        assertTrue(t2.isDaemon(), "Second thread must be daemon");
        assertTrue(t1.getName().startsWith("logback-"), "First thread name should start with 'logback-'");
        assertTrue(t2.getName().startsWith("logback-"), "Second thread name should start with 'logback-'");
        // Extract numeric suffixes and verify ordering
        int suffix1 = Integer.parseInt(t1.getName().substring("logback-".length()));
        int suffix2 = Integer.parseInt(t2.getName().substring("logback-".length()));
        assertTrue(suffix1 > 0 && suffix2 > 0, "Thread suffixes must be positive");
        assertTrue(suffix2 > suffix1, "Second thread's numeric suffix should be greater than the first's");
    }
}
