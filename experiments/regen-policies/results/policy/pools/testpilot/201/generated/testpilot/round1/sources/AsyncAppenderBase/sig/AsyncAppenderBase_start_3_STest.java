package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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

    @Test
    public void testStart() throws Exception {
        // Create the appender and configure a small queue size so the expected
        // discarding threshold is easy to calculate.
        StringAsyncAppender appender = new StringAsyncAppender();
        appender.setQueueSize(10);          // default discardingThreshold = 0
        // Ensure the internal fields are in their default state before start()
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        assertNull("queue should be null before start()", queueField.get(appender));

        Field discardingField = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        discardingField.setAccessible(true);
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
        Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
        workerField.setAccessible(true);
        Thread worker = (Thread) workerField.get(appender);
        assertNotNull("worker thread should be created after start()", worker);
        assertTrue("worker thread should be alive after start()", worker.isAlive());

        // Clean up – stop the appender so the worker thread terminates
        appender.stop();
        // After stop the worker thread should no longer be alive
        assertFalse("worker thread should stop after appender.stop()", worker.isAlive());
    }
}
