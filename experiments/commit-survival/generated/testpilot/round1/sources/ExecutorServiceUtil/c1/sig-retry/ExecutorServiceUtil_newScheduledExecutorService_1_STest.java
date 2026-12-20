package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Test for {@link ExecutorServiceUtil#newScheduledExecutorService()}.
 */
public class ExecutorServiceUtil_newScheduledExecutorService_1_STest {

    @Test
    public void testNewScheduledExecutorService() throws Exception {
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        try {
            // Submit a task that returns the thread it runs on
            Future<Thread> future = executor.submit(() -> Thread.currentThread());

            // Get the thread (wait a short time to avoid test hangs)
            Thread taskThread = future.get(5, TimeUnit.SECONDS);

            // Verify the thread is not null
            assertNotNull("The task thread should be null", taskThread);

            // Verify the thread is a daemon thread as required by Logback
            assertTrue("The task thread should be a daemon thread", taskThread.isDaemon());

            // Verify the thread name starts with the Logback scheduler prefix.
            // The constant CoreConstants.SCHEDULED_EXECUTOR_NAME is not available in this version,
            // so we assert the expected literal prefix directly.
            assertThat("Thread name should start with the Logback scheduler prefix",
                    taskThread.getName(),
                    Matchers.startsWith("logback"));
        } finally {
            // Ensure the executor is shut down to avoid thread leaks
            executor.shutdownNow();
        }
    }
}
