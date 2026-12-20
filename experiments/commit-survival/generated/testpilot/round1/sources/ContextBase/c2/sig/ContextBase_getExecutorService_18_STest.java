package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ContextBase_getExecutorService_18_STest {

    @Test
    public void testGetExecutorService() throws Exception {
        // create a fresh ContextBase
        ContextBase context = new ContextBase();

        // first call must create a non‑null executor service
        ExecutorService es1 = context.getExecutorService();
        assertNotNull("ExecutorService should not be null on first call", es1);
        assertFalse("ExecutorService should be active after creation", es1.isShutdown());

        // second call must return the same instance (lazy‑initialisation, singleton)
        ExecutorService es2 = context.getExecutorService();
        assertSame("Subsequent calls must return the same ExecutorService instance", es1, es2);

        // the executor must actually execute a submitted task
        final boolean[] ran = {false};
        es1.submit(() -> ran[0] = true);
        // give the thread pool a moment to run the task
        TimeUnit.MILLISECONDS.sleep(200);
        assertTrue("Submitted task should have been executed", ran[0]);

        // stop the context – this should shut down the executor service
        context.stop();
        // allow a brief moment for shutdown to propagate
        TimeUnit.MILLISECONDS.sleep(100);
        assertTrue("ExecutorService should be shut down after context.stop()", es1.isShutdown() || es1.isTerminated());
    }
}
