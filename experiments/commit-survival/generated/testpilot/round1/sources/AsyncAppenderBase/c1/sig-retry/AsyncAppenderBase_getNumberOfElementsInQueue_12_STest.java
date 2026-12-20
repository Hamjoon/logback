package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_12_STest {

    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // Create a concrete instance of the generic AsyncAppenderBase.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {};

        // Prepare a queue manually – we do not start the appender to avoid the
        // background worker thread from consuming elements.
        BlockingQueue<Object> testQueue = new LinkedBlockingQueue<>(10);

        // Find the (private) BlockingQueue field inside AsyncAppenderBase.
        Field queueField = null;
        for (Field f : AsyncAppenderBase.class.getDeclaredFields()) {
            if (BlockingQueue.class.isAssignableFrom(f.getType())) {
                queueField = f;
                break;
            }
        }
        assertNotNull("BlockingQueue field not found in AsyncAppenderBase", queueField);
        queueField.setAccessible(true);
        queueField.set(appender, testQueue);

        // Initially the queue is empty.
        assertEquals(0, appender.getNumberOfElementsInQueue());

        // Add three elements directly to the queue.
        testQueue.offer(new Object());
        testQueue.offer(new Object());
        testQueue.offer(new Object());

        // The accessor should report the correct size.
        assertEquals(3, appender.getNumberOfElementsInQueue());

        // Remove one element and verify the size updates accordingly.
        testQueue.poll();
        assertEquals(2, appender.getNumberOfElementsInQueue());
    }
}
