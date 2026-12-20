package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.*;

public class ExecutorServiceUtil_newExecutorService_2_SDTest {

    @Test
    public void testNewExecutorService() throws Exception {
        // Obtain the executor service
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();
        assertNotNull("ExecutorService should not be null", executor);

        // 1. Verify that a simple task executes correctly
        Future<Integer> simpleFuture = executor.submit(() -> 42);
        assertEquals("Task should return the expected value", Integer.valueOf(42),
                simpleFuture.get(2, TimeUnit.SECONDS));

        // 2. Verify that the thread created by the executor has the expected naming pattern
        Future<String> nameFuture = executor.submit(() -> Thread.currentThread().getName());
        String threadName = nameFuture.get(2, TimeUnit.SECONDS);
        assertThat("Thread name should contain the Logback prefix", threadName,
                Matchers.containsString("logback"));

        // 3. Shut down the executor and ensure it terminates cleanly
        executor.shutdown();
        assertTrue("Executor should report being shut down", executor.isShutdown());
        assertTrue("Executor should terminate within the timeout", executor.awaitTermination(5, TimeUnit.SECONDS));
    }
}
