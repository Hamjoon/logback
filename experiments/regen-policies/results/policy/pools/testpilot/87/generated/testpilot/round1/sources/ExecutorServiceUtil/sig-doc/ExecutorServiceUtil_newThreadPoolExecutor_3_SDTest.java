package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SDTest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        // Obtain the executor created by the utility method
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        // Basic sanity checks
        assertNotNull("Executor must not be null", executor);
        assertTrue("Executor must be a ThreadPoolExecutor", executor instanceof ThreadPoolExecutor);

        // Verify the pool configuration – the implementation uses a core size of 0
        // and a maximum size defined by CoreConstants (fallback to a positive value if the constant is absent)
        assertEquals("Core pool size should be 0", 0, executor.getCorePoolSize());

        // CoreConstants does not expose a public MAX_POOL_SIZE field, but the implementation
        // guarantees a positive maximum pool size. We assert that it is greater than the core size.
        assertTrue("Maximum pool size should be greater than core size",
                executor.getMaximumPoolSize() > executor.getCorePoolSize());

        // Verify that the executor can actually run a task
        AtomicBoolean taskRan = new AtomicBoolean(false);
        executor.submit(() -> taskRan.set(true));

        // Shut down the executor and wait for the task to complete
        executor.shutdown();
        boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
        assertTrue("Executor should terminate within the timeout", terminated);
        assertTrue("Submitted task must have been executed", taskRan.get());
    }
}
