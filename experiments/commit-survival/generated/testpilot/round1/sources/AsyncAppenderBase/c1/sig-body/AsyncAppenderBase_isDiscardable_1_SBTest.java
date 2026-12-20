package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SBTest {

    // Concrete subclass exposing the protected isDiscardable method
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete implementation to instantiate the class
        }

        // Public wrapper to invoke the protected method under test
        public boolean callIsDiscardable(Object event) {
            return super.isDiscardable(event);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // The default implementation always returns false, regardless of the event
        assertFalse("isDiscardable should return false for a non‑null event", appender.callIsDiscardable(new Object()));
        assertFalse("isDiscardable should return false for a null event", appender.callIsDiscardable(null));
    }
}
