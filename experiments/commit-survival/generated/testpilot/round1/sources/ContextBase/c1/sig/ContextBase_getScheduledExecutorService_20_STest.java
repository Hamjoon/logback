package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.concurrent.ScheduledExecutorService;
import static org.junit.Assert.*;

public class ContextBase_getScheduledExecutorService_20_STest {

    @Test
    public void testGetScheduledExecutorService() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // First call should create and return a non‑null executor
        ScheduledExecutorService executor1 = context.getScheduledExecutorService();
        assertNotNull("The ScheduledExecutorService should not be null on first call", executor1);

        // Subsequent calls must return the same instance (lazy‑initialisation)
        ScheduledExecutorService executor2 = context.getScheduledExecutorService();
        assertSame("Subsequent calls must return the same ScheduledExecutorService instance",
                executor1, executor2);

        // Stopping the context should shut down the executor
        context.stop();
        assertTrue("Executor should be shut down after context.stop()", executor1.isShutdown()
                || executor1.isTerminated());
    }
}
