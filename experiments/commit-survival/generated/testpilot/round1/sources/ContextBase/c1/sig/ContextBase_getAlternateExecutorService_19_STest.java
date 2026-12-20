package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import static org.junit.Assert.*;

public class ContextBase_getAlternateExecutorService_19_STest {

    @Test
    public void testGetAlternateExecutorService() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the alternate executor service twice
        ExecutorService exec1 = context.getAlternateExecutorService();
        ExecutorService exec2 = context.getAlternateExecutorService();

        // Assert: the service is created, non‑null and the same instance is returned each time
        assertNotNull("ExecutorService should not be null", exec1);
        assertSame("Subsequent calls should return the same ExecutorService instance", exec1, exec2);
        assertFalse("ExecutorService should be active before context is stopped", exec1.isShutdown());

        // Act: stop the context, which should shut down the alternate executor service
        context.stop();

        // Assert: the executor service is now shut down
        assertTrue("ExecutorService should be shut down after context.stop()", exec1.isShutdown());
    }
}
