package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ScheduledExecutorService;
import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#getScheduledExecutorService()}.
 */
public class ContextBase_getScheduledExecutorService_20_SBTest {

    /**
     * Verifies that the scheduled executor service is lazily created,
     * never {@code null}, and the same instance is returned on subsequent calls.
     */
    @Test
    public void testGetScheduledExecutorService() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();

        // The internal field should be null before first access (reflectively check)
        Field field = ContextBase.class.getDeclaredField("scheduledExecutorService");
        field.setAccessible(true);
        assertNull("scheduledExecutorService should be null before first call", field.get(context));

        // Act – first call creates the executor
        ScheduledExecutorService exec1 = context.getScheduledExecutorService();

        // Assert – not null and of the correct type
        assertNotNull("First call should return a non‑null ScheduledExecutorService", exec1);
        assertTrue("Returned object should be a ScheduledExecutorService",
                exec1 instanceof ScheduledExecutorService);

        // The internal field must now hold the created instance
        assertSame("Internal field should now reference the created executor",
                exec1, field.get(context));

        // Act – second call should return the same instance
        ScheduledExecutorService exec2 = context.getScheduledExecutorService();

        // Assert – same instance is returned
        assertSame("Subsequent calls must return the same ScheduledExecutorService instance", exec1, exec2);

        // Clean up – shut down the executor to avoid thread leakage in the test run
        exec1.shutdownNow();
    }
}
