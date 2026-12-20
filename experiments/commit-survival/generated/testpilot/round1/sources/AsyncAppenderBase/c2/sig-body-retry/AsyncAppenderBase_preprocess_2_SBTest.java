package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;

// Test class for AsyncAppenderBase#preprocess(E)
public class AsyncAppenderBase_preprocess_2_SBTest {

    // A simple event that records whether prepareForDeferredProcessing() was called
    static class MockEvent implements DeferredProcessingAware {
        private boolean prepared = false;

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }

        boolean isPrepared() {
            return prepared;
        }
    }

    // Concrete subclass exposing the protected preprocess method
    static class TestAsyncAppender extends AsyncAppenderBase<MockEvent> {
        // expose preprocess as public for testing
        public void callPreprocess(MockEvent event) {
            super.preprocess(event);
        }

        @Override
        protected void append(MockEvent eventObject) {
            // No‑op: we are only interested in preprocess behaviour
        }
    }

    @Test
    public void testPreprocess() {
        TestAsyncAppender appender = new TestAsyncAppender();
        // The appender must be started for preprocess to act on the event
        appender.start();

        MockEvent event = new MockEvent();

        // Before calling preprocess the event must not be prepared
        assertFalse("Event should not be prepared before preprocess", event.isPrepared());

        // Invoke the protected preprocess method via the public wrapper
        appender.callPreprocess(event);

        // After preprocess the event must have been prepared
        assertTrue("Event should be prepared after preprocess", event.isPrepared());

        // Clean up
        appender.stop();
    }
}
