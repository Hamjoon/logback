package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ContextBase_getScheduledExecutorService_21_SBTest {

    @Test
    public void testGetScheduledExecutorService() {
        ContextBase context = new ContextBase();

        // First call should create a non‑null ScheduledExecutorService
        ScheduledExecutorService exec1 = context.getScheduledExecutorService();
        assertNotNull("The ScheduledExecutorService should not be null on first call", exec1);
        assertTrue("The returned object must be a ScheduledExecutorService",
                exec1 instanceof ScheduledExecutorService);

        // Subsequent calls must return the same instance (cached)
        ScheduledExecutorService exec2 = context.getScheduledExecutorService();
        assertSame("Subsequent calls must return the same ScheduledExecutorService instance", exec1, exec2);

        // Clean up to avoid thread‑leak in the test environment
        exec1.shutdownNow();
    }
}
