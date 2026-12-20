package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AsyncAppenderBase_append_5_SBTest {

    // A minimal concrete subclass that lets us control and observe the protected behavior.
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        // controllable flags
        boolean queueBelowDiscardingThreshold = false;
        boolean discardable = false;

        // observation flags
        boolean preprocessCalled = false;
        boolean putCalled = false;
        String preprocessedEvent = null;

        // setters for the test
        void setQueueBelowDiscardingThreshold(boolean b) { this.queueBelowDiscardingThreshold = b; }
        void setDiscardable(boolean b) { this.discardable = b; }
        void resetObservations() {
            preprocessCalled = false;
            putCalled = false;
            preprocessedEvent = null;
        }

        // overrides that the base class will invoke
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
            preprocessedEvent = eventObject;
        }

        @Override
        protected void put(String eventObject) {
            putCalled = true;
        }
    }

    @Test
    public void testAppend() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // -------------------------------------------------
        // Scenario 1: queue is below discarding threshold AND event is discardable.
        // Expect: neither preprocess nor put is invoked.
        // -------------------------------------------------
        appender.setQueueBelowDiscardingThreshold(true);
        appender.setDiscardable(true);
        appender.resetObservations();

        appender.append("event-1");

        assertThat("preprocess should NOT be called when discarding", appender.preprocessCalled, is(false));
        assertThat("put should NOT be called when discarding", appender.putCalled, is(false));

        // -------------------------------------------------
        // Scenario 2: queue is NOT below discarding threshold (or event not discardable).
        // Expect: preprocess and put are both invoked.
        // -------------------------------------------------
        appender.setQueueBelowDiscardingThreshold(false); // make queue OK
        appender.setDiscardable(true); // discardable flag irrelevant now
        appender.resetObservations();

        appender.append("event-2");

        assertThat("preprocess should be called when not discarding", appender.preprocessCalled, is(true));
        assertThat("put should be called when not discarding", appender.putCalled, is(true));
        assertThat("preprocess should receive the original event", appender.preprocessedEvent, equalTo("event-2"));
    }
}
