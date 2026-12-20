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
public class ContextBase_getScheduledExecutorService_20_STest {

    @Test
    public void testGetScheduledExecutorService() throws Exception {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // First call must return a non‑null executor
        ScheduledExecutorService executor = context.getScheduledExecutorService();
        assertNotNull("Executor should not be null on first call", executor);

        // Subsequent calls must return the same instance (cached)
        ScheduledExecutorService executor2 = context.getScheduledExecutorService();
        assertSame("Executor should be cached and identical on subsequent calls", executor, executor2);

        // Verify that the executor can actually run a task
        AtomicBoolean ran = new AtomicBoolean(false);
        executor.schedule(() -> ran.set(true), 100, TimeUnit.MILLISECONDS);
        // Wait a little longer than the schedule delay
        Thread.sleep(300);
        assertTrue("Scheduled task should have been executed", ran.get());

        // Stopping the context should shut down the executor
        context.stop();
        // Allow a moment for shutdown to propagate
        Thread.sleep(100);
        assertTrue("Executor should be shut down after context.stop()", executor.isShutdown() || executor.isTerminated());
    }
}
