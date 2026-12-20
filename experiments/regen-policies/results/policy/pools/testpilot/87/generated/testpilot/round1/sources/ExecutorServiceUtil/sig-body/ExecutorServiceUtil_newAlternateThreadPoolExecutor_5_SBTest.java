package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        // Obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull("Executor should not be null", executor);
        assertFalse("Executor should not be shut down initially", executor.isShutdown());

        // Submit a simple task and verify it runs correctly
        Callable<Integer> task = () -> 42;
        Future<Integer> future = executor.submit(task);
        assertEquals("Task should return the expected result", Integer.valueOf(42), future.get(1, TimeUnit.SECONDS));

        // Shut down the executor and verify state changes
        executor.shutdownNow();
        assertTrue("Executor should be shut down after shutdownNow()", executor.isShutdown());

        // After shutdown, submitting a new task should be rejected
        try {
            executor.submit(() -> System.out.println("should not run"));
            fail("Submitting a task after shutdown should throw RejectedExecutionException");
        } catch (RejectedExecutionException expected) {
            // expected exception
        }
    }
}
