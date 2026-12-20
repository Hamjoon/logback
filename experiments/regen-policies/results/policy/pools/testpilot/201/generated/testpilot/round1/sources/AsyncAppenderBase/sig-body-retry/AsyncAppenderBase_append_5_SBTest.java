package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_append_5_SBTest {

    // A concrete subclass that lets us observe the protected behaviour.
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        boolean preprocessCalled = false;
        boolean putCalled = false;
        boolean queueBelowDiscarding = false;
        boolean discardable = false;

        @Override
        public boolean isQueueBelowDiscardingThreshold() {
            // make the visibility match the superclass (public)
            return queueBelowDiscarding;
        }

        @Override
        protected boolean isDiscardable(String eventObject) {
            return discardable;
        }

        @Override
        protected void preprocess(String eventObject) {
            preprocessCalled = true;
        }

        @Override
        protected void put(String eventObject) {
            putCalled = true;
        }

        // Helper to reset observation flags between scenarios.
        void resetFlags() {
            preprocessCalled = false;
            putCalled = false;
        }
    }

    @Test
    public void testAppend() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Scenario 1: queue is below discarding threshold AND event is discardable.
        // Expect early return – no preprocess, no put.
        appender.queueBelowDiscarding = true;
        appender.discardable = true;
        appender.append("event1");
        assertFalse("preprocess should NOT be called when discarding", appender.preprocessCalled);
        assertFalse("put should NOT be called when discarding", appender.putCalled);

        // Scenario 2: either the queue is not below the threshold or the event is not discardable.
        // Expect normal processing – preprocess and put are invoked.
        appender.resetFlags();
        appender.queueBelowDiscarding = false; // not below threshold
        appender.discardable = true;           // still discardable, but condition fails
        appender.append("event2");
        assertTrue("preprocess should be called when not discarding", appender.preprocessCalled);
        assertTrue("put should be called when not discarding", appender.putCalled);

        // Additional check: queue below threshold but event not discardable → should process.
        appender.resetFlags();
        appender.queueBelowDiscarding = true;
        appender.discardable = false;
        appender.append("event3");
        assertTrue("preprocess should be called when event is not discardable", appender.preprocessCalled);
        assertTrue("put should be called when event is not discardable", appender.putCalled);
    }
}
