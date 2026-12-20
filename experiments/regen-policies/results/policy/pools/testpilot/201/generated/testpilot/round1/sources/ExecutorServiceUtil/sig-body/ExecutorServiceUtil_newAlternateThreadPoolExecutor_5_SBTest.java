package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() {
        // Obtain the executor from the utility method
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();

        // Basic sanity checks
        assertNotNull("Executor must not be null", executor);
        assertTrue("Executor should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor threadPool = (ThreadPoolExecutor) executor;

        // Verify the configuration matches Logback's expectations
        assertEquals("Core pool size should be 0", 0, threadPool.getCorePoolSize());
        assertEquals("Maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, threadPool.getMaximumPoolSize());

        // The keep‑alive time is defined in CoreConstants (seconds)
        long expectedKeepAlive = CoreConstants.ALTERNATE_THREAD_POOL_KEEP_ALIVE_TIME;
        long actualKeepAlive = threadPool.getKeepAliveTime(TimeUnit.SECONDS);
        assertEquals("Keep‑alive time should match CoreConstants",
                expectedKeepAlive, actualKeepAlive);

        // Ensure the executor can be shut down cleanly
        executor.shutdownNow();
        assertTrue("Executor should be shut down after shutdownNow()", executor.isShutdown());
    }
}
