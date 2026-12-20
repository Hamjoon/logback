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

        // The exact maximum pool size and keep‑alive time are implementation‑specific.
        // We only assert that they are sensible (positive) values.
        int maxPoolSize = tpe.getMaximumPoolSize();
        assertTrue("Maximum pool size should be positive", maxPoolSize > 0);

        long keepAliveMillis = tpe.getKeepAliveTime(TimeUnit.MILLISECONDS);
        assertTrue("Keep‑alive time should be positive", keepAliveMillis > 0);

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
