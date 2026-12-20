package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;

/**
 * Tests for {@link ContextBase#getScheduledExecutorService()}.
 */
public class ContextBase_getScheduledExecutorService_20_SBTest {

    @Test
    public void testGetScheduledExecutorService() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act
        ScheduledExecutorService executor1 = context.getScheduledExecutorService();
        ScheduledExecutorService executor2 = context.getScheduledExecutorService();

        // Assert
        assertNotNull("The ScheduledExecutorService should not be null", executor1);
        assertSame("Subsequent calls must return the same instance", executor1, executor2);
        assertTrue("The executor should be a ScheduledThreadPoolExecutor",
                executor1 instanceof ScheduledThreadPoolExecutor);

        // Clean‑up to avoid thread leakage in the test run
        executor1.shutdownNow();
    }
}
