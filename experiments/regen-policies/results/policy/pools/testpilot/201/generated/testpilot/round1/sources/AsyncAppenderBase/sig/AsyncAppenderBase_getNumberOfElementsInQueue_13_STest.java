package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getNumberOfElementsInQueue_13_STest {

    // Concrete subclass exposing a way to enqueue events for testing
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in the queue behaviour
        }

        /** Helper to add an element to the internal queue. */
        public void enqueue(String event) {
            addToQueue(event);
        }
    }

    @Test
    public void testGetNumberOfElementsInQueue() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Initialise the appender (creates the internal queue)
        appender.start();

        // Initially the queue should be empty
        assertEquals("Queue should be empty after start()", 0, appender.getNumberOfElementsInQueue());

        // Add a few elements
        appender.enqueue("first");
        appender.enqueue("second");
        appender.enqueue("third");

        // Verify the reported size matches the number of enqueued elements
        assertEquals("Queue size should reflect enqueued elements", 3, appender.getNumberOfElementsInQueue());

        // Clean up
        appender.stop();
    }
}
