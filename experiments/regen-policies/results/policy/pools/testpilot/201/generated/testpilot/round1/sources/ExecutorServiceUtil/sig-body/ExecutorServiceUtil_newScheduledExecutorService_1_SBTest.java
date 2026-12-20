package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.lang.reflect.Field;

/**
 * Tests {@link ExecutorServiceUtil#newScheduledExecutorService()}.
 *
 * The method should return a {@link ScheduledThreadPoolExecutor} whose core pool size
 * matches {@link CoreConstants#SCHEDULED_EXECUTOR_POOL_SIZE} and whose thread factory
 * is the one defined in {@link ExecutorServiceUtil#THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE}.
 */
public class ExecutorServiceUtil_newScheduledExecutorService_1_SBTest {

    @Test
    public void testNewScheduledExecutorService() throws Exception {
        // Exercise the method under test
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();

        // Basic sanity checks
        assertNotNull("The returned ScheduledExecutorService must not be null", ses);
        assertTrue("The returned executor should be a ScheduledThreadPoolExecutor",
                ses instanceof ScheduledThreadPoolExecutor);

        // Cast to the concrete type to inspect its configuration
        ScheduledThreadPoolExecutor executor = (ScheduledThreadPoolExecutor) ses;

        // Verify core pool size
        int expectedPoolSize = CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE;
        assertEquals("Core pool size must match the constant defined in CoreConstants",
                expectedPoolSize, executor.getCorePoolSize());

        // Verify the thread factory used by the executor
        // The thread factory field in ExecutorServiceUtil is package‑private static,
        // so we obtain it via reflection.
        Field tfField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        tfField.setAccessible(true);
        ThreadFactory expectedFactory = (ThreadFactory) tfField.get(null);
        ThreadFactory actualFactory = executor.getThreadFactory();

        assertSame("Executor must use the thread factory defined in ExecutorServiceUtil",
                expectedFactory, actualFactory);

        // Clean up – shut down the executor to avoid thread leakage in the test run
        executor.shutdownNow();
    }
}
