package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_16_SBTest {

    @Test
    public void testGetRemainingCapacity() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op: we only care about queue capacity, not actual logging
            }
        };

        // AsyncAppenderBase needs a Context before it can be started
        appender.setContext(new ContextBase());

        // Use a small queue size so the test is easy to reason about
        appender.setQueueSize(4);
        appender.start(); // initializes the internal BlockingQueue

        // Initially the queue is empty, so remaining capacity equals the queue size
        assertEquals(4, appender.getRemainingCapacity());

        // Add two events to the queue
        appender.doAppend("event1");
        appender.doAppend("event2");

        // Two slots are now occupied, so remaining capacity should be 2
        assertEquals(2, appender.getRemainingCapacity());

        // Clean up
        appender.stop();
    }
}
