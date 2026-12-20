package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_STest {

    @Test
    public void testNewThreadPoolExecutor() {
        // Obtain the executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull("Executor should not be null", executor);

        // Verify core and max pool sizes
        assertEquals("Core pool size should be 0", 0, executor.getCorePoolSize());
        assertEquals("Maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, executor.getMaximumPoolSize());

        // Verify keep‑alive time (seconds)
        // CoreConstants defines ONE_DAY_IN_MILLIS; convert it to seconds.
        long expectedKeepAliveSeconds = CoreConstants.ONE_DAY_IN_MILLIS / 1000L;
        assertEquals("Keep‑alive time should be one day in seconds",
                expectedKeepAliveSeconds,
                executor.getKeepAliveTime(TimeUnit.SECONDS));

        // Verify the work queue type
        assertTrue("Work queue should be a SynchronousQueue",
                executor.getQueue() instanceof SynchronousQueue);

        // Verify the thread factory creates daemon threads with the expected name prefix
        ThreadFactory tf = executor.getThreadFactory();
        Thread testThread = tf.newThread(() -> {});
        assertTrue("Threads created by the factory must be daemon", testThread.isDaemon());
        assertThat("Thread name should start with the logback prefix",
                testThread.getName(), Matchers.startsWith("logback-"));

        // Clean up the executor to avoid thread leaks in the test environment
        executor.shutdownNow();
    }
}
