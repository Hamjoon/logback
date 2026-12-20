package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExecutorServiceUtil_newScheduledExecutorService_1_SBTest {

    @Test
    public void testNewScheduledExecutorService() throws Exception {
        // Obtain the executor
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotNull("Executor should not be null", executor);
        assertTrue("Executor should be a ScheduledThreadPoolExecutor",
                executor instanceof ScheduledThreadPoolExecutor);

        // Verify the core pool size matches the constant
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;
        assertEquals("Core pool size should match CoreConstants",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE,
                stpe.getCorePoolSize());

        // Submit a task that records the thread name and daemon flag
        Callable<String> task = () -> Thread.currentThread().getName() + "|" + Thread.currentThread().isDaemon();
        Future<String> future = executor.schedule(task, 0, TimeUnit.MILLISECONDS);
        String result = future.get(); // blocks until execution

        // Split the result
        String[] parts = result.split("\\|");
        assertEquals("Result should contain name and daemon flag", 2, parts.length);
        String threadName = parts[0];
        boolean isDaemon = Boolean.parseBoolean(parts[1]);

        // Verify the thread name follows the naming convention used by the util.
        // In older Logback versions the prefix is "logback-",
        // while newer versions use "logback-scheduled-executor-".
        // Accept either prefix to keep the test robust across versions.
        assertThat("Thread name should start with the expected prefix",
                threadName, anyOf(startsWith("logback-scheduled-executor-"), startsWith("logback-")));

        // Verify the thread is a daemon thread as defined by the factory
        assertTrue("Thread should be a daemon thread", isDaemon);

        // Clean up
        executor.shutdownNow();
    }
}
