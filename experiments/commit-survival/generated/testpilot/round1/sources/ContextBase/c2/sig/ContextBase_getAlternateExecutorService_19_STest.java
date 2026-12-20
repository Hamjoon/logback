package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link ContextBase#getAlternateExecutorService()}.
 */
public class ContextBase_getAlternateExecutorService_19_STest {

    @Test
    public void testGetAlternateExecutorService() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();

        // Act – first call creates the executor
        ExecutorService exec1 = context.getAlternateExecutorService();

        // Assert – executor is created and not null
        assertNotNull("ExecutorService should not be null on first call", exec1);

        // Act – second call should return the same instance
        ExecutorService exec2 = context.getAlternateExecutorService();

        // Assert – same instance is returned
        assertSame("Subsequent calls must return the same ExecutorService instance", exec1, exec2);

        // Verify that tasks run on a thread whose name contains the expected prefix
        AtomicReference<String> threadName = new AtomicReference<>();
        Future<?> future = exec1.submit(() -> threadName.set(Thread.currentThread().getName()));
        future.get(5, TimeUnit.SECONDS); // wait for task completion

        assertThat("Thread name should contain the ContextBase alternate executor prefix",
                threadName.get(), Matchers.containsString("ContextBase-AlternateExecutorService"));

        // Clean‑up – shut down the executor to avoid thread leaks in the test JVM
        exec1.shutdownNow();
    }
}
