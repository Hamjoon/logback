package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class ExecutorServiceUtil_newExecutorService_2_SBTest {

    @Test
    public void testNewExecutorService() {
        // Obtain the executor service from the utility class
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();

        // Basic sanity checks
        assertNotNull("ExecutorService should not be null", executor);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        // Verify that a submitted task actually runs
        AtomicBoolean ran = new AtomicBoolean(false);
        Future<?> future = executor.submit(() -> ran.set(true));

        try {
            // Wait a short time for the task to complete
            future.get(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Test was interrupted");
        } catch (ExecutionException e) {
            fail("Task threw an exception: " + e.getCause());
        } catch (TimeoutException e) {
            fail("Task did not complete in time");
        }

        assertTrue("Submitted task should have been executed", ran.get());

        // Shut down the executor and verify the state
        executor.shutdownNow();
        assertTrue("ExecutorService should be shut down after shutdownNow()", executor.isShutdown());
    }
}
