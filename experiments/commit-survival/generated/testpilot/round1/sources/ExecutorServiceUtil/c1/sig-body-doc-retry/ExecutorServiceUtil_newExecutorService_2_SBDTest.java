package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newExecutorService_2_SBDTest {

    @Test
    public void testNewExecutorService() {
        // Exercise the method under test
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();

        // Basic sanity checks
        assertNotNull("ExecutorService should not be null", executor);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        // Cast to inspect internal configuration
        ThreadPoolExecutor threadPool = (ThreadPoolExecutor) executor;

        // Verify that the executor is configured the same way as newThreadPoolExecutor()
        // (core pool size = 0, max pool size = Integer.MAX_VALUE, keep‑alive = 1 day)
        assertEquals("Core pool size should be 0", 0, threadPool.getCorePoolSize());
        assertEquals("Maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, threadPool.getMaximumPoolSize());

        // The keep‑alive time is expressed in the time unit used when the executor was created.
        // Logback uses a keep‑alive of one day. Compute the expected value in seconds.
        long expectedKeepAlive = TimeUnit.DAYS.toSeconds(1);
        long keepAlive = threadPool.getKeepAliveTime(TimeUnit.SECONDS);
        assertEquals("Keep‑alive time should be one day in seconds",
                expectedKeepAlive, keepAlive);

        // Clean up – shut down the executor to avoid thread leaks in the test run
        threadPool.shutdownNow();
        try {
            // Wait a short time for termination; if it doesn't terminate, the test still passes
            threadPool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // restore interrupt status
        }
    }
}
