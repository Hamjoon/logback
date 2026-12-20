package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

import static org.junit.Assert.*;

public class ContextBase_getExecutorService_18_SBTest {

    @Test
    public void testGetExecutorService() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the executor service for the first time
        ExecutorService exec1 = context.getExecutorService();

        // Assert: it should not be null and must be a ThreadPoolExecutor
        assertNotNull("First call to getExecutorService() returned null", exec1);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                exec1 instanceof ThreadPoolExecutor);

        // Act: obtain the executor service a second time
        ExecutorService exec2 = context.getExecutorService();

        // Assert: the same instance must be returned (singleton semantics)
        assertSame("Subsequent calls to getExecutorService() must return the same instance",
                exec1, exec2);

        // Cleanup: shut down the executor to avoid thread leakage in the test environment
        exec1.shutdownNow();
    }
}
