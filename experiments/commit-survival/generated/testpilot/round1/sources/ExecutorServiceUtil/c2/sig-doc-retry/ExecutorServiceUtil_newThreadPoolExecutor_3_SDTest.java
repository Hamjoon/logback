package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SDTest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        // Obtain the executor created by the utility method
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        // Basic sanity checks
        assertNotNull("Executor must not be null", executor);
        assertEquals("Core pool size must match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size must match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());
        assertEquals("Keep‑alive time must be zero milliseconds",
                0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // The work queue should be a LinkedBlockingQueue (the default used by Logback)
        assertTrue("Work queue should be a LinkedBlockingQueue",
                executor.getQueue() instanceof LinkedBlockingQueue);

        // Verify that a simple task can be executed
        Future<String> future = executor.submit(() -> "executed");
        assertEquals("Task should return the expected result", "executed", future.get(1, TimeUnit.SECONDS));

        // Clean shutdown
        executor.shutdown();
        assertTrue("Executor should terminate within a reasonable time",
                executor.awaitTermination(5, TimeUnit.SECONDS));
    }
}
