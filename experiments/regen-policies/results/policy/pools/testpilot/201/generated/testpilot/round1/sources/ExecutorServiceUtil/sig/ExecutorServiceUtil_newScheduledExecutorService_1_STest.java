package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.*;

public class ExecutorServiceUtil_newScheduledExecutorService_1_STest {

    @Test
    public void testNewScheduledExecutorService() throws Exception {
        // Obtain the executor
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotNull("Executor should not be null", executor);
        // It should be a ScheduledThreadPoolExecutor with a core pool size of 1
        assertTrue("Executor should be a ScheduledThreadPoolExecutor",
                executor instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor ste = (ScheduledThreadPoolExecutor) executor;
        assertEquals("Core pool size should be 1", 1, ste.getCorePoolSize());

        // Schedule a task that returns the thread it runs on
        Callable<Thread> task = Thread::currentThread;
        Future<Thread> future = executor.schedule(task, 0, TimeUnit.MILLISECONDS);

        // Get the thread and verify its properties
        Thread taskThread = future.get(2, TimeUnit.SECONDS);
        assertNotNull("Task thread should not be null", taskThread);
        assertTrue("Task thread must be a daemon thread", taskThread.isDaemon());
        assertThat("Thread name should start with the logback prefix",
                taskThread.getName(), Matchers.startsWith("logback-"));

        // Clean up
        executor.shutdownNow();
        assertTrue("Executor should terminate promptly", executor.awaitTermination(2, TimeUnit.SECONDS));
    }
}
