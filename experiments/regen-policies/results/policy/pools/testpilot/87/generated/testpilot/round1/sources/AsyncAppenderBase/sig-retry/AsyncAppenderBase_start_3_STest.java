package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Tests the {@code start()} method of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_start_3_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that
     * simply discards the received events.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // no‑op – we only care about the start/stop lifecycle
        }
    }

    /**
     * Verifies that {@code start()}:
     * <ul>
     *   <li>marks the appender as started,</li>
     *   <li>creates a non‑null queue with the configured capacity,</li>
     *   <li>spawns a worker thread that is alive after start,</li>
     *   <li>and that the worker thread terminates after {@code stop()}.</li>
     * </ul>
     */
    @Test
    public void testStart() throws Exception {
        // arrange
        TestAsyncAppender appender = new TestAsyncAppender();
        // AsyncAppenderBase (via AppenderBase) requires a name and a context before it can start
        appender.setName("testAsyncAppender");
        appender.setContext(new ContextBase());
        appender.setQueueSize(2);               // small queue to make the test deterministic
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // act
        appender.start();

        // assert – appender is started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // assert – queue is created and has the expected capacity
        BlockingQueue<?> queue = (BlockingQueue<?>) getDeclaredField(AsyncAppenderBase.class, appender, "queue");
        assertNotNull("Queue must be non‑null after start()", queue);
        // capacity = remaining + size (queue may be empty)
        int capacity = queue.remainingCapacity() + queue.size();
        assertEquals("Queue capacity must match the configured size", 2, capacity);

        // assert – worker thread is created and alive
        Thread worker = (Thread) getDeclaredField(AsyncAppenderBase.class, appender, "worker");
        assertNotNull("Worker thread must be non‑null after start()", worker);
        assertTrue("Worker thread must be alive after start()", worker.isAlive());

        // clean‑up
        appender.stop();

        // after stop the worker thread should have terminated
        assertFalse("Worker thread must be terminated after stop()", worker.isAlive());
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    /**
     * Utility to read a private field via reflection.
     *
     * @param declaringClass the class that declares the field
     * @param target the instance from which to read the field
     * @param name the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getDeclaredField(Class<?> declaringClass, Object target, String name) throws Exception {
        Field field = declaringClass.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
