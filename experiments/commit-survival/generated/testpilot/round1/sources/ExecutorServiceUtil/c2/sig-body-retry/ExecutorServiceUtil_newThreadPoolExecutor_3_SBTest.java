package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SBTest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        // Obtain a new executor from the utility class
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        // Verify core and maximum pool sizes match the constants
        assertEquals("Core pool size should match CoreConstants.CORE_POOL_SIZE",
                CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());

        // Verify keep‑alive time is zero milliseconds
        assertEquals("Keep‑alive time should be 0 ms",
                0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify the work queue is a SynchronousQueue
        assertTrue("Work queue should be a SynchronousQueue",
                executor.getQueue() instanceof SynchronousQueue);

        // Verify the thread factory is the one defined in ExecutorServiceUtil
        // The field is private, so we access it via reflection.
        Field tfField = ExecutorServiceUtil.class.getDeclaredField(
                "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        tfField.setAccessible(true);
        ThreadFactory expectedFactory = (ThreadFactory) tfField.get(null);
        assertSame("ThreadFactory should be the predefined one",
                expectedFactory,
                executor.getThreadFactory());

        // Clean up the executor to avoid thread leakage
        executor.shutdownNow();
        try {
            // Wait a short time for termination; this should always succeed for a freshly created executor
            assertTrue("Executor should terminate promptly after shutdownNow",
                    executor.awaitTermination(2, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Interrupted while awaiting executor termination");
        }
    }
}
