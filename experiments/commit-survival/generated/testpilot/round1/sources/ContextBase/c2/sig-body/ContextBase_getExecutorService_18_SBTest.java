package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Tests for {@link ContextBase#getExecutorService()}.
 */
public class ContextBase_getExecutorService_18_SBTest {

    @Test
    public void testGetExecutorService() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act – first call
        ExecutorService exec1 = context.getExecutorService();

        // Assert – non‑null and of the expected concrete type
        assertNotNull("ExecutorService should not be null", exec1);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                exec1 instanceof ThreadPoolExecutor);

        // Act – second call
        ExecutorService exec2 = context.getExecutorService();

        // Assert – same instance is returned (singleton semantics)
        assertSame("Subsequent calls must return the same ExecutorService instance", exec1, exec2);

        // Clean‑up – shut down the executor to avoid thread leaks in the test JVM
        exec1.shutdownNow();
    }
}
