package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newExecutorService_2_SBTest {

    @Test
    public void testNewExecutorService() {
        // obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();

        // basic sanity checks
        assertNotNull("ExecutorService should not be null", executor);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor threadPool = (ThreadPoolExecutor) executor;

        // verify that the pool is configured according to Logback's defaults
        // CoreConstants no longer exposes CPU_COUNT, use Runtime instead
        int expectedCore = Runtime.getRuntime().availableProcessors();
        int expectedMax = expectedCore * 2;
        long expectedKeepAlive = 60L; // seconds, as used by Logback

        assertEquals("Core pool size should match CPU count", expectedCore, threadPool.getCorePoolSize());
        assertEquals("Maximum pool size should be twice the CPU count", expectedMax, threadPool.getMaximumPoolSize());
        assertEquals("Keep‑alive time should be 60 seconds", expectedKeepAlive,
                threadPool.getKeepAliveTime(TimeUnit.SECONDS));

        // clean up – shut the executor down to avoid thread leakage in the test run
        executor.shutdownNow();
    }
}
