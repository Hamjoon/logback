package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;

import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ContextBase_getAlternateExecutorService_20_SBTest {

    @Test
    public void testGetAlternateExecutorService() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: first call should lazily create the executor
        ExecutorService first = context.getAlternateExecutorService();

        // Assert: the returned executor must not be null
        assertNotNull("First call should return a non‑null ExecutorService", first);

        // Act: second call should return the same instance (cached)
        ExecutorService second = context.getAlternateExecutorService();

        // Assert: both references must be identical
        assertSame("Subsequent calls must return the same ExecutorService instance", first, second);

        // Clean‑up: shut down the executor to avoid thread leaks in the test JVM
        first.shutdownNow();
        // Verify that shutdown was initiated (optional, defensive)
        assertTrue("ExecutorService should be shut down after shutdownNow()", first.isShutdown());
    }
}
