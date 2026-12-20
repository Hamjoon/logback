package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Tests for {@link ExecutorServiceUtil#newExecutorService()}.
 */
public class ExecutorServiceUtil_newExecutorService_2_STest {

    @Test
    public void testNewExecutorService() {
        // Obtain the executor service
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        assertNotNull("ExecutorService should not be null", executor);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // Verify pool size configuration
        assertEquals("Core pool size should be 0", 0, tpe.getCorePoolSize());
        assertEquals("Maximum pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Verify the thread factory creates daemon threads with an appropriate name
        ThreadFactory tf = tpe.getThreadFactory();
        Thread testThread = tf.newThread(() -> {});
        assertTrue("Threads created by the factory must be daemon threads", testThread.isDaemon());
        assertThat("Thread name should contain 'logback'",
                testThread.getName(), Matchers.containsString("logback"));

        // Clean up
        executor.shutdownNow();
    }
}
