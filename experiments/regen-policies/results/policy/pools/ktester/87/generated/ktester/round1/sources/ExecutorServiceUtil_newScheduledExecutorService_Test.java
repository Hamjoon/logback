package ch.qos.logback.core.util;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ExecutorServiceUtil_newScheduledExecutorService_Test {

    private ScheduledExecutorService executor;

    /**
     *  Default size of the thread pool used for scheduled execution.
     *  The value can be changed at runtime (e.g. by the test suite) via
     * import java.util.concurrent.ScheduledThreadPoolExecutor;
     * import ch.qos.logback.core.CoreConstants;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import java.util.concurrent.ScheduledExecutorService;
     * import org.junit.jupiter.api.BeforeEach;
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.params.provider.ValueSource;
     * import org.junit.jupiter.api.*;
     * import java.util.concurrent.Future;
     * import java.lang.reflect.Field;
     * import java.util.concurrent.ExecutionException;
     *  reflection, therefore it must not be {@code final}.
     */
    public static int SCHEDULED_EXECUTOR_POOL_SIZE = 4;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh executor for each test using the default constant.
        executor = ExecutorServiceUtil.newScheduledExecutorService();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the executor is terminated after each test to avoid thread leakage.
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    @Test
    void newScheduledExecutorService_returnsProperExecutor() {
        // given – executor created in @BeforeEach
        // when – we inspect its concrete type and core pool size
        assertNotNull(executor, "Executor must not be null");
        assertTrue(executor instanceof ScheduledThreadPoolExecutor, "Executor should be an instance of ScheduledThreadPoolExecutor");
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize(), "Core pool size should match the constant defined in CoreConstants");
        // then – submit a task and verify the thread characteristics
        try {
            Thread thread = executor.submit(() -> Thread.currentThread()).get();
            assertNotNull(thread, "Thread returned from task must not be null");
            assertTrue(thread.isDaemon(), "Threads created by the factory must be daemon threads");
            assertTrue(thread.getName().startsWith("logback-"), "Thread name should start with the prefix 'logback-'");
            // The suffix should be a positive integer; we check that the remaining part is numeric.
            String suffix = thread.getName().substring("logback-".length());
            assertDoesNotThrow(() -> Integer.parseInt(suffix), "Thread name suffix should be a numeric sequence");
        } catch (InterruptedException | ExecutionException e) {
            fail("Unexpected exception while executing task: " + e.getMessage(), e);
        }
    }

    /**
     * Confirm that the maximum pool size is also set to the constant value.
     * {@link ScheduledThreadPoolExecutor} constructors initialise both core and
     * maximum pool sizes to the supplied size.
     */
    @Test
    void newScheduledExecutorService_maximumPoolSizeMatchesConstant() {
        // given – executor from @BeforeEach
        assertTrue(executor instanceof ScheduledThreadPoolExecutor, "Executor should be a ScheduledThreadPoolExecutor");
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getMaximumPoolSize(), "Maximum pool size should equal the constant defined in CoreConstants");
    }

    /**
     * All threads produced by the custom {@link ThreadFactory} must be daemon threads.
     * This test re‑uses the executor created in {@code @BeforeEach}.
     */
    @Test
    void newScheduledExecutorService_allThreadsAreDaemon() throws Exception {
        // Submit a simple task that returns the executing thread.
        Future<Thread> future = executor.submit(() -> Thread.currentThread());
        Thread thread = future.get();
        assertNotNull(thread, "Returned thread must not be null");
        assertTrue(thread.isDaemon(), "Thread should be daemon as set by the custom factory");
    }

    /**
     * Verify that providing an invalid (zero or negative) core pool size via reflection
     * causes the constructor of {@link ScheduledThreadPoolExecutor} to throw
     * {@link IllegalArgumentException}.
     *
     * <p>The test temporarily overwrites {@link CoreConstants#SCHEDULED_EXECUTOR_POOL_SIZE}
     * using reflection, invokes the method under test, and finally restores the original
     * constant value to avoid side‑effects for other tests.</p>
     *
     * @param invalidSize the core pool size to inject (0 or negative)
     */
    @ParameterizedTest(name = "core pool size = {0} should cause IllegalArgumentException")
    @ValueSource(ints = { 0, -5 })
    void newScheduledExecutorService_invalidCorePoolSize_throwsException(int invalidSize) throws Exception {
        // --- arrange ---------------------------------------------------------
        // Save original constant value.
        Field constantField = CoreConstants.class.getDeclaredField("SCHEDULED_EXECUTOR_POOL_SIZE");
        constantField.setAccessible(true);
        int originalValue = constantField.getInt(null);
        try {
            // Inject the invalid value.
            constantField.setInt(null, invalidSize);
            // --- act & assert -------------------------------------------------
            // The constructor should reject the non‑positive size.
            assertThrows(IllegalArgumentException.class, ExecutorServiceUtil::newScheduledExecutorService, "Expected IllegalArgumentException for core pool size = " + invalidSize);
        } finally {
            // --- cleanup --------------------------------------------------------
            // Restore the original constant regardless of test outcome.
            constantField.setInt(null, originalValue);
        }
    }
}
