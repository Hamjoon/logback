package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;

/**
 * Tests for {@link ExecutorServiceUtil#newExecutorService()}.
 */
public class ExecutorServiceUtil_newExecutorService_2_STest {

    @Test
    public void testNewExecutorService() {
        // Obtain the executor service
        ExecutorService executorService = ExecutorServiceUtil.newExecutorService();
        assertNotNull("ExecutorService should not be null", executorService);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executorService instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executorService;

        // Verify core pool size, max pool size and keep‑alive time
        assertEquals("Core pool size must be 0", 0, tpe.getCorePoolSize());
        assertEquals("Maximum pool size must be Integer.MAX_VALUE",
                Integer.MAX_VALUE, tpe.getMaximumPoolSize());
        assertEquals("Keep‑alive time must match CoreConstants.DEFAULT_KEEPALIVE_MILLIS",
                CoreConstants.DEFAULT_KEEPALIVE_MILLIS,
                tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify the work queue type
        assertTrue("Work queue should be a SynchronousQueue",
                tpe.getQueue() instanceof SynchronousQueue);

        // Verify the thread factory creates daemon threads with the expected name prefix
        ThreadFactory tf = tpe.getThreadFactory();
        Thread testThread = tf.newThread(() -> {});
        assertTrue("Threads created by the factory must be daemon", testThread.isDaemon());
        assertThat("Thread name should start with 'logback-'",
                testThread.getName(), Matchers.startsWith("logback-"));

        // Clean up
        executorService.shutdownNow();
    }
}
