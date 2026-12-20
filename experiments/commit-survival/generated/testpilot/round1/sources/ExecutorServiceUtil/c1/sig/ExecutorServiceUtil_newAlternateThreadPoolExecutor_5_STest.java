package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_STest {

    @Test
    public void testNewAlternateThreadPoolExecutor() {
        // Obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();

        // Basic non‑null check
        assertNotNull("Executor must not be null", executor);

        // It should be a ThreadPoolExecutor
        assertTrue("Executor should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // Verify core pool size is 0 (no core threads)
        assertEquals("Core pool size should be 0", 0, tpe.getCorePoolSize());

        // Verify maximum pool size is Integer.MAX_VALUE (unbounded)
        assertEquals("Maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, tpe.getMaximumPoolSize());

        // Verify keep‑alive time matches the constant defined by Logback
        long keepAliveMs = tpe.getKeepAliveTime(TimeUnit.MILLISECONDS);
        assertEquals("Keep‑alive time should match CoreConstants.ALTERNATE_THREAD_POOL_KEEP_ALIVE_TIME",
                CoreConstants.ALTERNATE_THREAD_POOL_KEEP_ALIVE_TIME, keepAliveMs);

        // Verify the work queue is a SynchronousQueue (no task buffering)
        BlockingQueue<Runnable> queue = tpe.getQueue();
        assertTrue("Work queue should be a SynchronousQueue",
                queue instanceof SynchronousQueue);

        // Clean up – shut down the executor to avoid thread leaks in the test run
        executor.shutdownNow();
    }
}
