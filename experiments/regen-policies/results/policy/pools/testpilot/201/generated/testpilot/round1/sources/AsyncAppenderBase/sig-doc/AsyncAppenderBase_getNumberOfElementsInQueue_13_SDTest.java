package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getNumberOfElementsInQueue_13_SDTest {

    @Test
    public void testGetNumberOfElementsInQueue() {
        // Create a concrete AsyncAppenderBase for String events
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {
            @Override
            protected String buildEvent(Object eventObject) {
                // In this simple test the event is already a String
                return (String) eventObject;
            }
        };

        // Use a small queue size for deterministic behaviour
        appender.setQueueSize(10);
        appender.start();

        // Initially the queue must be empty
        assertEquals("Queue should be empty after start()", 0, appender.getNumberOfElementsInQueue());

        // Append three events – they are enqueued asynchronously
        appender.doAppend("msg1");
        appender.doAppend("msg2");
        appender.doAppend("msg3");

        // The number of elements reported by the accessor must match the enqueued events
        assertEquals("Queue should contain three elements after three appends", 3,
                appender.getNumberOfElementsInQueue());

        // Clean up
        appender.stop();
    }
}
