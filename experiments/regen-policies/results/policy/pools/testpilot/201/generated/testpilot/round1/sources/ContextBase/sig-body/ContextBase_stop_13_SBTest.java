package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;

/**
 * Tests for {@link ContextBase#stop()}.
 */
public class ContextBase_stop_13_SBTest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create a ContextBase and start it so that the internal
        // executor service is lazily created.
        ContextBase context = new ContextBase();
        context.start();                     // sets started = true
        context.getExecutorService();        // forces lazy creation of executor

        // Act: stop the context
        context.stop();

        // Assert: the private 'started' flag must be false
        Field startedField = ContextBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        boolean started = (boolean) startedField.get(context);
        assertFalse("Context should be marked as not started after stop()", started);

        // Assert: the internal executor service must be shut down
        Field execField = ContextBase.class.getDeclaredField("executorService");
        execField.setAccessible(true);
        ExecutorService exec = (ExecutorService) execField.get(context);
        assertNotNull("Executor service should have been created", exec);
        assertTrue("Executor service must be shut down after stop()", exec.isShutdown());
    }
}
