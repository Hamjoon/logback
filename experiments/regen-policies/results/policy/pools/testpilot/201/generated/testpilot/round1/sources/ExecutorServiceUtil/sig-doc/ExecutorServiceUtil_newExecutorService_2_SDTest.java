package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newExecutorService_2_SDTest {

    @Test
    public void testNewExecutorService() {
        // Obtain the executor service
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        assertNotNull("ExecutorService should not be null", executor);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // Verify the pool configuration matches the implementation contract
        assertEquals("Core pool size should be 0", 0, tpe.getCorePoolSize());
        assertEquals("Maximum pool size should match CoreConstants.MAX_THREADS",
                CoreConstants.MAX_THREADS, tpe.getMaximumPoolSize());
        assertEquals("Keep‑alive time should match CoreConstants.DEFAULT_KEEPALIVE_MILLIS",
                CoreConstants.DEFAULT_KEEPALIVE_MILLIS,
                tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Submit a simple task to ensure the executor actually runs work
        Future<Integer> future = executor.submit(() -> 42);
        try {
            assertEquals("Task should return the expected result", Integer.valueOf(42),
                    future.get(5, TimeUnit.SECONDS));
        } catch (Exception e) {
            fail("Task execution failed: " + e);
        } finally {
            // Clean up the executor
            executor.shutdownNow();
        }
    }
}
