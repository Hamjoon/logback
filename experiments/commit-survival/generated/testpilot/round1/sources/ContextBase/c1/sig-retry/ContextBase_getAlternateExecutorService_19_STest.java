package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.After;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ContextBase_getAlternateExecutorService_19_STest {

    private ExecutorService exec1;
    private ExecutorService exec2;

    @Test
    public void testGetAlternateExecutorService() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the alternate executor service twice
        exec1 = context.getAlternateExecutorService();
        exec2 = context.getAlternateExecutorService();

        // Assert: the services are created, non‑null and *different* instances
        assertNotNull("First ExecutorService should not be null", exec1);
        assertNotNull("Second ExecutorService should not be null", exec2);
        assertNotSame("Each call should return a new ExecutorService instance", exec1, exec2);
        assertFalse("First ExecutorService should be active before context is stopped", exec1.isShutdown());
        assertFalse("Second ExecutorService should be active before context is stopped", exec2.isShutdown());

        // Act: stop the context – this does NOT affect alternate executors
        context.stop();

        // Assert: the previously obtained executors are still alive (they are not managed by the context)
        assertFalse("First ExecutorService should still be active after context.stop()", exec1.isShutdown());
        assertFalse("Second ExecutorService should still be active after context.stop()", exec2.isShutdown());
    }

    /**
     * Clean up the executors created during the test to avoid thread‑leak warnings.
     */
    @After
    public void tearDown() throws Exception {
        if (exec1 != null && !exec1.isShutdown()) {
            exec1.shutdownNow();
            exec1.awaitTermination(5, TimeUnit.SECONDS);
        }
        if (exec2 != null && !exec2.isShutdown()) {
            exec2.shutdownNow();
            exec2.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
