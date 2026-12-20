package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_16_STest {

    /**
     * Concrete AsyncAppenderBase implementation that does not process queued events.
     * Overriding {@code run()} prevents the internal worker thread from draining the queue,
     * allowing us to observe the queue size deterministically.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {

        @Override
        protected void subAppend(String eventObject) {
            // No‑op – we only care about the queue state.
        }

        @Override
        public void run() {
            // Keep the thread alive without consuming the queue.
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(1000L);
                }
            } catch (InterruptedException ignored) {
                // Exit when interrupted.
            }
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        // Create an appender with a small, known queue size.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(4);
        appender.start();

        // Initially the queue is empty, so remaining capacity equals the queue size.
        assertEquals(4, appender.getRemainingCapacity());

        // Add two events and verify the capacity decreases accordingly.
        appender.doAppend("event1");
        assertEquals(3, appender.getRemainingCapacity());

        appender.doAppend("event2");
        assertEquals(2, appender.getRemainingCapacity());

        // Fill the queue completely.
        appender.doAppend("event3");
        appender.doAppend("event4");
        assertEquals(0, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
