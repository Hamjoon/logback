package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

public class ContextBase_getAlternateExecutorService_20_SBTest {

    @Test
    public void testGetAlternateExecutorService() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the alternate executor service for the first time
        ExecutorService first = context.getAlternateExecutorService();

        // Assert: the returned executor should not be null
        assertNotNull("First call should return a non‑null ExecutorService", first);
        // And it should be a ThreadPoolExecutor (the concrete type used by ExecutorServiceUtil)
        assertTrue("Executor should be a ThreadPoolExecutor", first instanceof ThreadPoolExecutor);

        // Act: obtain the executor a second time
        ExecutorService second = context.getAlternateExecutorService();

        // Assert: the same instance must be returned (lazy singleton behavior)
        assertSame("Subsequent calls must return the same ExecutorService instance", first, second);

        // Clean up: shut down the executor to avoid thread leaks in the test JVM
        first.shutdownNow();
    }
}
