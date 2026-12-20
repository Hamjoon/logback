package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ExecutorService;

/**
 * Tests for {@link ContextBase#getExecutorService()}.
 */
public class ContextBase_getExecutorService_19_STest {

    @Test
    public void testGetExecutorService() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act
        ExecutorService exec1 = context.getExecutorService();

        // Assert – a non‑null executor is returned
        assertNotNull("ExecutorService should not be null", exec1);
        // Assert – subsequent calls return the same instance (cached)
        ExecutorService exec2 = context.getExecutorService();
        assertSame("Subsequent calls must return the same ExecutorService instance", exec1, exec2);
        // Assert – the executor is not shut down immediately after creation
        assertFalse("ExecutorService should be active (not shut down)", exec1.isShutdown());

        // Clean‑up: shut down the executor to avoid thread leaks in the test JVM
        exec1.shutdownNow();
    }
}
