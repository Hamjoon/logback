package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@link AsyncAppenderBase#stop()} method.
 */
public class AsyncAppenderBase_stop_4_STest {

    @Test
    public void testStop() throws Exception {
        // Create a concrete AsyncAppenderBase instance for String events
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {};
        asyncAppender.setQueueSize(2);               // small queue to keep the test fast

        // Mock an appender that will receive the flushed events
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("MOCK");
        asyncAppender.addAppender(mockAppender);

        // Start the async appender – this spawns the worker thread
        asyncAppender.start();

        // Verify that the worker thread has been created and is alive
        Thread workerThread = (Thread) getPrivateField(asyncAppender, "workerThread");
        assertNotNull("Worker thread should be created after start()", workerThread);
        assertTrue("Worker thread must be alive after start()", workerThread.isAlive());

        // Enqueue a couple of events; they will be processed by the worker thread
        asyncAppender.doAppend("msg1");
        asyncAppender.doAppend("msg2");

        // Invoke stop – this should interrupt the worker, flush the queue and terminate the thread
        asyncAppender.stop();

        // The mock appender must have received both events (order is not asserted here)
        Mockito.verify(mockAppender, Mockito.times(1)).doAppend("msg1");
        Mockito.verify(mockAppender, Mockito.times(1)).doAppend("msg2");

        // After stop the async appender must report that it is no longer started
        assertFalse("AsyncAppenderBase should not be started after stop()", asyncAppender.isStarted());

        // The worker thread should have terminated; give it a short grace period
        Thread afterStopThread = (Thread) getPrivateField(asyncAppender, "workerThread");
        if (afterStopThread != null && afterStopThread.isAlive()) {
            afterStopThread.join(1000);
        }
        assertTrue("Worker thread must be terminated after stop()", afterStopThread == null || !afterStopThread.isAlive());
    }

    /**
     * Utility to read a private field via reflection, walking the class hierarchy if necessary.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                // Look in superclass
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException(
                "Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
    }
}
