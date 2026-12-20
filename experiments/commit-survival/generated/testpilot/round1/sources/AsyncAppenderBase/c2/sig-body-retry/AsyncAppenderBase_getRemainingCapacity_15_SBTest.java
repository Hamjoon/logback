package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_15_SBTest {

    // Simple concrete subclass of AsyncAppenderBase for testing purposes.
    private static class StringAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we only care about the queue behaviour, not about actual appending.
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        // Create the appender with a tiny queue so we can observe capacity changes clearly.
        StringAsyncAppender appender = new StringAsyncAppender();

        // AsyncAppenderBase needs a Context (and a name) before it can be started.
        appender.setContext(new ContextBase());
        appender.setName("testAppender");

        appender.setQueueSize(2);   // queue can hold at most 2 events
        appender.start();           // initializes the internal BlockingQueue

        // Initially the queue is empty, so remaining capacity should equal the queue size.
        assertEquals("Initial remaining capacity should be 2", 2, appender.getRemainingCapacity());

        // Add one event – capacity should drop by one.
        appender.doAppend("first");
        assertEquals("Remaining capacity after one event should be 1", 1, appender.getRemainingCapacity());

        // Add a second event – capacity should be zero (queue full).
        appender.doAppend("second");
        assertEquals("Remaining capacity after two events should be 0", 0, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
