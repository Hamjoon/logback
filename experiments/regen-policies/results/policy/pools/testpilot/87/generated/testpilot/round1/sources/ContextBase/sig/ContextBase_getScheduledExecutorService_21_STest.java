package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ContextBase_getScheduledExecutorService_21_STest {

    @Test
    public void testGetScheduledExecutorService() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the ScheduledExecutorService
        ScheduledExecutorService executor = context.getScheduledExecutorService();

        // Assert: the executor must be non‑null and the same instance on repeated calls
        assertNotNull("ScheduledExecutorService should not be null", executor);
        assertSame("Subsequent calls must return the same executor instance",
                executor, context.getScheduledExecutorService());

        // Additional behaviour: schedule a simple task and verify it runs
        CountDownLatch latch = new CountDownLatch(1);
        executor.schedule(latch::countDown, 10, TimeUnit.MILLISECONDS);

        // Wait a reasonable time for the task to execute
        boolean completed = latch.await(500, TimeUnit.MILLISECONDS);
        assertTrue("Scheduled task should have executed within timeout", completed);

        // Clean‑up: shut down the executor to avoid thread leaks in the test JVM
        executor.shutdownNow();
        // Ensure termination (optional, but good practice)
        executor.awaitTermination(1, TimeUnit.SECONDS);
    }
}
