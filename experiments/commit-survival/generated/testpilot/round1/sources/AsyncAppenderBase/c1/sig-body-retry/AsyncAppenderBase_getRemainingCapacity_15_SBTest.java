package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_15_SBTest {

    // Minimal concrete implementation of AsyncAppenderBase for testing purposes.
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the queue behaviour for this test.
        }

        // Use the public doAppend method (inherited from AppenderBase) to fill the queue.
        void enqueue(Object o) {
            // doAppend is final in AppenderBase and will eventually call the protected
            // addToQueue method inside AsyncAppenderBase.
            super.doAppend(o);
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        // Create the appender with a small, deterministic queue size.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(2);   // queue can hold at most 2 elements
        appender.start();           // initialise the internal BlockingQueue

        // Initially the queue is empty, so remaining capacity equals the queue size.
        assertEquals(2, appender.getRemainingCapacity());

        // Add one element and verify the capacity decreases accordingly.
        appender.enqueue(new Object());
        assertEquals(1, appender.getRemainingCapacity());

        // Add a second element – the queue is now full.
        appender.enqueue(new Object());
        assertEquals(0, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
