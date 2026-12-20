package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#start()}.
 */
public class AsyncAppenderBase_start_3_STest {

    @Test
    public void testStart() throws Exception {
        // Create a concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op – we are only interested in the start() behaviour
            }
        };

        // Configure a small queue to keep the test fast
        asyncAppender.setQueueSize(2);
        asyncAppender.setDiscardingThreshold(0);
        asyncAppender.setMaxFlushTime(100); // setMaxFlushTime expects an int, not a long

        // First start
        asyncAppender.start();

        // The appender must report that it is started
        assertTrue("Appender should be started", asyncAppender.isStarted());

        // Give the worker a moment to become alive
        Thread.sleep(100);

        // Access the private worker thread via reflection
        Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
        workerField.setAccessible(true);
        Thread workerThread = (Thread) workerField.get(asyncAppender);
        assertNotNull("Worker thread should have been created", workerThread);
        assertTrue("Worker thread should be alive after start()", workerThread.isAlive());

        // Access the private queue via reflection
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object queueObj = queueField.get(asyncAppender);
        assertNotNull("Queue should have been created", queueObj);
        assertTrue("Queue should be a BlockingQueue", queueObj instanceof BlockingQueue);

        // Remember the worker instance and invoke start() again – it should be a no‑op
        Thread workerBefore = workerThread;
        asyncAppender.start(); // second call, should not replace the worker

        Thread workerAfter = (Thread) workerField.get(asyncAppender);
        assertSame("Worker thread instance must remain the same after a second start()", workerBefore, workerAfter);

        // Clean up
        asyncAppender.stop();
        // Give the worker a moment to terminate
        Thread.sleep(100);
        assertFalse("Worker thread should be terminated after stop()", workerThread.isAlive());
    }
}
