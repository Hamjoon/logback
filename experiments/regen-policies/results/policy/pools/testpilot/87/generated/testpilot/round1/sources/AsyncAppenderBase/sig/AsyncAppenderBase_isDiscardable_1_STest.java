package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_STest {

    // Simple concrete subclass exposing the protected isDiscardable method
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        // Expose the protected method for the test
        public boolean publicIsDiscardable(Object event) {
            return isDiscardable(event);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Any event (including null) should not be considered discardable by the base implementation
        Object dummyEvent = new Object();
        assertFalse("Base AsyncAppenderBase should never discard a generic event", appender.publicIsDiscardable(dummyEvent));
        assertFalse("Base AsyncAppenderBase should never discard a null event", appender.publicIsDiscardable(null));
    }
}
