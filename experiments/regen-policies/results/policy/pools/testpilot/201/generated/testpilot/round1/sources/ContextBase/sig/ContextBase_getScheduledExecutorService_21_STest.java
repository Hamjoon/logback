package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link ContextBase#getScheduledExecutorService()}.
 */
public class ContextBase_getScheduledExecutorService_21_STest {

    @Test
    public void testGetScheduledExecutorService() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the ScheduledExecutorService
        ScheduledExecutorService executor1 = context.getScheduledExecutorService();

        // Assert: the service is non‑null
        assertNotNull("ScheduledExecutorService should not be null", executor1);

        // Assert: subsequent calls return the same instance (singleton per ContextBase)
        ScheduledExecutorService executor2 = context.getScheduledExecutorService();
        assertSame("Subsequent calls must return the same executor instance", executor1, executor2);

        // Verify that the executor can actually run a task
        AtomicBoolean taskRan = new AtomicBoolean(false);
        executor1.schedule(() -> taskRan.set(true), 100, TimeUnit.MILLISECONDS);

        // Give the task enough time to execute
        Thread.sleep(300);

        assertTrue("Scheduled task should have been executed", taskRan.get());

        // Clean‑up: shut down the executor to avoid thread leaks in the test suite
        executor1.shutdownNow();
        assertTrue("Executor should be shut down after shutdownNow()", executor1.isShutdown());
    }
}
