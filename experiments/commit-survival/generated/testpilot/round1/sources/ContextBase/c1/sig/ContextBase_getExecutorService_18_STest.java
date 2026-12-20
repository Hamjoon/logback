package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * Tests for {@link ContextBase#getExecutorService()}.
 */
public class ContextBase_getExecutorService_18_STest {

    @Test
    public void testGetExecutorService() throws Exception {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // First call should create and return a non‑null executor
        ExecutorService es1 = context.getExecutorService();
        assertNotNull("ExecutorService should not be null on first call", es1);

        // Subsequent calls must return the same instance (singleton semantics)
        ExecutorService es2 = context.getExecutorService();
        assertSame("ExecutorService should be the same instance on subsequent calls", es1, es2);

        // Verify that the executor can actually run a task
        Future<String> future = es1.submit(() -> "ok");
        assertEquals("Task submitted to the executor should return the expected result", "ok", future.get());

        // Clean up: stop the context which shuts down the executor
        context.stop();

        // After stopping, the executor should be shut down (or terminated)
        assertTrue("ExecutorService should be shut down after context.stop()", es1.isShutdown() || es1.isTerminated());
    }
}
