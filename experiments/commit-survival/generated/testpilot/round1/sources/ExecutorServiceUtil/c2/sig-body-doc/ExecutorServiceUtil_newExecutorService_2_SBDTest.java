package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newExecutorService_2_SBDTest {

    @Test
    public void testNewExecutorService() throws Exception {
        // Obtain the executor service
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        assertNotNull("ExecutorService should not be null", executor);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor threadPool = (ThreadPoolExecutor) executor;

        // Verify the typical configuration used by Logback's ExecutorServiceUtil
        assertEquals("Core pool size should be 0 (cached pool)", 0, threadPool.getCorePoolSize());
        assertEquals("Maximum pool size should be Integer.MAX_VALUE (cached pool)",
                Integer.MAX_VALUE, threadPool.getMaximumPoolSize());
        assertEquals("Keep‑alive time should be 60 seconds",
                60L, threadPool.getKeepAliveTime(TimeUnit.SECONDS));

        // Verify that threads created by the pool are daemon threads
        Callable<Boolean> daemonCheck = () -> Thread.currentThread().isDaemon();
        Future<Boolean> future = executor.submit(daemonCheck);
        assertTrue("Threads created by the executor must be daemon threads", future.get());

        // Clean up
        executor.shutdownNow();
        assertTrue("Executor should terminate promptly after shutdownNow",
                executor.awaitTermination(5, TimeUnit.SECONDS));
    }
}
