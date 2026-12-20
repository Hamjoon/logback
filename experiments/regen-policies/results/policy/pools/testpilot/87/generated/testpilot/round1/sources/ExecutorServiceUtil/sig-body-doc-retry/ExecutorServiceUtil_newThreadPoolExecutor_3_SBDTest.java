package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SBDTest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        // Exercise the method under test
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        // Basic sanity checks
        assertNotNull("Executor should not be null", executor);
        assertEquals("Core pool size should match CoreConstants.CORE_POOL_SIZE",
                CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());
        assertEquals("Keep‑alive time should be 0 milliseconds",
                0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify the work queue type
        assertTrue("Work queue should be a SynchronousQueue",
                executor.getQueue() instanceof SynchronousQueue);

        // Verify the thread factory used is the one defined in ExecutorServiceUtil
        // The field is private, so we obtain it via reflection.
        Field tfField = ExecutorServiceUtil.class.getDeclaredField(
                "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        tfField.setAccessible(true);
        ThreadFactory expectedFactory = (ThreadFactory) tfField.get(null);
        assertSame("ThreadFactory should be the one provided by ExecutorServiceUtil",
                expectedFactory, executor.getThreadFactory());

        // Clean up
        executor.shutdownNow();
        assertTrue("Executor should terminate promptly after shutdownNow",
                executor.isTerminated() || executor.isShutdown());
    }
}
