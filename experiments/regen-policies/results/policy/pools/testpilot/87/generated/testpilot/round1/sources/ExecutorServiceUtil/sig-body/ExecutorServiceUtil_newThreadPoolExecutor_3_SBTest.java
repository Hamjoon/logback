package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SBTest {

    @Test
    public void testNewThreadPoolExecutor() {
        // Obtain the executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull("Executor should not be null", executor);

        // Verify core and max pool sizes
        assertEquals("Core pool size mismatch",
                CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size mismatch",
                CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());

        // Verify keep‑alive time (0 milliseconds)
        assertEquals("Keep‑alive time should be 0 ms",
                0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify the work queue type
        assertTrue("Work queue should be a SynchronousQueue",
                executor.getQueue() instanceof SynchronousQueue);

        // Submit a simple task and ensure it runs
        final boolean[] ran = {false};
        executor.submit(() -> ran[0] = true);

        // Shut down and await termination
        executor.shutdown();
        try {
            boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
            assertTrue("Executor did not terminate within timeout", terminated);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Interrupted while awaiting executor termination");
        }

        // Verify the task was executed
        assertTrue("Submitted task should have run", ran[0]);
    }
}
