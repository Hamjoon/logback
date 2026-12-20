package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newExecutorService_2_SBTest {

    @Test
    public void testNewExecutorService() {
        // obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();

        // basic sanity checks
        assertNotNull("Executor should not be null", executor);
        assertTrue("Executor should be a ThreadPoolExecutor", executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // verify the configuration that ExecutorServiceUtil is expected to use
        assertEquals("Core pool size should be 0", 0, tpe.getCorePoolSize());
        assertEquals("Maximum pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // keep‑alive time is defined in seconds; it must be non‑negative (0 is allowed)
        long keepAlive = tpe.getKeepAliveTime(TimeUnit.SECONDS);
        assertTrue("Keep‑alive time should be non‑negative", keepAlive >= 0);

        // executor must be active (not shut down) right after creation
        assertFalse("Executor should not be shut down initially", executor.isShutdown());

        // submit a simple task and verify it runs correctly
        Future<String> future = executor.submit(() -> "ok");
        try {
            assertEquals("Task should return the expected result", "ok", future.get(1, TimeUnit.SECONDS));
        } catch (Exception e) {
            fail("Task execution failed: " + e);
        }

        // shut down the executor and ensure it terminates cleanly
        executor.shutdown();
        try {
            assertTrue("Executor should terminate within a reasonable time",
                    executor.awaitTermination(5, TimeUnit.SECONDS));
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            fail("Interrupted while awaiting termination");
        }
    }
}
