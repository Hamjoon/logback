package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getNumberOfElementsInQueue_12_SDTest {

    @Test
    public void testGetNumberOfElementsInQueue() {
        // Create a concrete AsyncAppenderBase for Object events
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<>();

        // Initialise the required Logback context before starting the appender.
        // Without a context the internal BlockingQueue is never created,
        // leading to a NullPointerException.
        appender.setContext(new ContextBase());

        // Use a small queue size to keep the test lightweight
        appender.setQueueSize(10);
        // Initialise the appender (creates the internal queue)
        appender.start();

        // Enqueue a known number of elements
        int expectedElements = 3;
        for (int i = 0; i < expectedElements; i++) {
            appender.append(new Object());
        }

        // Verify that the reported size matches the number of enqueued elements
        int actualElements = appender.getNumberOfElementsInQueue();
        assertEquals("Queue should contain the expected number of elements",
                     expectedElements, actualElements);

        // Clean up
        appender.stop();
    }
}
