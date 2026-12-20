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
        // Exercise the method under test
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        // Verify core pool size
        assertEquals("Core pool size should match CoreConstants.CORE_POOL_SIZE",
                CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());

        // Verify maximum pool size
        assertEquals("Maximum pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());

        // Verify keep‑alive time (0 milliseconds)
        assertEquals("Keep‑alive time should be 0 milliseconds",
                0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify the work queue is a SynchronousQueue
        assertTrue("Work queue should be a SynchronousQueue",
                executor.getQueue() instanceof SynchronousQueue);

        // Verify the thread factory is the one defined in ExecutorServiceUtil.
        // The field is private, so we obtain it via reflection.
        Field factoryField = ExecutorServiceUtil.class
                .getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        factoryField.setAccessible(true);
        ThreadFactory expectedFactory = (ThreadFactory) factoryField.get(null);

        assertSame("ThreadFactory should be the predefined one from ExecutorServiceUtil",
                expectedFactory, executor.getThreadFactory());

        // Clean up the executor to avoid thread leakage
        executor.shutdownNow();
        try {
            // Await termination to ensure the executor really shuts down
            boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
            assertTrue("Executor should terminate promptly after shutdownNow()", terminated);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Interrupted while awaiting executor termination");
        }
    }
}
