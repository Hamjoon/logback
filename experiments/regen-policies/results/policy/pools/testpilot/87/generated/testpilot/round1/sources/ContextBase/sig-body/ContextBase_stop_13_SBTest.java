package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ExecutorService;
import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#stop()}.
 */
public class ContextBase_stop_13_SBTest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create a ContextBase and start it so that the lazy executor
        // service is instantiated.
        ContextBase context = new ContextBase();
        context.start();

        // Force creation of the executor service (lazy initialization).
        ExecutorService exec = context.getExecutorService();
        assertNotNull("Executor service should have been created after start()", exec);

        // Verify that the internal 'started' flag is true before stopping.
        Field startedField = ContextBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        assertTrue("Context should be marked as started", (Boolean) startedField.get(context));

        // Act: stop the context.
        context.stop();

        // Assert: the 'started' flag must be false.
        assertFalse("Context should be marked as stopped", (Boolean) startedField.get(context));

        // Assert: the executor service must be shut down.
        assertTrue("Executor service should be shut down after stop()", exec.isShutdown());
    }
}
