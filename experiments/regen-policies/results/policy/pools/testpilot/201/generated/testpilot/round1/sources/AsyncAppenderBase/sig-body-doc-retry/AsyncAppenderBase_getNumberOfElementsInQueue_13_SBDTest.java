package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getNumberOfElementsInQueue_13_SBDTest {

    // Minimal concrete implementation of AsyncAppenderBase for testing purposes.
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No actual appending logic needed for this test.
        }
    }

    @Test
    public void testGetNumberOfElementsInQueue() {
        // Arrange: create and start the appender with a small queue size.
        TestAsyncAppender appender = new TestAsyncAppender();
        // AsyncAppenderBase needs a Context before it can be started.
        appender.setContext(new ContextBase());
        appender.setName("testAsyncAppender");
        appender.setQueueSize(10);
        appender.start();

        try {
            // Initially the queue should be empty.
            assertEquals("Queue should be empty after start", 0, appender.getNumberOfElementsInQueue());

            // Act: enqueue a few events using the public doAppend method.
            appender.doAppend("event-1");
            appender.doAppend("event-2");
            appender.doAppend("event-3");

            // Assert: the reported size should match the number of enqueued events.
            assertEquals("Queue should contain three elements", 3, appender.getNumberOfElementsInQueue());
        } finally {
            // Clean up the background thread to avoid test interference.
            appender.stop();
        }
    }
}
