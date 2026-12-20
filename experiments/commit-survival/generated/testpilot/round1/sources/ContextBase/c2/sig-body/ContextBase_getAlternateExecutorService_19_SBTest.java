package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

public class ContextBase_getAlternateExecutorService_19_SBTest {

    @Test
    public void testGetAlternateExecutorService() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act: first call should create the executor
        ExecutorService first = context.getAlternateExecutorService();

        // Assert: executor is created and of expected type
        assertNotNull("ExecutorService should not be null on first call", first);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                first instanceof ThreadPoolExecutor);

        // Act: second call should return the same instance (lazy init)
        ExecutorService second = context.getAlternateExecutorService();

        // Assert: same instance is returned
        assertSame("Subsequent calls must return the same ExecutorService instance", first, second);

        // Cleanup: shut down the executor to avoid thread leaks in the test JVM
        first.shutdownNow();
    }
}
