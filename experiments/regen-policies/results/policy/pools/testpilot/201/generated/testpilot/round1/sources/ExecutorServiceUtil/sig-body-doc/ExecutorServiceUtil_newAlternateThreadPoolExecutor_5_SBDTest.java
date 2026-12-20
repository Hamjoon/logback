package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBDTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        // Obtain two executors to ensure each call creates a fresh instance
        ExecutorService exec1 = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        ExecutorService exec2 = ExecutorServiceUtil.newAlternateThreadPoolExecutor();

        // Basic sanity checks
        assertNotNull("Executor should not be null", exec1);
        assertNotNull("Second executor should not be null", exec2);
        assertNotSame("Each call should return a distinct executor instance", exec1, exec2);
        assertTrue("Returned object must implement ExecutorService", exec1 instanceof ExecutorService);

        // Submit a simple task and verify it executes correctly
        Callable<String> task = () -> "logback-test";
        Future<String> future = exec1.submit(task);
        String result = future.get(2, TimeUnit.SECONDS);
        assertEquals("Task should return the expected string", "logback-test", result);

        // Clean up
        exec1.shutdownNow();
        exec2.shutdownNow();
        assertTrue("Executor should terminate promptly", exec1.awaitTermination(2, TimeUnit.SECONDS));
        assertTrue("Second executor should terminate promptly", exec2.awaitTermination(2, TimeUnit.SECONDS));
    }
}
