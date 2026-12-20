package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadFactory;

/**
 * Tests for {@link ExecutorServiceUtil#newThreadPoolExecutor()}.
 */
public class ExecutorServiceUtil_newThreadPoolExecutor_3_STest {

    @Test
    public void testNewThreadPoolExecutor() {
        // Obtain the executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull("Executor should not be null", executor);

        // Verify core and maximum pool sizes
        assertEquals("Core pool size should be 0", 0, executor.getCorePoolSize());
        assertEquals("Maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, executor.getMaximumPoolSize());

        // Verify keep‑alive time (seconds) matches CoreConstants.SECONDS_IN_MINUTE
        assertEquals("Keep‑alive time should match CoreConstants.SECONDS_IN_MINUTE",
                CoreConstants.SECONDS_IN_MINUTE,
                executor.getKeepAliveTime(TimeUnit.SECONDS));

        // Verify the work queue is a SynchronousQueue
        assertTrue("Work queue should be a SynchronousQueue",
                executor.getQueue() instanceof SynchronousQueue);

        // Verify the thread factory creates daemon threads with the expected name prefix
        ThreadFactory tf = executor.getThreadFactory();
        assertNotNull("ThreadFactory should not be null", tf);
        Thread testThread = tf.newThread(() -> {});
        assertTrue("Threads created by the factory should be daemon", testThread.isDaemon());
        assertThat("Thread name should start with the logback prefix",
                testThread.getName(), Matchers.startsWith("logback-"));

        // Clean up the executor
        executor.shutdownNow();
        assertTrue("Executor should be shut down after shutdownNow()", executor.isShutdown());
    }
}
