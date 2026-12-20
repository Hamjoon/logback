package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests for {@link ExecutorServiceUtil#newThreadPoolExecutor()}.
 */
public class ExecutorServiceUtil_newThreadPoolExecutor_3_SBTest {

    @Test
    public void testNewThreadPoolExecutor() {
        // Obtain the executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull("Executor should not be null", executor);

        // Verify core and maximum pool sizes
        assertEquals("Core pool size should match CoreConstants.CORE_POOL_SIZE",
                CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size should be CORE_POOL_SIZE + 1",
                CoreConstants.CORE_POOL_SIZE + 1, executor.getMaximumPoolSize());

        // Verify keep‑alive time (in milliseconds)
        assertEquals("Keep‑alive time should be 100 ms",
                100L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify that core threads are allowed to time out
        assertTrue("Core threads should be allowed to time out", executor.allowsCoreThreadTimeOut());

        // Verify that the work queue is a LinkedBlockingQueue
        assertThat("Work queue should be a LinkedBlockingQueue",
                executor.getQueue(), Matchers.instanceOf(LinkedBlockingQueue.class));

        // Submit a simple task and ensure it runs
        final boolean[] ran = {false};
        executor.submit(() -> ran[0] = true);

        // Shut down the executor and await termination
        executor.shutdown();
        try {
            boolean terminated = executor.awaitTermination(2, TimeUnit.SECONDS);
            assertTrue("Executor should terminate within timeout", terminated);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Interrupted while awaiting executor termination");
        }

        // Verify that the task was executed
        assertTrue("Submitted task should have been executed", ran[0]);
    }
}
