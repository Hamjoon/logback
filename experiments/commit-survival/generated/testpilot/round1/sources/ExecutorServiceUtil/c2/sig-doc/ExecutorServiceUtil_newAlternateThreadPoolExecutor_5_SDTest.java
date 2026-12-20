package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SDTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        ExecutorService executor = null;
        try {
            // Obtain the executor from the utility method
            executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
            assertNotNull("Executor should not be null", executor);
            assertTrue("Returned object must implement ExecutorService", executor instanceof ExecutorService);

            // Submit a simple task and verify it runs correctly
            Future<String> future = executor.submit(() -> "logback");
            String result = future.get(5, TimeUnit.SECONDS);
            assertEquals("Task should return the expected string", "logback", result);

            // Verify the executor is not shut down immediately after task execution
            assertFalse("Executor should not be shut down after task execution", executor.isShutdown());

            // Shut down the executor and ensure it terminates promptly
            executor.shutdown();
            boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
            assertTrue("Executor should terminate after shutdown", terminated);
        } finally {
            // Ensure resources are released even if the test fails
            if (executor != null && !executor.isShutdown()) {
                executor.shutdownNow();
            }
        }
    }
}
