package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SDTest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        // Obtain the executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull("Executor must not be null", executor);

        // Verify core and maximum pool sizes – the current Logback implementation
        // creates the executor with a core pool size equal to CoreConstants.MAX_POOL_SIZE.
        assertEquals("Core pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());

        // Verify keep‑alive time (the implementation uses milliseconds)
        long keepAlive = executor.getKeepAliveTime(TimeUnit.MILLISECONDS);
        assertEquals("Keep‑alive time should match CoreConstants.MAX_POOL_SIZE (ms)",
                CoreConstants.MAX_POOL_SIZE, keepAlive);

        // Submit a task that captures the thread name and daemon flag
        Callable<String> task = () -> {
            Thread t = Thread.currentThread();
            // Encode daemon flag in the result for later verification
            return (t.isDaemon() ? "daemon:" : "non-daemon:") + t.getName();
        };

        Future<String> future = executor.submit(task);
        String result = future.get(); // may throw ExecutionException / InterruptedException

        // Verify that the thread is a daemon and its name starts with the expected prefix
        assertTrue("Thread should be a daemon thread", result.startsWith("daemon:"));
        String threadName = result.substring("daemon:".length());
        assertTrue("Thread name should start with 'logback-'", threadName.startsWith("logback-"));

        // Clean up
        executor.shutdownNow();
        assertTrue("Executor should terminate promptly", executor.awaitTermination(5, TimeUnit.SECONDS));
    }
}
