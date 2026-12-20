package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_newExecutorService_Test {

    /**
     * Holds the executor created by each test so that it can be shut down afterwards.
     */
    private ExecutorService executor;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        executor = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Guard against thread‑leakage – shut down any executor created during the test.
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
            try {
                // Wait a short time for termination to avoid flaky builds.
                executor.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Test
    @DisplayName("newExecutorService() should return a non‑null ThreadPoolExecutor")
    void newExecutorService_returnsThreadPoolExecutor() {
        // GIVEN – (nothing to arrange, the method is static and has no parameters)
        // WHEN
        executor = ExecutorServiceUtil.newExecutorService();
        // THEN
        assertNotNull(executor, "ExecutorService must not be null");
        assertTrue(executor instanceof ThreadPoolExecutor, "ExecutorService should be an instance of ThreadPoolExecutor");
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;
        // Verify a few sensible defaults without relying on private implementation details.
        assertTrue(tpe.getMaximumPoolSize() > 0, "Maximum pool size should be positive");
        assertTrue(tpe.getKeepAliveTime(TimeUnit.SECONDS) >= 0, "Keep‑alive time should be non‑negative");
        assertFalse(tpe.isShutdown(), "New executor must not be shut down");
    }

    @Test
    @DisplayName("shutdown(ExecutorService) should properly shut down the supplied executor")
    void shutdown_shouldTerminateExecutor() {
        // GIVEN
        executor = ExecutorServiceUtil.newExecutorService();
        assertFalse(executor.isShutdown(), "Executor must be active before shutdown");
        // WHEN
        ExecutorServiceUtil.shutdown(executor);
        // THEN
        assertTrue(executor.isShutdown(), "Executor should be shut down after invoking shutdown()");
    }

    @Test
    @DisplayName("Executor returned by newExecutorService() can execute a Callable")
    void executor_executesCallableSuccessfully() throws Exception {
        // GIVEN
        executor = ExecutorServiceUtil.newExecutorService();
        // WHEN
        Callable<String> task = () -> "hello‑world";
        Future<String> future = executor.submit(task);
        String result = future.get(2, TimeUnit.SECONDS);
        // THEN
        assertEquals("hello‑world", result, "Callable should return the expected value");
    }

    @Test
    @DisplayName("Submitting a task after shutdown throws RejectedExecutionException")
    void submitAfterShutdown_throwsRejectedExecutionException() {
        // GIVEN
        executor = ExecutorServiceUtil.newExecutorService();
        ExecutorServiceUtil.shutdown(executor);
        assertTrue(executor.isShutdown(), "Executor must be shut down before submitting");
        // WHEN / THEN
        assertThrows(RejectedExecutionException.class, () -> executor.submit(() -> "should‑fail"), "Submitting after shutdown should raise RejectedExecutionException");
    }

    @Test
    @DisplayName("Two calls to newExecutorService() produce distinct executor instances")
    void newExecutorService_producesDistinctInstances() {
        // WHEN
        ExecutorService exec1 = ExecutorServiceUtil.newExecutorService();
        ExecutorService exec2 = ExecutorServiceUtil.newExecutorService();
        // Register both for teardown
        // first will be shut down by @AfterEach, second manually
        executor = exec1;
        // (the second will be shut down at the end of the test)
        ExecutorService second = exec2;
        // THEN
        assertNotNull(exec1);
        assertNotNull(exec2);
        assertNotSame(exec1, exec2, "Each invocation should create a new executor instance");
        // Clean up the second executor (the first is handled by the lifecycle method)
        second.shutdownNow();
        try {
            second.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    @DisplayName("Invalid numeric configuration for maxThreads throws NumberFormatException")
    void newExecutorService_invalidMaxThreads_throwsNumberFormatException() {
        // Preserve any existing property value so we can restore it after the test.
        String original = System.getProperty("logback.executor.maxThreads");
        try {
            // GIVEN – set a non‑numeric value for the property.
            System.setProperty("logback.executor.maxThreads", "not-a-number");
            // WHEN / THEN – the factory method should fail while parsing the property.
            assertThrows(NumberFormatException.class, ExecutorServiceUtil::newExecutorService, "Non‑numeric maxThreads property must cause NumberFormatException");
        } finally {
            // Restore original property (or clear if it was not set) to avoid side‑effects.
            if (original != null) {
                System.setProperty("logback.executor.maxThreads", original);
            } else {
                System.clearProperty("logback.executor.maxThreads");
            }
        }
    }
}
