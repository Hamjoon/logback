package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;

/**
 * Test for {@link ExecutorServiceUtil#newScheduledExecutorService()}.
 */
public class ExecutorServiceUtil_newScheduledExecutorService_1_STest {

    @Test
    public void testNewScheduledExecutorService() {
        // Obtain the executor
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();

        // Basic sanity checks
        assertNotNull("Executor should not be null", executor);
        assertTrue("Executor should be a ScheduledExecutorService",
                executor instanceof ScheduledExecutorService);

        // The concrete implementation used by Logback is a ScheduledThreadPoolExecutor
        assertTrue("Executor should be a ScheduledThreadPoolExecutor",
                executor instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;

        // Verify the thread factory creates daemon threads with the expected naming pattern
        ThreadFactory tf = stpe.getThreadFactory();
        assertNotNull("ThreadFactory should not be null", tf);
        Thread thread = tf.newThread(() -> { /* no‑op */ });

        assertTrue("Threads created by the factory must be daemon threads", thread.isDaemon());
        // Logback names its scheduled executor threads with a prefix that contains "logback"
        assertThat("Thread name should contain the Logback prefix",
                thread.getName(), Matchers.containsString("logback"));

        // Clean up the executor to avoid thread leaks in the test run
        executor.shutdownNow();
    }
}
