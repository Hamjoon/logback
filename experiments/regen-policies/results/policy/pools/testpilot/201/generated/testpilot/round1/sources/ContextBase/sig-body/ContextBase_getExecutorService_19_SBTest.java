package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import static org.junit.Assert.*;

public class ContextBase_getExecutorService_19_SBTest {

    @Test
    public void testGetExecutorService() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act – first call should lazily create the executor
        ExecutorService exec1 = context.getExecutorService();

        // Assert – executor is created, non‑null and of the expected type
        assertNotNull("ExecutorService should not be null after first call", exec1);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                exec1 instanceof ThreadPoolExecutor);
        assertFalse("Newly created executor should not be shut down", exec1.isShutdown());

        // Act – second call should return the same instance (no new creation)
        ExecutorService exec2 = context.getExecutorService();

        // Assert – both references point to the same object
        assertSame("Subsequent calls must return the same ExecutorService instance", exec1, exec2);

        // Clean‑up to avoid thread‑leak in the test environment
        exec1.shutdownNow();

        // Even after shutdown, the ContextBase should still return the same instance
        ExecutorService exec3 = context.getExecutorService();
        assertSame("ExecutorService instance should remain the same after shutdown", exec1, exec3);
    }
}
