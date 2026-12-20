package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_append_5_SBTest {

    /**
     * A concrete AsyncAppenderBase implementation that allows us to control
     * the behaviour of the protected methods and to observe whether they were
     * invoked.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        // controllable return values
        boolean queueBelowDiscardingThreshold = false;
        boolean discardable = false;

        // flags to record method invocations
        boolean preprocessCalled = false;
        boolean putCalled = false;

        // expose the protected append method for testing
        void publicAppend(String event) {
            super.append(event);
        }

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

        // reset the observation flags between test scenarios
        void resetFlags() {
            preprocessCalled = false;
            putCalled = false;
        }
    }

    @Test
    public void testAppend() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Scenario 1: queue is below discarding threshold AND event is discardable.
        // Expect that neither preprocess nor put is invoked.
        appender.queueBelowDiscardingThreshold = true;
        appender.discardable = true;
        appender.resetFlags();

        appender.publicAppend("event1");
        assertFalse("preprocess should NOT be called when discarding", appender.preprocessCalled);
        assertFalse("put should NOT be called when discarding", appender.putCalled);

        // Scenario 2: queue is NOT below discarding threshold, event is discardable.
        // Expect normal processing (preprocess and put are called).
        appender.queueBelowDiscardingThreshold = false;
        appender.discardable = true;
        appender.resetFlags();

        appender.publicAppend("event2");
        assertTrue("preprocess should be called when not discarding", appender.preprocessCalled);
        assertTrue("put should be called when not discarding", appender.putCalled);

        // Scenario 3: queue is below discarding threshold, but event is NOT discardable.
        // Expect normal processing as well.
        appender.queueBelowDiscardingThreshold = true;
        appender.discardable = false;
        appender.resetFlags();

        appender.publicAppend("event3");
        assertTrue("preprocess should be called when event is not discardable", appender.preprocessCalled);
        assertTrue("put should be called when event is not discardable", appender.putCalled);
    }
}
