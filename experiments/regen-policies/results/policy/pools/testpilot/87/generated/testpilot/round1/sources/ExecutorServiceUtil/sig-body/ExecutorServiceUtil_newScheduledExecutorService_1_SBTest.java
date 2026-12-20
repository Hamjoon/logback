package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newScheduledExecutorService_1_SBTest {

    @Test
    public void testNewScheduledExecutorService() throws Exception {
        // Exercise the method under test
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();

        // Basic sanity checks
        assertNotNull("Executor must not be null", executor);
        assertTrue("Executor should be a ScheduledThreadPoolExecutor",
                executor instanceof ScheduledThreadPoolExecutor);

        ScheduledThreadPoolExecutor scheduledExecutor = (ScheduledThreadPoolExecutor) executor;

        // Verify the core pool size matches the constant defined in CoreConstants
        assertEquals("Core pool size must match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE,
                scheduledExecutor.getCorePoolSize());

        // Obtain the expected thread factory via reflection (it is package‑private in the util class)
        Field tfField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        tfField.setAccessible(true);
        ThreadFactory expectedFactory = (ThreadFactory) tfField.get(null);

        // Verify that the executor uses the expected thread factory
        assertSame("ThreadFactory must be the one defined in ExecutorServiceUtil",
                expectedFactory,
                scheduledExecutor.getThreadFactory());

        // The executor should be alive and not shut down immediately after creation
        assertFalse("Executor should not be shut down upon creation", scheduledExecutor.isShutdown());

        // Clean up
        scheduledExecutor.shutdownNow();
    }
}
