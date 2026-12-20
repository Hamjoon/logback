package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ContextBase_getAlternateExecutorService_20_STest {

    @Test
    public void testGetAlternateExecutorService() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the alternate executor service twice
        ExecutorService firstCall = context.getAlternateExecutorService();
        ExecutorService secondCall = context.getAlternateExecutorService();

        // Assert: the service is created lazily and the same instance is returned on subsequent calls
        assertNotNull("The alternate executor service should not be null", firstCall);
        assertSame("Subsequent calls must return the same ExecutorService instance", firstCall, secondCall);

        // Clean‑up: shut down the executor to avoid thread leaks in the test JVM
        firstCall.shutdownNow();
    }
}
