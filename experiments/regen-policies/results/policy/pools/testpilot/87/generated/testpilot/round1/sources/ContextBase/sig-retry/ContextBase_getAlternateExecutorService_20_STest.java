package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ContextBase_getAlternateExecutorService_20_STest {

    @Test
    public void testGetAlternateExecutorService() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // The context must be started before the alternate executor can be shut down
        context.start();

        // First call should create a non‑null executor
        ExecutorService exec1 = context.getAlternateExecutorService();
        assertNotNull("First call to getAlternateExecutorService() returned null", exec1);
        assertFalse("Executor should not be shut down immediately after creation", exec1.isShutdown());

        // Subsequent calls must return the same instance (cached)
        ExecutorService exec2 = context.getAlternateExecutorService();
        assertSame("Subsequent calls must return the same ExecutorService instance", exec1, exec2);

        // Stopping the context should shut down the alternate executor
        context.stop();
        assertTrue("Executor should be shut down after context.stop()", exec1.isShutdown());
    }
}
