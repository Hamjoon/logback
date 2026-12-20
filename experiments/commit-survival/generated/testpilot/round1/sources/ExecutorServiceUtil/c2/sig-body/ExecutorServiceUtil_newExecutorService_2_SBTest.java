package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class ExecutorServiceUtil_newExecutorService_2_SBTest {

    @Test
    public void testNewExecutorService() throws Exception {
        // Obtain the executor service
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();

        // Basic sanity checks
        assertNotNull("ExecutorService should not be null", executor);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // Verify that the pool is configured with the expected defaults.
        // Logback's ExecutorServiceUtil creates a cached thread pool:
        // core size = 0, max size = Integer.MAX_VALUE, keep‑alive = 60 seconds.
        assertEquals("Core pool size should be 0", 0, tpe.getCorePoolSize());
        assertEquals("Maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, tpe.getMaximumPoolSize());
        assertEquals("Keep‑alive time should be 60 seconds",
                TimeUnit.SECONDS.toMillis(60), tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify that a submitted task actually runs
        final CountDownLatch latch = new CountDownLatch(1);
        executor.submit(() -> latch.countDown());

        // Wait a short time for the task to complete
        assertTrue("Task should have completed within 2 seconds", latch.await(2, TimeUnit.SECONDS));

        // Shut down the executor and verify its state
        executor.shutdown();
        assertTrue("Executor should be shut down after shutdown()", executor.isShutdown());

        // Await termination to ensure clean exit
        assertTrue("Executor should terminate within 5 seconds",
                executor.awaitTermination(5, TimeUnit.SECONDS));
    }
}
