package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ContextBase_stop_12_SBTest {

    @Test
    public void testStop() throws Exception {
        // create and start the context
        ContextBase context = new ContextBase();
        context.start();

        // verify that the context reports it is started
        assertTrue("Context should be started after start()", (Boolean) getPrivateField(context, "started"));

        // force lazy creation of the executor services
        ExecutorService executor = context.getExecutorService();
        ScheduledExecutorService scheduledExecutor = context.getScheduledExecutorService();

        assertNotNull("ExecutorService should have been created", executor);
        assertNotNull("ScheduledExecutorService should have been created", scheduledExecutor);

        // now stop the context
        context.stop();

        // the started flag must be cleared
        assertFalse("Context should be stopped after stop()", (Boolean) getPrivateField(context, "started"));

        // both executor services must be shut down
        assertTrue("ExecutorService should be shut down", executor.isShutdown() || executor.isTerminated());
        assertTrue("ScheduledExecutorService should be shut down", scheduledExecutor.isShutdown() || scheduledExecutor.isTerminated());
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
