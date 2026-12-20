package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_15_SDTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise {@code getRemainingCapacity()}.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // Use the superclass implementation which enqueues the event.
            super.append(eventObject);
        }

        @Override
        protected void appendLoopOnAppenders(Object eventObject) {
            // No real appender – we only need the queue behaviour for the test.
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        // Create an appender with a small, known queue size.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(5);
        appender.start();

        // Initially the queue is empty, so remaining capacity must equal the size.
        assertEquals("Remaining capacity should be equal to the queue size when empty",
                5, appender.getRemainingCapacity());

        // Enqueue two events.
        appender.append(new Object());
        appender.append(new Object());

        // After adding two events, the remaining capacity should be size‑2.
        assertEquals("Remaining capacity should decrease as events are queued",
                3, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
