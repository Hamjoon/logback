package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ArrayBlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_13_SBDTest {

    @Test
    public void testGetNumberOfElementsInQueue() {
        // Create a concrete instance of AsyncAppenderBase with a simple payload type.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {};

        // Initialise the internal queue manually – we do not start the worker thread
        // because we only want to inspect the queue size.
        appender.blockingQueue = new ArrayBlockingQueue<>(10);

        // Mark the appender as started so that append() will accept events.
        appender.started = true;

        // Initially the queue must be empty.
        assertEquals("Queue should be empty before any append", 0, appender.getNumberOfElementsInQueue());

        // Append a few elements.
        appender.append("first");
        appender.append("second");
        appender.append("third");

        // Verify that the reported size matches the number of elements we added.
        assertEquals("Queue size should reflect three appended elements", 3, appender.getNumberOfElementsInQueue());

        // Add more elements and check again.
        appender.append("fourth");
        appender.append("fifth");

        assertEquals("Queue size should now be five", 5, appender.getNumberOfElementsInQueue());
    }
}
