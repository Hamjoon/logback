package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_STest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        // obtain the executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull("Executor must not be null", executor);

        // verify core and max pool sizes
        assertEquals("Core pool size should be 0", 0, executor.getCorePoolSize());
        assertEquals("Maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, executor.getMaximumPoolSize());

        // verify keep‑alive time (in milliseconds)
        long keepAlive = executor.getKeepAliveTime(TimeUnit.MILLISECONDS);
        // CoreConstants.SECONDS_TO_MILLIS is not public; use the expected value directly
        assertEquals("Keep‑alive time should be 1000 milliseconds",
                1000L, keepAlive);

        // verify that core threads are allowed to time out
        assertTrue("Core threads must be allowed to time out", executor.allowsCoreThreadTimeOut());

        // submit a simple task and capture the thread that runs it
        final Thread[] capturedThread = new Thread[1];
        Future<?> future = executor.submit(() -> capturedThread[0] = Thread.currentThread());

        // wait for task completion
        future.get(5, TimeUnit.SECONDS);
        assertNotNull("Task should have run on a thread", capturedThread[0]);

        // verify that the thread created by the executor is a daemon thread
        assertTrue("Executor‑created thread must be daemon", capturedThread[0].isDaemon());

        // clean up
        executor.shutdownNow();
        assertTrue("Executor should be shut down", executor.isShutdown());
    }
}
