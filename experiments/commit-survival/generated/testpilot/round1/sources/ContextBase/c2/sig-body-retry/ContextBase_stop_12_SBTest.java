package ch.qos.logback.core;

import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ContextBase_stop_12_SBTest {

    /**
     * Simple concrete subclass of {@link ContextBase}. No method overrides are required;
     * we rely on the public {@code isStarted()} method inherited from {@link ContextBase}
     * (via the {@link LifeCycle} interface) to verify the started flag.
     */
    private static class TestContext extends ContextBase {
        // No additional code – we only need a concrete class to instantiate.
    }

    @Test
    public void testStop() {
        // Arrange: create a context and start it so that the {@code started} flag is true.
        TestContext context = new TestContext();
        context.start();

        // Force lazy creation of the executor services.
        ExecutorService exec = context.getExecutorService();
        ScheduledExecutorService sched = context.getScheduledExecutorService();

        // Pre‑condition checks: the services must be alive and the context must be started.
        assertFalse("ExecutorService should not be shut down before stop()", exec.isShutdown());
        assertFalse("ScheduledExecutorService should not be shut down before stop()", sched.isShutdown());
        assertTrue("Context should be started before stop()", context.isStarted());

        // Act: stop the context.
        context.stop();

        // Assert: the started flag is cleared.
        assertFalse("Context should not be started after stop()", context.isStarted());

        // The executor services must have been shut down by stopExecutorServices().
        assertTrue("ExecutorService should be shut down after stop()", exec.isShutdown());
        assertTrue("ScheduledExecutorService should be shut down after stop()", sched.isShutdown());

        // Additionally, the internal references should have been cleared (nullified).
        // This is verified indirectly: a new call to getExecutorService() yields a fresh instance.
        ExecutorService newExec = context.getExecutorService();
        assertNotSame("A new ExecutorService instance should be created after stop()", exec, newExec);
        assertFalse("New ExecutorService should be active", newExec.isShutdown());
    }
}
