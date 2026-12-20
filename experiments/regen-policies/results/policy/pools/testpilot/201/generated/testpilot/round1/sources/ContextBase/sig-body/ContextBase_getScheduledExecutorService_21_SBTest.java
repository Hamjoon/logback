package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ContextBase_getScheduledExecutorService_21_SBTest {

    @Test
    public void testGetScheduledExecutorService() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act – first call
        ScheduledExecutorService executor1 = context.getScheduledExecutorService();

        // Assert – non‑null on first call
        assertNotNull("The ScheduledExecutorService should not be null", executor1);

        // Act – second call
        ScheduledExecutorService executor2 = context.getScheduledExecutorService();

        // Assert – same instance is returned on subsequent calls
        assertSame("Subsequent calls must return the same ScheduledExecutorService instance",
                executor1, executor2);

        // Cleanup – shut down the executor to avoid thread leakage in the test JVM
        executor1.shutdownNow();
    }
}
