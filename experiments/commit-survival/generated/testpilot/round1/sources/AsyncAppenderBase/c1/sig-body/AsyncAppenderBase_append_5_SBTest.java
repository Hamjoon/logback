package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_append_5_SBTest {

    // Simple concrete subclass to expose and monitor the protected behaviour
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        // controllable flags
        boolean queueBelowDiscardingThreshold = false;
        boolean discardable = false;

        // observation flags
        boolean preprocessCalled = false;
        boolean putCalled = false;

        @Override
        protected boolean isQueueBelowDiscardingThreshold() {
            return queueBelowDiscardingThreshold;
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
    }

    @Test
    public void testAppend() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // 1️⃣ Discard case: queue below threshold && event discardable → nothing happens
        appender.queueBelowDiscardingThreshold = true;
        appender.discardable = true;
        appender.append("event1");
        assertFalse("preprocess must not be called when discarding", appender.preprocessCalled);
        assertFalse("put must not be called when discarding", appender.putCalled);

        // reset observation flags
        appender.preprocessCalled = false;
        appender.putCalled = false;

        // 2️⃣ Queue below threshold but event NOT discardable → should be processed
        appender.queueBelowDiscardingThreshold = true;
        appender.discardable = false;
        appender.append("event2");
        assertTrue("preprocess must be called when not discarding", appender.preprocessCalled);
        assertTrue("put must be called when not discarding", appender.putCalled);

        // reset observation flags
        appender.preprocessCalled = false;
        appender.putCalled = false;

        // 3️⃣ Queue NOT below threshold (regardless of discardable) → should be processed
        appender.queueBelowDiscardingThreshold = false;
        appender.discardable = true; // still discardable, but first condition false
        appender.append("event3");
        assertTrue("preprocess must be called when queue is above threshold", appender.preprocessCalled);
        assertTrue("put must be called when queue is above threshold", appender.putCalled);
    }
}
