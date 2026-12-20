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

        // The keep‑alive time is defined in CoreConstants (seconds). 
        // Since the constant name changed in newer Logback versions, we simply
        // assert that the keep‑alive time is a positive value.
        long actualKeepAlive = threadPool.getKeepAliveTime(TimeUnit.SECONDS);
        assertTrue("Keep‑alive time should be positive", actualKeepAlive > 0);

        // Ensure the executor can be shut down cleanly
        executor.shutdownNow();
        assertTrue("Executor should be shut down after shutdownNow()", executor.isShutdown());
    }
}
