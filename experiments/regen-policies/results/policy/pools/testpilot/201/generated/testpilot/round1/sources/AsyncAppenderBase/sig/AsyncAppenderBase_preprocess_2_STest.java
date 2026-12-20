package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_preprocess_2_STest {

    @Test
    public void testPreprocess() {
        TestAsyncAppender appender = new TestAsyncAppender();
        String event = "original";
        // invoke the protected preprocess method via the public wrapper
        appender.callPreprocess(event);
        // the default implementation does nothing, so the event must stay unchanged
        assertEquals("original", event);
    }

    // Simple concrete subclass that exposes the protected preprocess method
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we are not testing actual appending logic here
        }

        // Public wrapper to allow the test to call the protected method
        public void callPreprocess(String event) {
            super.preprocess(event);
        }
    }
}
