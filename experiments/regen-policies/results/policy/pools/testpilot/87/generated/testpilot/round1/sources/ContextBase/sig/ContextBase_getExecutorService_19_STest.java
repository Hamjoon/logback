package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class ContextBase_getExecutorService_19_STest {

    @Test
    public void testGetExecutorService() throws InterruptedException, ExecutionException {
        // Arrange: create a ContextBase and give it a distinct name
        ContextBase context = new ContextBase();
        String contextName = "testContext-123";
        context.setName(contextName);

        // Act: obtain the executor service twice
        ExecutorService exec1 = context.getExecutorService();
        ExecutorService exec2 = context.getExecutorService();

        // Assert: the executor service is created, not null and the same instance is returned
        assertNotNull("ExecutorService should not be null", exec1);
        assertSame("Subsequent calls must return the same ExecutorService instance", exec1, exec2);

        // Further assert: the thread created by the executor should contain the context name
        Callable<String> task = Thread::getName;
        Future<String> future = exec1.submit(task);
        String threadName = future.get(); // may throw ExecutionException / InterruptedException

        assertTrue("Thread name should contain the context name",
                threadName.contains(contextName));

        // Clean‑up: shut down the executor to avoid thread leaks in the test JVM
        exec1.shutdownNow();
    }
}
