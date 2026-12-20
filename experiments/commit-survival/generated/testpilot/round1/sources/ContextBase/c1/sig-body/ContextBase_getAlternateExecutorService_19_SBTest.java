package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ContextBase_getAlternateExecutorService_19_SBTest {

    @Test
    public void testGetAlternateExecutorService() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the alternate executor service for the first time
        ExecutorService first = context.getAlternateExecutorService();

        // Assert: the returned executor must be non‑null and not shut down
        assertNotNull("ExecutorService should not be null on first call", first);
        assertFalse("ExecutorService should be active after creation", first.isShutdown());

        // Act: obtain the executor a second time
        ExecutorService second = context.getAlternateExecutorService();

        // Assert: the same instance must be returned (lazy initialization)
        assertSame("Subsequent calls must return the same ExecutorService instance", first, second);

        // Cleanup: shut down the executor to avoid thread leaks in the test environment
        first.shutdownNow();
        assertTrue("ExecutorService should be shut down after cleanup", first.isShutdown());
    }
}
