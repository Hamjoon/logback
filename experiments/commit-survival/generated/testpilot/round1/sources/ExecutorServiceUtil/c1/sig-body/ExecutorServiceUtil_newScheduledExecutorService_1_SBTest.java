package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newScheduledExecutorService_1_SBTest {

    @Test
    public void testNewScheduledExecutorService() {
        // invoke the method under test
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();

        // basic non‑null check
        assertNotNull("Executor must not be null", executor);

        // it must be a ScheduledThreadPoolExecutor (the concrete type used by the util)
        assertTrue("Executor should be a ScheduledThreadPoolExecutor",
                executor instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;

        // verify the core pool size matches the constant defined in CoreConstants
        assertEquals("Core pool size must match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE,
                stpe.getCorePoolSize());

        // verify the thread factory is the one supplied by ExecutorServiceUtil
        assertSame("ThreadFactory must be the one defined in ExecutorServiceUtil",
                ExecutorServiceUtil.THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE,
                stpe.getThreadFactory());

        // clean up – shut down the executor to avoid thread leaks in the test run
        executor.shutdownNow();
    }
}
