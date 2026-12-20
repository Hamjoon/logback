package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_16_SBDTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise {@code getRemainingCapacity()}.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No real appending – we only need the queue behaviour.
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        // Create an appender with a tiny queue so the capacity changes are easy to observe.
        TestAsyncAppender appender = new TestAsyncAppender();

        // AsyncAppenderBase needs a Context before it can be started.
        appender.setContext(new ContextBase());

        appender.setQueueSize(2);   // queue can hold at most 2 events
        appender.start();           // creates the internal BlockingQueue

        // Initially the queue is empty, therefore the remaining capacity equals the queue size.
        assertEquals("Initial remaining capacity should be equal to queueSize",
                     2, appender.getRemainingCapacity());

        // Add a single event – capacity should drop by one.
        appender.doAppend(new Object());
        assertEquals("Remaining capacity after one event",
                     1, appender.getRemainingCapacity());

        // Add a second event – the queue becomes full, remaining capacity is zero.
        appender.doAppend(new Object());
        assertEquals("Remaining capacity after filling the queue",
                     0, appender.getRemainingCapacity());

        // Clean up
        appender.stop();
    }
}
