package ch.qos.logback.core.util;

import org.junit.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newScheduledExecutorService_1_STest {

    @Test
    public void testNewScheduledExecutorService() throws InterruptedException, ExecutionException {
        // Obtain the executor
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotNull("Executor must not be null", executor);
        assertTrue("Executor should be a ScheduledThreadPoolExecutor",
                executor instanceof ScheduledThreadPoolExecutor);

        ScheduledThreadPoolExecutor scheduledExecutor = (ScheduledThreadPoolExecutor) executor;

        // Submit a simple task that returns the thread it runs on
        Callable<Thread> task = Thread::currentThread;
        Future<Thread> future = scheduledExecutor.submit(task);
        Thread taskThread = future.get(); // wait for execution

        // Verify that the thread created by the executor is a daemon and has the expected name prefix
        assertTrue("Task thread must be a daemon thread", taskThread.isDaemon());

        // Logback uses this prefix for threads created by the scheduled executor service.
        // If the constant ever moves, the literal will still reflect the default behaviour.
        String expectedPrefix = "logback-scheduled-";

        assertNotNull("Thread name prefix constant must not be null", expectedPrefix);
        assertTrue("Thread name should start with the expected prefix",
                taskThread.getName().startsWith(expectedPrefix));

        // Clean up
        scheduledExecutor.shutdownNow();
    }
}
