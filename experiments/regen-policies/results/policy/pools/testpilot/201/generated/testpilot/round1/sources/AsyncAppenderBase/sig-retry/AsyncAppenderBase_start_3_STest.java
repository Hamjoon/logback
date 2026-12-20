package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Tests the {@link AsyncAppenderBase#start()} method.
 */
public class AsyncAppenderBase_start_3_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} for testing.
     */
    private static class StringAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for this test
        }
    }

    /**
     * Helper that returns the {@code BlockingQueue} field of {@link AsyncAppenderBase}
     * regardless of its actual name (it may be called {@code queue} or something
     * else in different Logback versions).
     */
    private static Field getQueueField() throws NoSuchFieldException {
        for (Field f : AsyncAppenderBase.class.getDeclaredFields()) {
            if (BlockingQueue.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("BlockingQueue field not found in AsyncAppenderBase");
    }

    /**
     * Helper that returns the {@code Thread} field that holds the worker thread.
     */
    private static Field getWorkerField() throws NoSuchFieldException {
        for (Field f : AsyncAppenderBase.class.getDeclaredFields()) {
            if (Thread.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("Thread (worker) field not found in AsyncAppenderBase");
    }

    @Test
    public void testStart() throws Exception {
        // Create the appender and configure a small queue size so the expected
        // discarding threshold is easy to calculate.
        StringAsyncAppender appender = new StringAsyncAppender();
        appender.setQueueSize(10);          // default discardingThreshold = 0

        // Obtain reflective handles to the internal fields.
        Field queueField = getQueueField();
        Field discardingField = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        discardingField.setAccessible(true);
        Field workerField = getWorkerField();

        // Ensure the internal fields are in their default state before start()
        assertNull("queue should be null before start()", queueField.get(appender));
        assertEquals("discardingThreshold should be 0 before start()", 0,
                discardingField.getInt(appender));

        // Invoke start()
        appender.start();

        // Verify that the appender reports being started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Verify that a queue has been created
        Object queue = queueField.get(appender);
        assertNotNull("queue should be instantiated after start()", queue);

        // Verify that discardingThreshold has been set to queueSize/5 (10/5 = 2)
        int discardingThreshold = discardingField.getInt(appender);
        assertEquals("discardingThreshold should be queueSize/5 after start()", 2,
                discardingThreshold);

        // Verify that the worker thread has been created and is alive
        Thread worker = (Thread) workerField.get(appender);
        assertNotNull("worker thread should be created after start()", worker);
        assertTrue("worker thread should be alive after start()", worker.isAlive());

        // Clean up – stop the appender so the worker thread terminates
        appender.stop();

        // After stop the worker thread should no longer be alive
        assertFalse("worker thread should stop after appender.stop()", worker.isAlive());
    }
}
